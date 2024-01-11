package com.cxygzl.biz.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.lock.annotation.Lock4j;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxygzl.biz.api.ApiStrategyFactory;
import com.cxygzl.biz.constants.ProcessInstanceRecordStatusEnum;
import com.cxygzl.biz.entity.Process;
import com.cxygzl.biz.entity.*;
import com.cxygzl.biz.form.FormStrategyFactory;
import com.cxygzl.biz.mapper.ProcessMapper;
import com.cxygzl.biz.service.*;
import com.cxygzl.biz.utils.CoreHttpUtil;
import com.cxygzl.biz.utils.DbUtil;
import com.cxygzl.biz.vo.ExcelPicVo;
import com.cxygzl.biz.vo.ProcessDataQueryVO;
import com.cxygzl.biz.vo.ProcessVO;
import com.cxygzl.common.constants.ApproveResultEnum;
import com.cxygzl.common.constants.FormTypeEnum;
import com.cxygzl.common.constants.NodeUserTypeEnum;
import com.cxygzl.common.constants.ProcessInstanceConstant;
import com.cxygzl.common.dto.R;
import com.cxygzl.common.dto.flow.FormItemVO;
import com.cxygzl.common.dto.flow.Node;
import com.cxygzl.common.dto.flow.NodeUser;
import com.cxygzl.common.dto.flow.SelectValue;
import com.cxygzl.common.dto.third.CreateProcessDto;
import com.cxygzl.common.dto.third.DeptDto;
import com.cxygzl.common.dto.third.UserDto;
import com.cxygzl.common.utils.JsonUtil;
import com.cxygzl.common.utils.NodeUtil;
import com.cxygzl.common.utils.TenantUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.anyline.entity.DataRow;
import org.anyline.entity.DataSet;
import org.anyline.entity.DefaultPageNavi;
import org.anyline.entity.PageNavi;
import org.anyline.service.AnylineService;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.File;
import java.io.FileOutputStream;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author cxygzl
 * @since 2023-05-25
 */
@Slf4j
@Service
public class ProcessServiceImpl extends ServiceImpl<ProcessMapper, Process> implements IProcessService {
    @Resource
    private IProcessStarterService processStarterService;
    @Resource
    private IProcessSubProcessService processSubProcessService;

    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;

    @Resource
    @Lazy
    private IProcessFormService processFormService;


    @Resource
    public AnylineService anylineService;

    @Resource
    public IFileService fileService;
    @Resource
    public IProcessMainService processMainService;

    @PostConstruct
    public void init() {
        List<Process> processList = this.lambdaQuery().orderByAsc(Process::getSort).orderByAsc(Process::getCreateTime).list();

        long count = processList.stream().filter(w -> w.getVersion() != null).count();
        if (count == 0) {
            Set<String> uniqueIdSet = processList.stream().map(w -> w.getUniqueId()).collect(Collectors.toSet());
            for (String s : uniqueIdSet) {
                int index = 1;
                List<Process> collect = processList.stream().filter(w -> StrUtil.equals(w.getUniqueId(), s)).collect(Collectors.toList());
                for (Process process : collect) {
                    process.setVersion(index++);
                    this.updateById(process);
                }
            }
        }

    }

    /**
     * 根据流程唯一标识查询流程列表
     *
     * @param uniqueId
     * @return
     */
    @Override
    public R<ProcessVO> getListByUniqueId(String uniqueId) {
        List<Process> processList =
                this.lambdaQuery()
                        .eq(Process::getUniqueId, uniqueId)
                        .eq(Process::getTenantId, TenantUtil.get())
                        .eq(Process::getHidden, false)
                        .orderByDesc(Process::getCreateTime).list();

        List<ProcessVO> processVOS = BeanUtil.copyToList(processList, ProcessVO.class);


        return R.success(processVOS);
    }

    /**
     * 设置主流程
     *
     * @param flowId
     * @return
     */
    @Override
    public R setMainProcess(String flowId) {
        Process byFlowId = this.getByFlowId(flowId);
        //先停用了
        this.lambdaUpdate()
                .set(Process::getStop, true)
                .eq(Process::getUniqueId, byFlowId.getUniqueId())
                .eq(Process::getTenantId, TenantUtil.get())
                .update(new Process());
        //设置为主流程
        byFlowId.setStop(false);
        this.updateById(byFlowId);

        //修改主流程
        ProcessMain processMain = BeanUtil.copyProperties(byFlowId, ProcessMain.class, "id");
        processMainService.lambdaUpdate()
                .eq(ProcessMain::getUniqueId, byFlowId.getUniqueId())
                .eq(ProcessMain::getTenantId, TenantUtil.get())
                .update(processMain);

        return R.success();
    }

