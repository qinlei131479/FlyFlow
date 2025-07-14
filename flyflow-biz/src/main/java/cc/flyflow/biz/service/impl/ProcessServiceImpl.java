package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.chain.node.NodeChain;
import cc.flyflow.biz.chain.node.impl.NodeOrderHandler;
import cc.flyflow.biz.chain.node.impl.NodePrefixHandler;
import cc.flyflow.biz.entity.*;
import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.biz.mapper.ProcessMapper;
import cc.flyflow.biz.service.*;
import cc.flyflow.biz.strategy.report.ReportStrategyFactory;
import cc.flyflow.biz.utils.CoreHttpUtil;
import cc.flyflow.biz.utils.FlowUtil;
import cc.flyflow.biz.utils.FormUtil;
import cc.flyflow.biz.utils.UserUtil;
import cc.flyflow.biz.vo.ProcessVO;
import cc.flyflow.common.constants.YesNoEnum;
import cc.flyflow.common.dto.FlowSettingDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.FormItemVO;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.RootNode;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.NodeUtil;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.lock.annotation.Lock4j;
import com.mybatisflex.core.logicdelete.LogicDeleteManager;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static cc.flyflow.biz.entity.table.ProcessTableDef.PROCESS;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author xiaoge
 * @since 2023-05-25
 */
@Slf4j
@Service
public class ProcessServiceImpl extends ServiceImpl<ProcessMapper, Process> implements IProcessService, IProcessClearService {
    @Resource
    private IProcessStarterService processStarterService;
    @Resource
    private IProcessSubProcessService processSubProcessService;


    @Resource
    @Lazy
    private IProcessFormService processFormService;


    @Resource
    public IProcessMainService processMainService;


    /**
     * 根据流程唯一标识查询流程列表
     *
     * @param uniqueId
     * @return
     */
    @Override
    public R<List<ProcessVO>> getListByUniqueId(String uniqueId) {
        List<Process> processList =
                this
                        .list(QueryWrapper.create()
                                .select(PROCESS.DEFAULT_COLUMNS)
                                .eq(Process::getUniqueId, uniqueId)
                                .eq(Process::getTenantId, TenantUtil.get())
                                .eq(Process::getHidden, YesNoEnum.NO.getValue())
                                .orderBy(Process::getCreateTime, false));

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
        this.updateChain()
                .set(Process::getStop, true)
                .eq(Process::getUniqueId, byFlowId.getUniqueId())
                .eq(Process::getTenantId, TenantUtil.get())
                .update();
        //设置为主流程
        byFlowId.setStop(false);
        this.updateById(byFlowId);

        //修改主流程
        ProcessMain processMain = BeanUtil.copyProperties(byFlowId, ProcessMain.class, "id");
//        processMainService.lambdaUpdate()
//                .eq(ProcessMain::getUniqueId, byFlowId.getUniqueId())
//                .eq(ProcessMain::getTenantId, TenantUtil.get())
//                .update(processMain);

        processMainService.update(processMain, QueryWrapper.create().eq(ProcessMain::getUniqueId, byFlowId.getUniqueId())
                .eq(ProcessMain::getTenantId, TenantUtil.get()));

        return R.success();
    }

    /**
     * 获取详细数据
     *
     * @param flowId
     * @return
     */
    @Override
    public R<ProcessVO> getDetail(String flowId) {
        ProcessVO processVO = this.getProcessVO(flowId);
        if (processVO == null) {
            return R.fail("流程不存在");
        }
        return R.success(processVO);
    }

    private ProcessVO getProcessVO(String flowId) {
        Process oaForms = getByFlowId(flowId);
        if (oaForms == null) {
            return null;
        }
        String formItems = oaForms.getFormItems();


        List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItems, FormItemVO.class);

        oaForms.setFormItems(JsonUtil.toJSONString(formItemVOList));


        ProcessVO processVO = BeanUtil.copyProperties(oaForms, ProcessVO.class);