    /**
     * 获取详细数据
     *
     * @param flowId
     * @param handleForm
     * @return
     */
    @Override
    public R<ProcessVO> getDetail(String flowId, boolean handleForm) {
        ProcessVO processVO = this.getProcessVO(flowId, handleForm);
        return R.success(processVO);
    }

    private ProcessVO getProcessVO(String flowId, boolean handleForm) {
        Process oaForms = getByFlowId(flowId);
        String process = oaForms.getProcess();
        String formItems = oaForms.getFormItems();
        Node startNode = JsonUtil.parseObject(process, Node.class);


        Map<String, String> formPerms = startNode.getFormPerms();
        List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItems, FormItemVO.class);

        for (FormItemVO formItemVO : formItemVOList) {
            String perm = MapUtil.getStr(formPerms, formItemVO.getId(), ProcessInstanceConstant.FormPermClass.EDIT);
            formItemVO.setPerm(perm);

            FormItemVO.Props formItemVOProps = formItemVO.getProps();
            if (StrUtil.equals(formItemVO.getType(), FormTypeEnum.LAYOUT.getType())) {
                //明细
                Object value = formItemVOProps.getValue();
                List<FormItemVO> subList = Convert.toList(FormItemVO.class, value);
                for (FormItemVO itemVO : subList) {
                    String perm1 = MapUtil.getStr(formPerms, itemVO.getId(), ProcessInstanceConstant.FormPermClass.EDIT);
                    itemVO.setPerm(perm1);
                    if (handleForm) {
                        handleForm(itemVO);

                    }
                }


                formItemVOProps.setValue(subList);


            }
            if (handleForm) {

                handleForm(formItemVO);
            }

        }
        oaForms.setFormItems(JsonUtil.toJSONString(formItemVOList));


        List<String> selectUserNodeId = NodeUtil.selectUserNodeId(startNode);

        ProcessVO processVO = BeanUtil.copyProperties(oaForms, ProcessVO.class);
        processVO.setSelectUserNodeId(selectUserNodeId);

        //发起人范围
        List<ProcessStarter> processStarterList = processStarterService
                .lambdaQuery()
                .eq(ProcessStarter::getProcessId, oaForms.getId())
                .eq(ProcessStarter::getTenantId, TenantUtil.get())
                .list();
        List<NodeUser> rangeList = new ArrayList<>();
        for (ProcessStarter processStarter : processStarterList) {
            NodeUser nodeUser = JsonUtil.parseObject(processStarter.getData(), NodeUser.class);
            rangeList.add(nodeUser);
        }
        processVO.setRangeList(rangeList);