        //发起人范围
        List<ProcessStarter> processStarterList = processStarterService


                .list(QueryWrapper.create().eq(ProcessStarter::getProcessId, oaForms.getId())
                        .eq(ProcessStarter::getTenantId, TenantUtil.get()));
        List<NodeUser> rangeList = new ArrayList<>();
        for (ProcessStarter processStarter : processStarterList) {
            NodeUser nodeUser = JsonUtil.parseObject(processStarter.getData(), NodeUser.class);
            rangeList.add(nodeUser);
        }
        processVO.setRangeList(rangeList);

        return processVO;
    }


    @Override
    public Process getByFlowId(String flowId) {
        return this.getOne(QueryWrapper.create().select(PROCESS.ALL_COLUMNS).eq(Process::getFlowId, flowId));
    }



    @Override
    public Process getByFlowId(String flowId, String tenantId) {
       return  TenantManager.withoutTenantCondition(() -> {
            return this.getOne(QueryWrapper.create().select(PROCESS.ALL_COLUMNS).eq(Process::getFlowId, flowId).eq(Process::getTenantId,tenantId,StrUtil.isNotBlank(tenantId)));

        });
    }

    /**
     * 查询流程数据 包括已经被删除的
     *
     * @param flowId
     * @return
     */
    @Override
    public Process getByFlowIdContainDeleted(String flowId) {
        return LogicDeleteManager.execWithoutLogicDelete(()->{
            return this.queryChain()
                    .select(PROCESS.ALL_COLUMNS)
                    .eq(Process::getFlowId, flowId)
                    .eq(Process::getTenantId, TenantUtil.get())
                    .one();
        });
    }

    @Override
    public Process getByUniqueId(String uniqueId) {
        return this.getOne(QueryWrapper.create().select(PROCESS.ALL_COLUMNS).eq(Process::getUniqueId, uniqueId)
                .eq(Process::getHidden, YesNoEnum.NO.getValue())
                .eq(Process::getStop, YesNoEnum.NO.getValue()));
    }

    @Override
    public void updateByFlowId(Process process) {
        this

                .update(process, QueryWrapper.create().eq(Process::getFlowId, process.getFlowId()));
    }

    @Override
    public void stop(String flowId) {
        this.updateChain().set(Process::getStop, true)
                .eq(Process::getFlowId, flowId)
                .update();
    }

    /**
     * 创建流程
     * 1、Locak4j保证了同一个流程不能并发创建
     * 2、流程名称必须唯一
     *
     * @param processVO
     * @return
     */
    @Transactional
    @Lock4j(keys = {"#p0.uniqueId"}, expire = 60000, acquireTimeout = 60000, name = "createProcess")
    @Override
    public R create(ProcessVO processVO) {

        String paramUniqueId = processVO.getUniqueId();


        String tenantId = TenantUtil.get();
        {
            //名字唯一
            String name = processVO.getName();
            List<Process> processList = this
                    .list(QueryWrapper.create()
                            .select(Process::getId,Process::getUniqueId)
                            .eq(Process::getName, name)
                            .eq(Process::getTenantId, tenantId)
                            .eq(Process::getHidden, YesNoEnum.NO.getValue()));
            if (StrUtil.isNotBlank(processVO.getFlowId())) {
                Process process = this.getByFlowId(processVO.getFlowId());
                if (process == null || process.getHidden()) {
                    return R.fail("流程不存在，请退出流程重新打开编辑");
                }

                String uniqueId = process.getUniqueId();
                if (!StrUtil.equals(uniqueId, paramUniqueId)) {
                    return R.fail("流程id不匹配");
                }
                if (process.getStop()) {
                    //已停用了 但是其他的未停用 那该流程不能修改
                    Long count = this

                            .count(QueryWrapper.create().eq(Process::getTenantId, tenantId)
                                    .eq(Process::getUniqueId, uniqueId)
                                    .eq(Process::getStop, YesNoEnum.NO.getValue())
                                    .eq(Process::getHidden, YesNoEnum.NO.getValue()));
                    if (count > 0) {
                        return R.fail("流程状态已变更，请退出流程重新打开编辑");
                    }
                }


                long count = processList.stream().filter(w -> !StrUtil.equals(w.getUniqueId(), paramUniqueId)).count();
                if (count > 0) {
                    return R.fail("流程名字已存在，不能重复");
                }
            } else {
                if (!processList.isEmpty()) {
                    return R.fail("流程名字已存在，不能重复");
                }
                //判断unqiueId
                boolean exists = this.exists(QueryWrapper.create().eq(Process::getUniqueId, paramUniqueId));
                if (exists) {
                    return R.fail("流程id已存在");
                }
            }
        }
        //处理表单标记顺序
        List<FormItemVO> formItemVOPcList = JsonUtil.toList(FormItemVO.class, processVO.getFormItemsPc());
        List<FormItemVO> formItemVOList = JsonUtil.toList(FormItemVO.class, processVO.getFormItems());
        //处理表单默认配置
        for (FormItemVO formItemVO : formItemVOList) {
            FormStrategyFactory.getStrategy(formItemVO.getType()).initFormAtCreated(formItemVO);
        }
        for (FormItemVO formItemVO : formItemVOPcList) {
            FormStrategyFactory.getStrategy(formItemVO.getType()).initFormAtCreated(formItemVO);
        }

        //校验表单同一个key是否和之前的表单类型一致
        //比如同一个key V1版本是单行文本 V2版本是单选  这样不行的  报表数据错了
        if (StrUtil.isNotBlank(paramUniqueId)) {

            List<ProcessForm> processFormList = processFormService.queryChain()
                    .select(ProcessForm::getFormId,ProcessForm::getFormType)
                    .eq(ProcessForm::getUniqueId, paramUniqueId)
                    .list();

            //查询所有的表单
            Map<String, FormItemVO> formItemVOMap1 = new HashMap<>();
            List<String> formIdList1 = new ArrayList<>();
            for (FormItemVO formItemVO : formItemVOList) {
                FormStrategyFactory.getStrategy(formItemVO.getType()).putFormConfigToMap(formItemVO, formItemVOMap1, formIdList1);
            }
            for (Map.Entry<String, FormItemVO> entry : formItemVOMap1.entrySet()) {
                String formId = entry.getKey();
                String formType = entry.getValue().getType();
                boolean b = processFormList.stream().filter(w -> w.getFormId().equals(formId))
                        .anyMatch(w -> !w.getFormType().equals(formType));
                if(b){
                    return R.fail("表单id：[{}]在不同版本的表单类型不一致，请重新打开编辑",formId);
                }
            }



        }


        String processStr = processVO.getProcess();

        Node node = JsonUtil.parseObject(processStr, Node.class);
        NodeUtil.handleParentId(node, null);


        //计算表单顺序
        FormUtil.calcIdIndexAndMarkFormIndex(formItemVOList, formItemVOPcList);

        //处理发起人节点表单权限
        cc.flyflow.biz.utils.NodeUtil.handleStarterFormPerm((RootNode) node, formItemVOList);
        //处理抄送节点表单权限
        cc.flyflow.biz.utils.NodeUtil.handleCopyNode(node, formItemVOList);
        cc.flyflow.biz.utils.NodeUtil.handleClaimNode(node, formItemVOList);
        cc.flyflow.biz.utils.NodeUtil.handleApproveNode(node, formItemVOList);
        cc.flyflow.biz.utils.NodeUtil.handleHandleNode(node, formItemVOList);
        cc.flyflow.biz.utils.NodeUtil.handEmptyNode(node);

        //添加责任链处理数据
        NodeChain nodeChain = new NodeChain();
        nodeChain.addHandler(new NodeOrderHandler()).addHandler(new NodePrefixHandler());
        nodeChain.handle(node, nodeChain,formItemVOList);

        //处理表单数据


        R<String> r = CoreHttpUtil.createFlow(node, UserUtil.getCurrentUserId(), processVO.getName(), tenantId);
        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }
        String flowId = r.getData();

        //判断是否有子流程 保存子流程
        List<String> subProcessIdList = NodeUtil.selectSubProcessId(node);
        for (String subFlowId : subProcessIdList) {
            ProcessSubProcess entity = new ProcessSubProcess();
            entity.setFlowId(flowId);
            entity.setSubFlowId(subFlowId);
            entity.setTenantId(tenantId);
            processSubProcessService.save(entity);
        }


        //流程管理员
        NodeUser nodeUser = JsonUtil.parseArray(processVO.getAdmin(), NodeUser.class).get(0);

        if (StrUtil.isNotBlank(processVO.getFlowId())) {

            Process oldProcess = this.getByFlowId(processVO.getFlowId());
            if (processVO.getPublish()) {
                //如果是发布
                this.stop(processVO.getFlowId());
            }
            //修改所有的管理员
            this.updateChain().set(Process::getAdminId, nodeUser.getId())
                    .eq(Process::getUniqueId, oldProcess.getUniqueId())
                    .eq(Process::getTenantId, tenantId)
                    .update();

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

        //版本号

        int version = 1;

        if (StrUtil.isNotBlank(paramUniqueId)) {
            List<Process> processList = this
                    .list(QueryWrapper.create().select(Process::getVersion).eq(Process::getUniqueId, paramUniqueId)
                            .eq(Process::getTenantId, tenantId)
                            .orderBy(Process::getVersion, false));
            if (CollUtil.isNotEmpty(processList)) {
                version = processList.get(0).getVersion() + 1;
            }

        }
        //解析html  转成${}格式 处理数据标题格式
        FlowSettingDto processVOSettings = processVO.getSettings();
        FlowSettingDto.DataTileConfig dataTileConfig = processVOSettings.getDataTileConfig();
        String dataTitleTextContent = FlowUtil.formatDataTitleHtmlContentToText(dataTileConfig.getHtmlContent());
        dataTileConfig.setDataContent(dataTitleTextContent);

        Process p = new Process();
        p.setTenantId(tenantId);
        p.setFlowId(flowId);
        p.setName(processVO.getName());
        p.setLogo(processVO.getLogo());
        p.setSettings(processVOSettings);
        p.setGroupId(processVO.getGroupId());
        p.setFormItems(JsonUtil.toJSONString(formItemVOList));
        p.setFormItemsPc(JsonUtil.toJSONString(formItemVOPcList));
        p.setProcess(JsonUtil.toJSONString(node));
        p.setRemark(processVO.getRemark());
        p.setSort(0);
        p.setHidden(false);
        p.setStop(true);
        if (processVO.getPublish()) {
            p.setStop(false);
        }
        p.setAdminId(nodeUser.getId());
        p.setUniqueId(paramUniqueId);
        p.setAdmin(processVO.getAdmin());
        p.setRangeShow(stringBuilder.toString());
        p.setVersion(version);


        this.save(p);

        //保存到主表
        ProcessMain processMain = BeanUtil.copyProperties(p, ProcessMain.class, "id");
        boolean mainExist = processMainService.exists(QueryWrapper.create().eq(ProcessMain::getUniqueId, paramUniqueId));
        if (!mainExist) {
            processMainService.save(processMain);
        } else if (processVO.getPublish()) {
            processMainService

                    .update(processMain, QueryWrapper.create().eq(ProcessMain::getUniqueId, paramUniqueId)
                            .eq(ProcessMain::getTenantId, tenantId));
        }

        //保存范围

        if (CollUtil.isNotEmpty(nodeUserList)) {
            for (NodeUser nodeUserDto : nodeUserList) {
                ProcessStarter processStarter = new ProcessStarter();
                processStarter.setTenantId(tenantId);
                processStarter.setContainChildrenDept(nodeUserDto.getContainChildrenDept());
                processStarter.setProcessId(p.getId());
                processStarter.setFlowId(p.getFlowId());
                processStarter.setTypeId((nodeUserDto.getId()));
                processStarter.setType(nodeUserDto.getType());
                processStarter.setData(JsonUtil.toJSONString(nodeUserDto));
                processStarterService.save(processStarter);

            }
        }

        //保存表单
//        List<FormItemVO> formItemVOS = JsonUtil.parseArray(processVO.getFormItems(), FormItemVO.class);
        int index=0;
        for (FormItemVO formItemVO : formItemVOList) {
            ProcessForm processForm = new ProcessForm();
            processForm.setUniqueId(p.getUniqueId());
            processForm.setFlowId(p.getFlowId());
            processForm.setFormName(formItemVO.getName());
            processForm.setFormId(formItemVO.getId());
            processForm.setFormType(formItemVO.getType());
            processForm.setContent(formItemVO);
            processForm.setTenantId(p.getTenantId());
            processForm.setRequired(formItemVO.getRequired());
            processForm.setSortIndex(++index);
            processFormService.save(processForm);
        }


        //建立数据库表
        {
            if (StrUtil.isNotBlank(processVO.getFlowId())) {
                ReportStrategyFactory.updateDbTable(formItemVOList, p.getName(), p.getUniqueId());

            } else {
                ReportStrategyFactory.createDbTable(formItemVOList, p.getName(), p.getUniqueId());
            }
        }
        return R.success();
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
    public R update(String flowId, String type, String groupId) {
        Process process = new Process();
        process.setFlowId(flowId);
        process.setStop("stop".equals(type));
        process.setHidden("delete".equals(type));
        process.setGroupId(groupId);


        this.updateByFlowId(process);

        return R.success();
    }


    /**
     * 查询所有关联的流程id
     *
     * @param flowIdList
     * @return
     */
    @Override
    public R<List<String>> getAllRelatedFlowId(List<String> flowIdList) {
        List<Process> list = this

                .list(QueryWrapper.create().select(Process::getFlowId,Process::getUniqueId).eq(Process::getTenantId, TenantUtil.get())
                        .in(Process::getFlowId, flowIdList));
        if (CollUtil.isEmpty(list)) {
            return R.success(new ArrayList<>());
        }
        Set<String> uniqueIdSet = list.stream().map(Process::getUniqueId).collect(Collectors.toSet());
        List<Process> processList = this

                .list(QueryWrapper.create().select(Process::getFlowId,Process::getUniqueId).eq(Process::getTenantId, TenantUtil.get())
                        .in(Process::getUniqueId, uniqueIdSet));
        List<String> collect = processList.stream().map(Process::getFlowId).collect(Collectors.toList());
        return R.success(collect);
    }

    /**
     * 根据主流程id集合 获取flowIdList
     *
     * @param uniqueIdList
     * @return
     */
    @Override
    public R<List<String>> getAllRelatedFlowIdByUniqueIdList(List<String> uniqueIdList) {

        List<Process> processList = this

                .list(QueryWrapper.create().select(Process::getFlowId,Process::getUniqueId).eq(Process::getTenantId, TenantUtil.get())
                        .in(Process::getUniqueId, uniqueIdList));
        List<String> collect = processList.stream().map(Process::getFlowId).collect(Collectors.toList());
        return R.success(collect);
    }

    /**
     * 清理数据
     *
     * @param uniqueId              流程唯一id
     * @param flowIdList            process表 流程id集合
     * @param processIdList         process表的注解id集合
     * @param tenantId              租户id
     * @param processInstanceIdList
     */
    @Override
    public void clearProcess(String uniqueId, List<String> flowIdList, List<String> processIdList, String tenantId, List<String> processInstanceIdList) {

        this

                .remove(QueryWrapper.create().eq(Process::getUniqueId, uniqueId)
                        .eq(Process::getTenantId, tenantId));
    }
}