        return processVO;
    }

    /**
     * 处理表单
     *
     * @param formItemVO
     */
    private static void handleForm(FormItemVO formItemVO) {
        FormItemVO.Props formItemVOProps = formItemVO.getProps();
        if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.SELECT_USER.getType(), FormTypeEnum.SELECT_MULTI_USER.getType())) {
            Boolean defaultRoot = formItemVOProps.getDefaultRoot();
            if (defaultRoot != null && defaultRoot) {
                //处理默认值
                UserDto user = ApiStrategyFactory.getStrategy().getUser(StpUtil.getLoginIdAsString());
                NodeUser nodeUserDto = new NodeUser();
                nodeUserDto.setId(String.valueOf(user.getId()));
                nodeUserDto.setName(user.getName());
                nodeUserDto.setType(NodeUserTypeEnum.USER.getKey());
                nodeUserDto.setSelected(true);
                nodeUserDto.setAvatar(user.getAvatarUrl());

                formItemVOProps.setValue(CollUtil.newArrayList(nodeUserDto));
            }
        }
        if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.SELECT_DEPT.getType(), FormTypeEnum.SELECT_MULTI_DEPT.getType())) {
            Boolean defaultRoot = formItemVOProps.getDefaultRoot();
            if (defaultRoot != null && defaultRoot) {
                //处理默认值
                UserDto user = ApiStrategyFactory.getStrategy().getUser(StpUtil.getLoginIdAsString());
                String deptId = user.getDeptId();
                DeptDto dept = ApiStrategyFactory.getStrategy().getDept(deptId);
                NodeUser nodeUserDto = new NodeUser();
                nodeUserDto.setId(String.valueOf(dept.getId()));
                nodeUserDto.setName(dept.getName());
                nodeUserDto.setType(NodeUserTypeEnum.DEPT.getKey());
                nodeUserDto.setSelected(true);

                formItemVOProps.setValue(CollUtil.newArrayList(nodeUserDto));
            }
        }
    }


    @Override
    public Process getByFlowId(String flowId) {
        return this.lambdaQuery()
                .eq(Process::getFlowId, flowId)
                .one();
    }

    @Override
    public void updateByFlowId(Process process) {
        this.lambdaUpdate()
                .eq(Process::getFlowId, process.getFlowId())
                .update(process);
    }

    @Override
    public void stop(String flowId) {
        this.lambdaUpdate().set(Process::getStop, true)
                .eq(Process::getFlowId, flowId)
                .update(new Process());
    }

    /**
     * 创建流程
     *
     * @param processVO
     * @return
     */
    @Transactional
    @Lock4j(keys = {"#processVO.flowId"}, expire = 60000, acquireTimeout = 60000)
    @Override
    public R create(ProcessVO processVO) {


        String uniqueId = "";

        {
            //名字唯一
            String name = processVO.getName();
            List<Process> processList = this.lambdaQuery()
                    .eq(Process::getName, name)
                    .eq(Process::getTenantId, TenantUtil.get())
                    .eq(Process::getHidden, false)
                    .list();
            if (StrUtil.isNotBlank(processVO.getFlowId())) {
                Process process = this.getByFlowId(processVO.getFlowId());
                if (process == null || process.getHidden()) {
                    return R.fail("流程不存在，请退出流程重新打开编辑");
                }

                uniqueId = process.getUniqueId();
                if (process.getStop()) {
                    //已停用了 但是其他的未停用 那该流程不能修改
                    Long count = this.lambdaQuery()
                            .eq(Process::getTenantId, TenantUtil.get())
                            .eq(Process::getUniqueId, uniqueId)
                            .eq(Process::getStop, false)
                            .eq(Process::getHidden, false)
                            .count();
                    if (count > 0) {
                        return R.fail("流程状态已变更，请退出流程重新打开编辑");
                    }
                }

                String finalUniqueId = uniqueId;

                long count = processList.stream().filter(w -> !StrUtil.equals(w.getUniqueId(), finalUniqueId)).count();
                if (count > 0) {
                    return R.fail("流程名字已存在，不能重复");
                }
            } else {
                if (!processList.isEmpty()) {
                    return R.fail("流程名字已存在，不能重复");

                }
            }
        }

        String processStr = processVO.getProcess();

        Node node = JsonUtil.parseObject(processStr, Node.class);
        NodeUtil.handleParentId(node, null);
        com.cxygzl.biz.utils.NodeUtil.handleStarterNode(node, JsonUtil.parseArray(processVO.getFormItems(), FormItemVO.class));
        com.cxygzl.biz.utils.NodeUtil.handleApproveForm(node, JsonUtil.parseArray(processVO.getFormItems(), FormItemVO.class));
        com.cxygzl.biz.utils.NodeUtil.handleApprove(node);


        com.cxygzl.common.dto.R<String> r = CoreHttpUtil.createFlow(node, StpUtil.getLoginIdAsString(), processVO.getName());
        if (!r.isOk()) {
            return com.cxygzl.common.dto.R.fail(r.getMsg());
        }
        String flowId = r.getData();

        //判断是否有子流程 保存子流程
        List<String> subProcessIdList = NodeUtil.selectSubProcessId(node);
        for (String subFlowId : subProcessIdList) {
            ProcessSubProcess entity = new ProcessSubProcess();
            entity.setFlowId(flowId);
            entity.setSubFlowId(subFlowId);
            entity.setTenantId(TenantUtil.get());
            processSubProcessService.save(entity);
        }


        NodeUser nodeUser = JsonUtil.parseArray(processVO.getAdmin(), NodeUser.class).get(0);

        if (StrUtil.isNotBlank(processVO.getFlowId())) {

            Process oldProcess = this.getByFlowId(processVO.getFlowId());
            if (processVO.getPublish()) {
                //如果是发布
                this.stop(processVO.getFlowId());
            }
            //修改所有的管理员
            this.lambdaUpdate().set(Process::getAdminId, nodeUser.getId())
                    .eq(Process::getUniqueId, oldProcess.getUniqueId())
                    .eq(Process::getTenantId, TenantUtil.get())
                    .update(new Process());

        }


        //发起人范围
        List<NodeUser> nodeUserList = processVO.getRangeList();

        StringBuilder stringBuilder = new StringBuilder("");
        if (CollUtil.isNotEmpty(nodeUserList)) {
            int index = 0;

            for (NodeUser user : nodeUserList) {
                if (index > 0) {
                    stringBuilder.append(",");
                }
                stringBuilder.append(user.getName());
                index++;
                if (index > 5) {
                    break;
                }

            }
        }

        int version = 1;

        if (StrUtil.isNotBlank(uniqueId)) {
            List<Process> processList = this.lambdaQuery()
                    .eq(Process::getUniqueId, uniqueId)
                    .eq(Process::getTenantId, TenantUtil.get())
                    .orderByDesc(Process::getVersion).list();
            if (CollUtil.isNotEmpty(processList)) {
                version = processList.get(0).getVersion() + 1;
            }

        }


        Process p = new Process();
        p.setTenantId(TenantUtil.get());
        p.setFlowId(flowId);
        p.setName(processVO.getName());
        p.setLogo(processVO.getLogo());
        p.setSettings(processVO.getSettings());
        p.setGroupId(processVO.getGroupId());
        p.setFormItems(processVO.getFormItems());
        p.setProcess(JsonUtil.toJSONString(node));
        p.setRemark(processVO.getRemark());
        p.setSort(0);
        p.setHidden(false);
        p.setStop(true);
        if (processVO.getPublish()) {
            p.setStop(false);
        }
        p.setAdminId(nodeUser.getId());
        p.setUniqueId(StrUtil.isBlank(uniqueId) ? IdUtil.fastSimpleUUID() : uniqueId);
        p.setAdmin(processVO.getAdmin());
        p.setRangeShow(stringBuilder.toString());
        p.setVersion(version);


        this.save(p);

        //保存到主表
        ProcessMain processMain = BeanUtil.copyProperties(p, ProcessMain.class, "id");
        if (StrUtil.isBlank(uniqueId)) {
            processMainService.save(processMain);
        } else if (processVO.getPublish()) {
            processMainService.lambdaUpdate()
                    .eq(ProcessMain::getUniqueId, uniqueId)
                    .eq(ProcessMain::getTenantId, TenantUtil.get())
                    .update(processMain);
        }

        //保存范围

        if (CollUtil.isNotEmpty(nodeUserList)) {
            for (NodeUser nodeUserDto : nodeUserList) {
                ProcessStarter processStarter = new ProcessStarter();
                processStarter.setTenantId(TenantUtil.get());

                processStarter.setProcessId(p.getId());
                processStarter.setTypeId((nodeUserDto.getId()));
                processStarter.setType(nodeUserDto.getType());
                processStarter.setData(JsonUtil.toJSONString(nodeUserDto));
                processStarterService.save(processStarter);

            }
        }

        //保存表单
        List<FormItemVO> formItemVOS = JsonUtil.parseArray(processVO.getFormItems(), FormItemVO.class);
        for (FormItemVO formItemVO : formItemVOS) {


            ProcessForm processForm = new ProcessForm();
            processForm.setUniqueId(p.getUniqueId());
            processForm.setFlowId(p.getFlowId());
            processForm.setFormName(formItemVO.getName());
            processForm.setFormId(formItemVO.getId());
            processForm.setFormType(formItemVO.getType());
            processForm.setProps(JsonUtil.toJSONString(formItemVO.getProps()));
            processForm.setTenantId(p.getTenantId());
            processFormService.save(processForm);
        }


        //创建第三方对接流程
        ApiStrategyFactory.getStrategy().createProcess(CreateProcessDto.builder().oriFlowId(processVO.getFlowId()).flowId(flowId).name(processVO.getName()).description(processVO.getRemark()).formItemVOList(JsonUtil.parseArray(processVO.getFormItems(), FormItemVO.class)).build());

        //建立数据库表
        {
            if (StrUtil.isNotBlank(processVO.getFlowId())) {
                DbUtil.addColumn(formItemVOS, p.getUniqueId(), p.getName());

            } else {
                DbUtil.createDbTable(formItemVOS, p.getUniqueId(), p.getName());
            }
        }
        return com.cxygzl.common.dto.R.success();
    }





    /**
     * 编辑表单
     *
     * @param flowId  摸板ID
     * @param type    类型 stop using delete
     * @param groupId
     * @return 操作结果
     */
    @Override
    public R update(String flowId, String type, Long groupId) {
        Process process = new Process();
        process.setFlowId(flowId);
        process.setStop("stop".equals(type));
        process.setHidden("delete".equals(type));
        process.setGroupId(groupId);


        this.updateByFlowId(process);

        return com.cxygzl.common.dto.R.success();
    }

    /**
     * 查询数据列表
     *
     * @param param
     * @return
     */
    @Override
    public R queryDataList(Map param) {

        String flowId = MapUtil.getStr(param, "flowId");

        Map dataMap = new HashMap();

        Process process = getByFlowId(flowId);

        String formItems = process.getFormItems();
        List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItems, FormItemVO.class);
        {
            List headList = new ArrayList();
            {
                headList.add(Dict.create()
                        .set("id", "index")
                        .set("name", "序号")
                        .set("type", "index")
                );
            }
            {
                headList.add(Dict.create()
                        .set("id", "startUserName")
                        .set("name", "发起人")
                        .set("type", "index")
                );
            }
            {
                headList.add(Dict.create()
                        .set("id", "startTime")
                        .set("name", "发起时间")
                        .set("type", "index")
                );
            }
            {
                headList.add(Dict.create()
                        .set("id", "status")
                        .set("name", "状态")
                        .set("type", "index")
                );
            }
            {
                headList.add(Dict.create()
                        .set("id", "result")
                        .set("name", "审批结果")
                        .set("type", "index")
                );
            }
            for (FormItemVO formItemVO : formItemVOList) {
                Dict set = Dict.create()
                        .set("id", formItemVO.getId())
                        .set("name", formItemVO.getName())
                        .set("type", formItemVO.getType());
                headList.add(set);
            }
            dataMap.put("headList", headList);
        }

        {
            //拼装条件
            List conditionList = new ArrayList();
            {
                Dict set = Dict.create()
                        .set("id", "user_id")
                        .set("name", "发起人")
                        .set("type", FormTypeEnum.SELECT_MULTI_USER.getType());
                conditionList.add(set);
            }

            {

                List options = new ArrayList();
                for (ProcessInstanceRecordStatusEnum value : ProcessInstanceRecordStatusEnum.values()) {
                    SelectValue selectValue = new SelectValue();
                    selectValue.setKey(String.valueOf(value.getCode()));
                    selectValue.setValue(value.getName());
                    options.add(selectValue);
                }

                Dict set = Dict.create()
                        .set("id", "status")
                        .set("name", "状态")
                        .set("options", options)
                        .set("type", FormTypeEnum.MULTI_SELECT.getType());
                conditionList.add(set);
            }


            {
                List options = new ArrayList();
                for (ApproveResultEnum value : ApproveResultEnum.values()) {
                    SelectValue selectValue = new SelectValue();
                    selectValue.setKey(String.valueOf(value.getValue()));
                    selectValue.setValue(value.getLabel());
                    options.add(selectValue);
                }

                Dict set = Dict.create()
                        .set("id", "result")
                        .set("name", "审批结果")
                        .set("options", options)
                        .set("type", FormTypeEnum.MULTI_SELECT.getType());
                conditionList.add(set);
            }
            for (FormItemVO formItemVO : formItemVOList) {
                if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.SINGLE_SELECT.getType()
                )) {
                    //单选多选

                    Dict set = Dict.create()
                            .set("id", formItemVO.getId())
                            .set("name", formItemVO.getName())
                            .set("options", formItemVO.getProps().getOptions())
                            .set("type", FormTypeEnum.MULTI_SELECT.getType());
                    conditionList.add(set);
                }
                if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.SELECT_USER.getType()
                )) {
                    //人员

                    Dict set = Dict.create()
                            .set("id", formItemVO.getId())
                            .set("name", formItemVO.getName())
                            .set("type", FormTypeEnum.SELECT_MULTI_USER.getType());
                    conditionList.add(set);
                }
                if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.SELECT_DEPT.getType()
                )) {
                    //部门

                    Dict set = Dict.create()
                            .set("id", formItemVO.getId())
                            .set("name", formItemVO.getName())
                            .set("type", FormTypeEnum.SELECT_MULTI_DEPT.getType());
                    conditionList.add(set);
                }
                if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.DATE.getType(), FormTypeEnum.DATE_TIME.getType()

                )) {
                    //日期

                    Dict set = Dict.create()
                            .set("id", formItemVO.getId())
                            .set("name", formItemVO.getName())
                            .set("type", formItemVO.getType());
                    conditionList.add(set);
                }
            }
            dataMap.put("conditionList", conditionList);
        }
        Integer pageNum = MapUtil.getInt(param, "pageNum");
        Integer pageSize = MapUtil.getInt(param, "pageSize");
        String uniqueId = process.getUniqueId();
        PageNavi navi = new DefaultPageNavi(pageNum, pageSize);


        //处理sql条件

        List<String> queryConditionList = new ArrayList<>();

        for (Object key : param.keySet()) {
            String k = key.toString();
            if (StrUtil.equalsAny(k, "pageNum", "pageSize")) {
                continue;
            }
            Object o = param.get(k);
            if (o == null) {
                continue;
            }
            if (StrUtil.equalsAny(k, "user_id")) {

                List<NodeUser> nodeUserList = Convert.toList(NodeUser.class, o);

                if (CollUtil.isNotEmpty(nodeUserList)) {
                    String collect = nodeUserList.stream().map(w -> StrUtil.format("'{}'", w.getId())).collect(Collectors.joining(","));
                    queryConditionList.add(StrUtil.format("{} in({})", k, collect));

                }

            } else if (StrUtil.equalsAny(k, "status", "result")) {

                List<String> nodeUserList = Convert.toList(String.class, o);

                if (CollUtil.isNotEmpty(nodeUserList)) {
                    String collect = nodeUserList.stream().collect(Collectors.joining(","));
                    queryConditionList.add(StrUtil.format("{} in({})", k, collect));

                }

            } else {
                FormItemVO formItemVO = formItemVOList.stream().filter(w -> StrUtil.equals(w.getId(), k)).findFirst().orElse(null);

                if (formItemVO == null) {
                    continue;
                }
                if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.SINGLE_SELECT.getType()
                )) {
                    //多选
                    List<String> nodeUserList = Convert.toList(String.class, o);

                    if (CollUtil.isNotEmpty(nodeUserList)) {
                        String collect = nodeUserList.stream().collect(Collectors.joining(","));
                        queryConditionList.add(StrUtil.format("{}_key in({})", k, collect));

                    }
                }
                if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.SELECT_USER.getType(),
                        FormTypeEnum.SELECT_DEPT.getType()
                )) {

                    List<NodeUser> nodeUserList = Convert.toList(NodeUser.class, o);

                    if (CollUtil.isNotEmpty(nodeUserList)) {
                        String collect = nodeUserList.stream().map(w -> StrUtil.format("'{}'", w.getId())).collect(Collectors.joining(","));
                        queryConditionList.add(StrUtil.format("{}_id in({})", k, collect));

                    }
                }
                if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.DATE.getType(), FormTypeEnum.DATE_TIME.getType()
                )) {
                    List<String> list = Convert.toList(String.class, o);


                    if (CollUtil.isNotEmpty(list)) {
                        queryConditionList.add(StrUtil.format("{} >=('{}')", k, list.get(0)));
                        queryConditionList.add(StrUtil.format("{} <=('{}')", k, list.get(1)));

                    }
                }
                if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.TIME.getType()
                )) {
                    List<String> list = Convert.toList(String.class, o);


                    if (CollUtil.isNotEmpty(list)) {
                        queryConditionList.add(StrUtil.format("{}_db >=('2000-01-01 {}')", k, list.get(0)));
                        queryConditionList.add(StrUtil.format("{}_db <=('2000-01-01 {}')", k, list.get(1)));

                    }
                }

            }
        }

        queryConditionList.add("order by create_time desc");

        DataSet dataSet = anylineService.querys(StrUtil.format("tb_{}", uniqueId), navi,
                ArrayUtil.toArray(queryConditionList, String.class)
        );
        List<DataRow> rows = dataSet.getRows();

        List records = new ArrayList();
        int index = 1;
        for (DataRow row : rows) {
            Dict dict = Dict.create();
            dict.set("index", (pageNum - 1) * pageSize + index);
            dict.set("status", row.get("status"));
            dict.set("result", row.get("result"));

            for (FormItemVO formItemVO : formItemVOList) {
                dict.set(formItemVO.getId(), row.get(formItemVO.getId()));
                if (formItemVO.getType().equals(FormTypeEnum.LAYOUT.getType())) {
                    //明细
                    Object value = formItemVO.getProps().getValue();
                    List<FormItemVO> subFormItemVoList = Convert.toList(FormItemVO.class, value);
                    List headList = new ArrayList();
                    {
                        headList.add(Dict.create()
                                .set("id", "index")
                                .set("name", "序号")
                                .set("type", "index")
                        );
                    }
                    for (FormItemVO formItemVOSub : subFormItemVoList) {
                        Dict set = Dict.create()
                                .set("id", formItemVOSub.getId())
                                .set("name", formItemVOSub.getName())
                                .set("type", formItemVOSub.getType());
                        headList.add(set);
                    }
                    Object v = row.get(formItemVO.getId());
                    List<JSONObject> jsonArray = v == null ? new ArrayList<>() :
                            (v instanceof String ? JsonUtil.parseArray(v.toString()) : JsonUtil.parseArray(JsonUtil.toJSONString(v)));

                    int subIndex = 1;
                    for (Object o : jsonArray) {
                        JSONObject jsonObject = (JSONObject) o;
                        jsonObject.put("index", subIndex);
                        for (Map.Entry<String, Object> entry : jsonObject.entrySet()) {
                            String key = entry.getKey();
                            Object value1 = entry.getValue();
                            if (value1 == null || value1 instanceof String) {
                                continue;
                            }
                            jsonObject.put(key, JsonUtil.toJSONString(value1));
                        }
                        subIndex++;
                    }

                    Dict set = Dict.create().set("headList", headList).set("dataList", jsonArray);
                    dict.set(formItemVO.getId(), set);


                }
            }
            String processInstanceId = row.getString("process_instance_id");
            ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.lambdaQuery().eq(ProcessInstanceRecord::getProcessInstanceId, processInstanceId).one();
            dict.set("startTime", DateUtil.formatDateTime(processInstanceRecord.getCreateTime()));
            UserDto user = ApiStrategyFactory.getStrategy().getUser(processInstanceRecord.getUserId());
            dict.set("startUserName", user.getName());
            records.add(dict);
            index++;
        }
        dataMap.put("records", records);
        dataMap.put("total", dataSet.total());
        return R.success(dataMap);
    }

    /**
     * 导出数据报表
     *
     * @param pageDto
     * @return
     */
    @SneakyThrows
    @Override
    public R exportDataList(ProcessDataQueryVO pageDto) {

        Process process = getByFlowId(pageDto.getFlowId());

        String formItems = process.getFormItems();
        List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItems, FormItemVO.class);


        //记录每个序号占用的行数
        Map<Integer, Integer> indexLengthMap = new HashMap<>();

        int page = 1;
        int count = 100;
        List records = new ArrayList();

        //合并的数据集合
        Map<Integer, Map<Integer, Integer>> mergeMapList = new HashMap();

        List<ExcelPicVo> excelPicVoList = new ArrayList<>();

        while (true) {
            String uniqueId = process.getUniqueId();
            PageNavi navi = new DefaultPageNavi(page, count);
            DataSet dataSet = anylineService.querys(StrUtil.format("tb_{}", uniqueId), navi, "order by create_time desc");
            List<DataRow> rows = dataSet.getRows();
            if (rows.isEmpty()) {
                break;
            }


            int index = 1;
            for (DataRow row : rows) {
                String processInstanceId = row.getString("process_instance_id");
                ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.lambdaQuery().eq(ProcessInstanceRecord::getProcessInstanceId, processInstanceId).one();
                UserDto user = ApiStrategyFactory.getStrategy().getUser(processInstanceRecord.getUserId());

                //每个数据长度数组
                List<Integer> lengthList = new ArrayList<>();


                for (FormItemVO formItemVO : formItemVOList) {
                    Object value = row.get(formItemVO.getId());
                    String s = value == null ? null : JsonUtil.toJSONString(value);
                    //dict.set(formItemVO.getName(), value);

                    int length = FormStrategyFactory.length(s, formItemVO.getType());
                    if (length > 1) {
                        lengthList.add(length);
                    }
                }

                int minV = 1;

                for (int i = 0; i < lengthList.size(); i++) {
                    minV = NumberUtil.multiple(lengthList.get(i), minV);

                }
                int indexNo = (page - 1) * count + index;
                indexLengthMap.put(indexNo, minV);
                log.info("最小公倍数:{}", minV);

                //找到每个索引起始位置
                int startIndex = 0;
                for (int i = 1; i < indexNo; i++) {
                    startIndex += indexLengthMap.get(i);
                }
                log.info("序号:{} 起始索引位置{}", indexNo, startIndex);


                //前三列
                {
                    Map<Integer, Integer> mergeMap = mergeMapList.get(0);
                    if (mergeMap == null) {
                        mergeMap = new HashMap<>();
                    }

                    mergeMap.put(startIndex + 1, startIndex + minV);
                    mergeMapList.put(0, mergeMap);
                }

                {
                    Map<Integer, Integer> mergeMap = mergeMapList.get(1);
                    if (mergeMap == null) {
                        mergeMap = new HashMap<>();
                    }

                    mergeMap.put(startIndex + 1, startIndex + minV);
                    mergeMapList.put(1, mergeMap);
                }

                {
                    Map<Integer, Integer> mergeMap = mergeMapList.get(2);
                    if (mergeMap == null) {
                        mergeMap = new HashMap<>();
                    }

                    mergeMap.put(startIndex + 1, startIndex + minV);
                    mergeMapList.put(2, mergeMap);
                }


                for (int i = 0; i < minV; i++) {
                    Dict dict = Dict.create();
                    dict.set("序号", indexNo);
                    dict.set("发起人", user.getName());
                    dict.set("发起时间", DateUtil.formatDateTime(processInstanceRecord.getCreateTime()));


                    int tempIndex = 3;

                    for (FormItemVO formItemVO : formItemVOList) {

                        Map<Integer, Integer> mergeMap = mergeMapList.get(tempIndex);
                        if (mergeMap == null) {
                            mergeMap = new HashMap<>();
                        }


                        Object value = row.get(formItemVO.getId());
                        String s = value == null ? null : JsonUtil.toJSONString(value);
                        dict.set(formItemVO.getName(), "");


                        int length = FormStrategyFactory.length(s, formItemVO.getType());
                        if (length > 1) {
                            //计算出每条数据占用的行数
                            int i1 = minV / length;
                            //计算出当前应该是第几条数据
                            int i2 = (i) / i1;
                            String excelShow = FormStrategyFactory.getStrategy(formItemVO.getType()).getExcelDataShow(s, i2);
                            if (formItemVO.getType().equals(FormTypeEnum.UPLOAD_IMAGE.getType())) {
                                int tempF = tempIndex;
                                int startIndexF = startIndex + 1 + i2 * i1;
                                //签名是图片
                                long c = excelPicVoList.stream().filter(w -> w.getCol() == tempF && w.getRow() == (startIndexF)).count();
                                if (c == 0) {
                                    ExcelPicVo excelPicVo = new ExcelPicVo();
                                    excelPicVo.setRow(startIndexF);
                                    excelPicVo.setCol(tempIndex);
                                    excelPicVo.setUrl(excelShow);
                                    excelPicVoList.add(excelPicVo);
                                }
                                // dict.set(formItemVO.getName(), excelShow);

                            } else {
                                dict.set(formItemVO.getName(), excelShow);
                            }


                            mergeMap.put(startIndex + 1 + i2 * i1, startIndex + 1 + i2 * i1 + i1 - 1);


                        } else {
                            if (StrUtil.isNotBlank(s)) {
                                String excelShow =
                                        FormStrategyFactory.getStrategy(formItemVO.getType()).getExcelDataShow(s, 0);

                                int tempF = tempIndex;
                                int startIndexF = startIndex + 1;

                                if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.UPLOAD_IMAGE.getType(), FormTypeEnum.SIGNATURE.getType())) {

                                    //签名是图片
                                    long c = excelPicVoList.stream().filter(w -> w.getCol() == tempF && w.getRow() == (startIndexF)).count();
                                    if (c == 0) {
                                        ExcelPicVo excelPicVo = new ExcelPicVo();
                                        excelPicVo.setRow(startIndex + 1);
                                        excelPicVo.setCol(tempIndex);
                                        excelPicVo.setUrl(excelShow);
                                        excelPicVoList.add(excelPicVo);
                                    }
                                    //dict.set(formItemVO.getName(), excelShow);

                                } else {
                                    dict.set(formItemVO.getName(), excelShow);
                                }
                            }

                            mergeMap.put(startIndex + 1, startIndex + minV);
                        }
                        mergeMapList.put(tempIndex, mergeMap);

                        tempIndex++;

                    }
                    records.add(dict);

                }

                index++;

            }

            page++;

        }

        String format = StrUtil.format("/tmp/{}.xls", IdUtil.fastSimpleUUID());
        ExcelWriter writer = new ExcelWriter(format, "表1");


        for (Map.Entry<Integer, Map<Integer, Integer>> integerMapEntry : mergeMapList.entrySet()) {
            Integer key = integerMapEntry.getKey();
            Map<Integer, Integer> value = integerMapEntry.getValue();
            for (Map.Entry<Integer, Integer> integerIntegerEntry : value.entrySet()) {
                if (integerIntegerEntry.getKey().intValue() < integerIntegerEntry.getValue()) {
                    writer.merge(integerIntegerEntry.getKey(), integerIntegerEntry.getValue(), key, key, "", false);

                }

            }


        }

        for (ExcelPicVo excelPicVo : excelPicVoList) {
            File file = new File(StrUtil.format("/tmp/{}.{}", IdUtil.fastSimpleUUID(), FileUtil.getSuffix(excelPicVo.getUrl())));
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            HttpUtil.download(excelPicVo.getUrl(), fileOutputStream, true);
            writer.writeImg(file, excelPicVo.getCol(), excelPicVo.getRow(), excelPicVo.getCol() + 1, excelPicVo.getRow() + 1);
        }


        writer.write(records, true);
        writer.close();


        R<String> r = fileService.save(FileUtil.readBytes(format), StrUtil.format("{}-报表.xls", process.getName()));

        return r;

    }

    /**
     * 查询所有关联的流程id
     *
     * @param flowIdList
     * @return
     */
    @Override
    public R<List<String>> getAllRelatedFlowId(List<String> flowIdList) {
        List<Process> list = this.lambdaQuery()
                .eq(Process::getTenantId, TenantUtil.get())
                .in(Process::getFlowId, flowIdList)
                .list();
        Set<String> uniqueIdSet = list.stream().map(w -> w.getUniqueId()).collect(Collectors.toSet());
        List<Process> processList = this.lambdaQuery()
                .eq(Process::getTenantId, TenantUtil.get())
                .in(Process::getUniqueId, uniqueIdSet)
                .list();
        List<String> collect = processList.stream().map(w -> w.getFlowId()).collect(Collectors.toList());
        return R.success(collect);
    }
}
