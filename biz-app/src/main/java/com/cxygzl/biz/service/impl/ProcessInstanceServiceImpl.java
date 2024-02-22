package com.cxygzl.biz.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cxygzl.biz.api.ApiStrategyFactory;
import com.cxygzl.biz.constants.ProcessInstanceAssignUserRecordStatusEnum;
import com.cxygzl.biz.constants.ProcessInstanceNodeRecordStatusEnum;
import com.cxygzl.biz.constants.ProcessInstanceRecordStatusEnum;
import com.cxygzl.biz.entity.Process;
import com.cxygzl.biz.entity.*;
import com.cxygzl.biz.form.FormStrategyFactory;
import com.cxygzl.biz.service.*;
import com.cxygzl.biz.utils.CoreHttpUtil;
import com.cxygzl.biz.utils.DataUtil;
import com.cxygzl.biz.utils.FormUtil;
import com.cxygzl.biz.vo.ExportDataVo;
import com.cxygzl.biz.vo.ProcessDataQueryVO;
import com.cxygzl.biz.vo.ProcessInstanceCopyVo;
import com.cxygzl.biz.vo.ProcessInstanceRecordVO;
import com.cxygzl.biz.vo.node.NodeImageVO;
import com.cxygzl.common.constants.*;
import com.cxygzl.common.dto.*;
import com.cxygzl.common.dto.flow.FormItemVO;
import com.cxygzl.common.dto.flow.Node;
import com.cxygzl.common.dto.flow.NodeUser;
import com.cxygzl.common.dto.third.DeptDto;
import com.cxygzl.common.dto.third.UserDto;
import com.cxygzl.common.utils.JsonUtil;
import com.cxygzl.common.utils.TenantUtil;
import lombok.extern.slf4j.Slf4j;
import org.anyline.entity.DataRow;
import org.anyline.service.AnylineService;
import org.apache.poi.xssf.usermodel.XSSFRichTextString;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 实例进程服务
 */
@Service
@Slf4j
public class ProcessInstanceServiceImpl implements IProcessInstanceService {
    @Resource
    private IFileService fileService;
    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;
    @Resource
    private IProcessInstanceCopyService processCopyService;

    @Resource
    private IProcessInstanceOperRecordService processInstanceOperRecordService;

    @Resource
    private IProcessNodeDataService processNodeDataService;

    @Resource
    private IProcessService processService;
    @Resource
    private IProcessInstanceNodeRecordService processNodeRecordService;
    @Resource
    private IProcessInstanceAssignUserRecordService processNodeRecordAssignUserService;
    @Resource
    private RedisTemplate redisTemplate;

    @Resource
    private AnylineService anylineService;
    @Resource
    @Lazy
    private IRemoteService remoteService;

    /**
     * 消息通知事件
     *
     * @param messageDto
     * @return
     */
    @Override
    public R notifyMsgEvent(NotifyMessageDto messageDto) {
        return CoreHttpUtil.notifyMsgEvent(messageDto);
    }

    /**
     * 启动流程
     *
     * @param processInstanceParamDto
     * @return
     */
    @Override
    public R startProcessInstance(ProcessInstanceParamDto processInstanceParamDto) {
        String uniqueId = processInstanceParamDto.getUniqueId();


        //业务key
        Process process = processService.getByUniqueId(uniqueId);
        if (process == null) {
            return R.fail("流程不存在");
        }
        if (process.getHidden() || process.getStop()) {
            return R.fail("流程被禁用");
        }
        if (StrUtil.isNotBlank(processInstanceParamDto.getFlowId())) {
            if (!StrUtil.equals(process.getFlowId(), processInstanceParamDto.getFlowId())) {
                return R.fail("流程不存在");
            }
        }
        processInstanceParamDto.setFlowId(process.getFlowId());


        String userId = StpUtil.getLoginIdAsString();


        UserDto user = ApiStrategyFactory.getStrategy().getUser(userId);


        processInstanceParamDto.setStartUserId(String.valueOf(userId));
        Map<String, Object> paramMap = processInstanceParamDto.getParamMap();
        NodeUser rootUser = NodeUser.builder().id(userId).name(user.getName()).type(NodeUserTypeEnum.USER.getKey()).build();
        paramMap.put(ProcessInstanceConstant.VariableKey.STARTER, CollUtil.newArrayList(rootUser));


        processInstanceParamDto.setBizKey(process.getUniqueId());


        //判断字段格式
        String formItems = process.getFormItems();
        List<FormItemVO> formItemVOS = JsonUtil.parseArray(formItems, FormItemVO.class);
        R checkValueResult = FormStrategyFactory.checkValue(formItemVOS, paramMap);
        if (!checkValueResult.isOk()) {
            return R.fail(checkValueResult.getMsg());
        }


        com.cxygzl.common.dto.R<String> r = CoreHttpUtil.startProcess(processInstanceParamDto);

        if (!r.isOk()) {
            return com.cxygzl.common.dto.R.fail(r.getMsg());
        }
        String data = r.getData();


        processInstanceOperRecordService.saveStartProcessRecord(userId, data, processInstanceParamDto.getFlowId());


        return com.cxygzl.common.dto.R.success(data);
    }

    /**
     * 查询当前登录用户的待办任务
     *
     * @param pageVO
     * @return
     */
    @Override
    public R queryMineTask(PageDto pageVO) {

        TaskQueryParamDto taskQueryParamDto = BeanUtil.copyProperties(pageVO, TaskQueryParamDto.class);
        taskQueryParamDto.setAssign(StpUtil.getLoginIdAsString());

        com.cxygzl.common.dto.R<PageResultDto<TaskDto>> r = CoreHttpUtil.queryTodoTask(taskQueryParamDto);


        PageResultDto<TaskDto> pageResultDto = r.getData();
        List<TaskDto> records = pageResultDto.getRecords();
        if (CollUtil.isEmpty(records)) {
            return com.cxygzl.common.dto.R.success(pageResultDto);

        }


        Set<String> processInstanceIdSet = records.stream().map(w -> w.getProcessInstanceId()).collect(Collectors.toSet());

        //流程实例记录
        List<ProcessInstanceRecord> processInstanceRecordList = processInstanceRecordService.lambdaQuery()
                .in(ProcessInstanceRecord::getProcessInstanceId, processInstanceIdSet)
                .in(ProcessInstanceRecord::getTenantId, TenantUtil.get())
                .list();

        //发起人
        Set<String> startUserIdSet =
                processInstanceRecordList.stream().map(w -> w.getUserId()).collect(Collectors.toSet());

        List<UserDto> startUserList = new ArrayList<>();
        {
            for (String userIds : startUserIdSet) {
                UserDto user = ApiStrategyFactory.getStrategy().getUser(userIds);
                startUserList.add(user);
            }
        }
        //流程配置
        Set<String> flowIdSet = processInstanceRecordList.stream().map(w -> w.getFlowId()).collect(Collectors.toSet());
        List<Process> processList = processService.lambdaQuery()
                .in(Process::getFlowId, flowIdSet)
                .eq(Process::getTenantId, TenantUtil.get())
                .list();


        for (TaskDto record : records) {

            Node node = processNodeDataService.getNode(record.getFlowId(), record.getNodeId()).getData();
            if (node != null) {
                record.setNodeType(node.getType());
            }


            ProcessInstanceRecord processInstanceRecord = processInstanceRecordList.stream().filter(w -> StrUtil.equals(w.getProcessInstanceId(),
                    record.getProcessInstanceId())).findAny().orElse(null);

            if (processInstanceRecord != null) {

                record.setProcessName(processInstanceRecord.getName());

                UserDto startUser = startUserList.stream().filter(w -> w.getId()
                        .equals(processInstanceRecord.getUserId())).findAny().orElse(null);

                record.setRootUserId(processInstanceRecord.getUserId());
                record.setGroupName(processInstanceRecord.getGroupName());
                record.setRootUserName(startUser.getName());
                record.setRootUserAvatarUrl(startUser.getAvatarUrl());
                record.setStartTime(processInstanceRecord.getCreateTime());
                record.setProcessInstanceBizCode(processInstanceRecord.getProcessInstanceBizCode());


            }
            //是否是子流程发起任务
            Map<String, Object> paramMap = record.getParamMap();
            {
                Object subProcessStarterNode =
                        paramMap.get(ProcessInstanceConstant.VariableKey.SUB_PROCESS_STARTER_NODE);
                Object rejectStarterNode = paramMap.get(ProcessInstanceConstant.VariableKey.REJECT_TO_STARTER_NODE);
                record.setSubProcessStarterTask(Convert.toBool(subProcessStarterNode, false) && rejectStarterNode == null);


            }
            //处理表单数据
            Process process = processList.stream().filter(w -> StrUtil.equals(w.getFlowId(), record.getFlowId())).findAny().orElse(null);
            if (process != null) {
                List<Dict> formValueShowList = getFormValueShowList(process, record.getFlowId(), record.getNodeId(), paramMap);

                record.setFormValueShowList(formValueShowList);
            }


        }


        return com.cxygzl.common.dto.R.success(pageResultDto);
    }

    private static void buildFormValueShow(Map<String, Object> paramMap, List<FormItemVO> formItemVOList,
                                           Map<String, String> formPermMap, List<Dict> formValueShowList) {
        for (FormItemVO formItemVO : formItemVOList) {
//            if (formValueMap.size() >= 3) {
//                break;
//            }
            String id = formItemVO.getId();
            String formItemVOName = formItemVO.getName();

            String perm = formPermMap.get(id);
            if (StrUtil.isBlank(perm) || ProcessInstanceConstant.FormPermClass.HIDE.equals(perm)) {
                continue;
            }
            Object o = paramMap.get(id);
            if (o == null || StrUtil.isBlankIfStr(o)) {
                formValueShowList.add(Dict.create().set("key", formItemVOName).set("label", ""));
                continue;
            }
            //表单类型
            String type = formItemVO.getType();

            if (StrUtil.equalsAny(type,
                    FormTypeEnum.LAYOUT.getType()
            )) {
                Object formItemListSub = formItemVO.getProps().getValue();

                List<Object> valueList = com.cxygzl.common.utils.JsonUtil.toList(Object.class, o);
                for (Object o1 : valueList) {
                    buildFormValueShow(Convert.toMap(String.class, Object.class, o1), com.cxygzl.common.utils.JsonUtil.toList(FormItemVO.class, formItemListSub), formPermMap, formValueShowList);

                }
            } else {
                if (o == null || StrUtil.isBlankIfStr(o)) {
                    formValueShowList.add(Dict.create().set("key", formItemVOName).set("label", ""));
                    return;

                }
                String label = FormStrategyFactory.getStrategy(type).getProcessInstanceExcelShow(JsonUtil.toJSONString(o));
                formValueShowList.add(Dict.create().set("key", formItemVOName).set("label", label));

            }


        }
    }

    /**
     * 查询已办任务
     *
     * @param pageVO
     * @return
     */
    @Override
    public R queryMineEndTask(ProcessDataQueryVO pageVO) {
        TaskQueryParamDto taskQueryParamDto = BeanUtil.copyProperties(pageVO, TaskQueryParamDto.class);
        taskQueryParamDto.setAssign(StpUtil.getLoginIdAsString());

        com.cxygzl.common.dto.R<PageResultDto<TaskDto>> r = CoreHttpUtil.queryCompletedTask(taskQueryParamDto);


        PageResultDto<TaskDto> pageResultDto = r.getData();
        List<TaskDto> records = pageResultDto.getRecords();
        if (CollUtil.isEmpty(records)) {
            return com.cxygzl.common.dto.R.success(pageResultDto);

        }


        Set<String> processInstanceIdSet = records.stream().map(w -> w.getProcessInstanceId()).collect(Collectors.toSet());

        //流程实例记录
        List<ProcessInstanceRecord> processInstanceRecordList = processInstanceRecordService.lambdaQuery().in(ProcessInstanceRecord::getProcessInstanceId,
                processInstanceIdSet).list();

        //发起人
        Set<String> startUserIdSet =
                processInstanceRecordList.stream().map(w -> w.getUserId()).collect(Collectors.toSet());

        List<UserDto> startUserList = new ArrayList<>();
        {
            for (String userIds : startUserIdSet) {
                UserDto user = ApiStrategyFactory.getStrategy().getUser(userIds);
                startUserList.add(user);
            }
        }
        //流程配置
        Set<String> flowIdSet = processInstanceRecordList.stream().map(w -> w.getFlowId()).collect(Collectors.toSet());
        List<Process> processList = processService.lambdaQuery().in(Process::getFlowId, flowIdSet).list();

        for (TaskDto record : records) {

            ProcessInstanceRecord processInstanceRecord = processInstanceRecordList.stream().filter(w -> StrUtil.equals(w.getProcessInstanceId(),
                    record.getProcessInstanceId())).findAny().orElse(null);

            if (processInstanceRecord != null) {

                record.setProcessName(processInstanceRecord.getName());


                UserDto startUser = startUserList.stream().filter(w -> w.getId()
                        .equals(processInstanceRecord.getUserId())).findAny().orElse(null);
                record.setRootUserId(processInstanceRecord.getUserId());
                record.setGroupName(processInstanceRecord.getGroupName());
                record.setRootUserName(startUser.getName());
                record.setRootUserAvatarUrl(startUser.getAvatarUrl());
                record.setStartTime(processInstanceRecord.getCreateTime());
                record.setProcessInstanceResult(processInstanceRecord.getResult());
                record.setProcessInstanceBizCode(processInstanceRecord.getProcessInstanceBizCode());
            }
            Map<String, Object> paramMap = new LinkedHashMap<>();
            {

                List<ProcessInstanceAssignUserRecord> list = processNodeRecordAssignUserService.lambdaQuery()
                        .eq(ProcessInstanceAssignUserRecord::getTaskId, record.getTaskId())
                        .eq(ProcessInstanceAssignUserRecord::getUserId, StpUtil.getLoginIdAsString())
                        .eq(ProcessInstanceAssignUserRecord::getExecutionId, record.getExecutionId())
                        .eq(ProcessInstanceAssignUserRecord::getStatus, ProcessInstanceAssignUserRecordStatusEnum.YJS.getCode())

                        .orderByDesc(ProcessInstanceAssignUserRecord::getEndTime)
                        .list();

                if (CollUtil.isNotEmpty(list)) {
                    String data = list.get(0).getData();
                    if (StrUtil.isNotBlank(data)) {
                        Map<String, Object> collect = JsonUtil.parseObject(data, new JsonUtil.TypeReference<Map<String, Object>>() {
                        });
                        paramMap.putAll(collect);

                    }
                }

            }

            //处理表单数据
            Process process = processList.stream().filter(w -> StrUtil.equals(w.getFlowId(), record.getFlowId())).findFirst().get();
            List<Dict> formValueShowList = getFormValueShowList(process, record.getFlowId(), record.getNodeId(), paramMap);

            record.setFormValueShowList(formValueShowList);
        }


        return R.success(pageResultDto);
    }

    /**
     * 查询已办任务的流程实例
     *
     * @param pageVO
     * @return
     */
    @Override
    public R queryMineDoneProcessInstance(ProcessDataQueryVO pageVO) {

        List<String> flowIdList = pageVO.getFlowIdList();
        if (CollUtil.isNotEmpty(flowIdList)) {
            flowIdList = processService.getAllRelatedFlowId(flowIdList).getData();
        }

        ProcessQueryParamDto processQueryParamDto = BeanUtil.copyProperties(pageVO, ProcessQueryParamDto.class);
        processQueryParamDto.setAssign(StpUtil.getLoginIdAsString());
        processQueryParamDto.setFlowIdList(flowIdList);
        R<PageResultDto<ProcessInstanceDto>> r = CoreHttpUtil.queryCompletedProcessInstance(processQueryParamDto);

        PageResultDto<ProcessInstanceDto> pageResultDto = r.getData();
        List<ProcessInstanceDto> records = pageResultDto.getRecords();
        if (CollUtil.isEmpty(records)) {
            return com.cxygzl.common.dto.R.success(pageResultDto);

        }


        Set<String> processInstanceIdSet = records.stream().map(w -> w.getProcessInstanceId()).collect(Collectors.toSet());

        //流程实例记录
        List<ProcessInstanceRecord> processInstanceRecordList = processInstanceRecordService.lambdaQuery().in(ProcessInstanceRecord::getProcessInstanceId,
                processInstanceIdSet).list();

        //发起人
        Set<String> startUserIdSet =
                processInstanceRecordList.stream().map(w -> w.getUserId()).collect(Collectors.toSet());

        List<UserDto> startUserList = new ArrayList<>();
        {
            for (String userIds : startUserIdSet) {
                UserDto user = ApiStrategyFactory.getStrategy().getUser(userIds);
                startUserList.add(user);
            }
        }


        for (ProcessInstanceDto record : records) {

            ProcessInstanceRecord processInstanceRecord = processInstanceRecordList.stream().filter(w -> StrUtil.equals(w.getProcessInstanceId(),
                    record.getProcessInstanceId())).findAny().orElse(null);

            if (processInstanceRecord != null) {

                record.setProcessName(processInstanceRecord.getName());


                UserDto startUser = startUserList.stream().filter(w -> w.getId()
                        .equals(processInstanceRecord.getUserId())).findAny().orElse(null);
                record.setGroupName(processInstanceRecord.getGroupName());
                record.setStartUserName(startUser.getName());
                record.setProcessInstanceResult(processInstanceRecord.getResult());
                record.setProcessInstanceStatus(processInstanceRecord.getStatus());
            }

        }

        return R.success(pageResultDto);
    }

    /**
     * 流程结束
     *
     * @param processInstanceParamDto
     * @return
     */
    @Override
    public com.cxygzl.common.dto.R end(ProcessInstanceParamDto processInstanceParamDto) {
        processInstanceRecordService.lambdaUpdate()
                .set(ProcessInstanceRecord::getEndTime, new Date())
                .set(!processInstanceParamDto.getCancel(), ProcessInstanceRecord::getStatus,
                        ProcessInstanceRecordStatusEnum.YJS.getCode())
                .set(processInstanceParamDto.getCancel(), ProcessInstanceRecord::getStatus, ProcessInstanceRecordStatusEnum.YCX.getCode())
                .set(processInstanceParamDto.getCancel(), ProcessInstanceRecord::getResult, ApproveResultEnum.CANCEL.getValue())
                .set(!processInstanceParamDto.getCancel(), ProcessInstanceRecord::getResult, processInstanceParamDto.getResult())
                .eq(ProcessInstanceRecord::getProcessInstanceId, processInstanceParamDto.getProcessInstanceId())
                .eq(ProcessInstanceRecord::getTenantId, processInstanceParamDto.getTenantId())
                .eq(ProcessInstanceRecord::getStatus, ProcessInstanceRecordStatusEnum.JXZ.getCode())
                .update(new ProcessInstanceRecord());

        //通知第三方
        if (processInstanceParamDto.getCancel()) {
            ApiStrategyFactory.getStrategy().stopProcessInstance(BeanUtil.copyProperties(processInstanceParamDto, com.cxygzl.common.dto.third.ProcessInstanceParamDto.class));
        } else {
            ApiStrategyFactory.getStrategy().completeProcessInstance(BeanUtil.copyProperties(processInstanceParamDto, com.cxygzl.common.dto.third.ProcessInstanceParamDto.class));
        }


        // 流程结束 修改状态
        String flowId = processInstanceParamDto.getFlowId();
        Process process = processService.getByFlowId(flowId);

        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.lambdaQuery().eq(ProcessInstanceRecord::getProcessInstanceId, processInstanceParamDto.getProcessInstanceId())
                .eq(ProcessInstanceRecord::getTenantId, processInstanceParamDto.getTenantId()).one();

        DataRow dataRow = anylineService.query(StrUtil.format("tb_{}", process.getUniqueId()),
                StrUtil.format("process_instance_id:{}", processInstanceParamDto.getProcessInstanceId()),
                StrUtil.format("tenant_id:{}", processInstanceParamDto.getTenantId())
        );

        //处理报表数据
        String formItems = process.getFormItems();
        List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItems, FormItemVO.class);
        FormStrategyFactory.buildUpdateSql(formItemVOList,
                processInstanceParamDto.getParamMap(), processInstanceRecord.getStatus(),
                processInstanceRecord.getResult(), dataRow,new Date()
        );
        anylineService.update(dataRow);
        return com.cxygzl.common.dto.R.success();
    }

    /**
     * 变量修改了事件
     *
     * @param processInstanceVariableDto 流程实例变量对象
     * @return
     */
    @Override
    public R variableUpdatedEvent(ProcessInstanceVariableDto processInstanceVariableDto) {
        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.lambdaQuery()
                .eq(ProcessInstanceRecord::getProcessInstanceId, processInstanceVariableDto.getProcessInstanceId())
                .eq(ProcessInstanceRecord::getTenantId, processInstanceVariableDto.getTenantId()).one();

        String flowId = processInstanceRecord.getFlowId();
        Process process = processService.getByFlowId(flowId);


        //查询报表行数据
        DataRow dataRow = anylineService.query(StrUtil.format("tb_{}", process.getUniqueId()),
                StrUtil.format("process_instance_id:{}", processInstanceVariableDto.getProcessInstanceId()),
                StrUtil.format("tenant_id:{}", processInstanceVariableDto.getTenantId())
        );

        String redisKey = StrUtil.format("flow_variable_{}", flowId);

        //先从redis中获取 如果不存在  就直接返回true
        HashOperations hashOperations = redisTemplate.opsForHash();
        Map entries = hashOperations.entries(redisKey);
        if(CollUtil.isNotEmpty(entries)){
            if(!entries.containsKey(processInstanceVariableDto.getVariableName())){
                return R.success();
            }
        }


        //构建变量
        Map<String,Object> paramMap=new HashMap<>();
        paramMap.put(processInstanceVariableDto.getVariableName(),processInstanceVariableDto.getVariableValue());

        //处理报表数据
        String formItems = process.getFormItems();
        List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItems, FormItemVO.class);
        if(CollUtil.isEmpty(entries)) {

            //将变量id放到redis中
            for (FormItemVO formItemVO : formItemVOList) {
                hashOperations.put(redisKey, formItemVO.getId(), "");
            }
        }
        FormStrategyFactory.buildUpdateSql(formItemVOList,
                paramMap, processInstanceRecord.getStatus(),
                processInstanceRecord.getResult(), dataRow,null
        );
        anylineService.update(dataRow);
        return com.cxygzl.common.dto.R.success();
    }

    /**
     * 查询我发起的
     *
     * @param pageDto
     * @return
     */
    @Override
    public R queryMineStarted(ProcessDataQueryVO pageDto) {

        String userId = StpUtil.getLoginIdAsString();

        //查询所有的流程id
        List<String> allFlowIdList = new ArrayList<>();
        if (CollUtil.isNotEmpty(pageDto.getFlowIdList())) {
            List<String> data = processService.getAllRelatedFlowId(pageDto.getFlowIdList()).getData();
            allFlowIdList.addAll(data);
        }

        Page<ProcessInstanceRecord> instanceRecordPage = processInstanceRecordService.lambdaQuery()
                .eq(ProcessInstanceRecord::getUserId, userId)
                .eq(ProcessInstanceRecord::getTenantId, TenantUtil.get())
                .in(CollUtil.isNotEmpty(allFlowIdList), ProcessInstanceRecord::getFlowId,
                        allFlowIdList)
                .orderByDesc(ProcessInstanceRecord::getCreateTime)
                .page(new Page<>(pageDto.getPageNum(), pageDto.getPageSize()));

        List<ProcessInstanceRecord> records = instanceRecordPage.getRecords();
        if (CollUtil.isEmpty(records)) {
            return com.cxygzl.common.dto.R.success(instanceRecordPage);
        }


        //流程配置
        Set<String> flowIdSet = records.stream().map(w -> w.getFlowId()).collect(Collectors.toSet());
        List<Process> processList = processService.lambdaQuery()
                .in(Process::getFlowId, flowIdSet)
                .eq(Process::getTenantId, TenantUtil.get())
                .list();

        List<ProcessInstanceRecordVO> processInstanceRecordVOList = BeanUtil.copyToList(records, ProcessInstanceRecordVO.class);

        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(userId);

        for (ProcessInstanceRecordVO record : processInstanceRecordVOList) {
            String formData = record.getFormData();


            //处理表单数据
            Process process = processList.stream().filter(w -> StrUtil.equals(w.getFlowId(), record.getFlowId())).findFirst().get();
            List<Dict> formValueShowList = getFormValueShowList(process, record.getFlowId(), ProcessInstanceConstant.VariableKey.STARTER, JsonUtil.parseObject(formData, new JsonUtil.TypeReference<Map<String, Object>>() {
            }));

            String settings = process.getSettings();
            FlowSettingDto flowSettingDto = JsonUtil.parseObject(settings, FlowSettingDto.class);

            record.setFormValueShowList(formValueShowList);
            record.setFormData(null);
            record.setProcess(null);
            record.setRootUserAvatarUrl(userDto.getAvatarUrl());
            record.setRootUserName(userDto.getName());
            record.setCancelEnable(false);
            if (record.getStatus() == ProcessInstanceRecordStatusEnum.JXZ.getCode()) {
                if (flowSettingDto != null) {
                    FlowSettingDto.Cancel cancel = flowSettingDto.getCancel();
                    if (cancel != null && cancel.getEnable()) {
                        Integer num = cancel.getNum();
                        if (DateUtil.offsetDay(record.getCreateTime(), num).after(new Date())) {

                            record.setCancelEnable(true);
                        }
                    }
                }
                //进行中  查询谁在处理
                List<TaskDto> taskDtoList = CoreHttpUtil.queryTaskAssignee(null, record.getProcessInstanceId()).getData();
                if (!taskDtoList.isEmpty()) {
                    //正则处理人
                    Set<String> taskAssign = taskDtoList.stream().map(w -> w.getAssign()).collect(Collectors.toSet());
                    String taskAssignId = CollUtil.newArrayList(taskAssign).get(0);
                    UserDto userDto1 = ApiStrategyFactory.getStrategy().getUser(taskAssignId);
                    if (taskAssign.size() == 1) {
                        record.setTaskAssignShow(userDto1.getName());
                    } else {
                        String format = StrUtil.format("{}等{}人", userDto1.getName(), taskAssign.size());
                        record.setTaskAssignShow(format);
                    }
                }

            }

        }
        Page page = BeanUtil.copyProperties(instanceRecordPage, Page.class);
        page.setRecords(processInstanceRecordVOList);


        return com.cxygzl.common.dto.R.success(page);
    }

    /**
     * 查询流程实例
     *
     * @param pageDto
     * @return
     */
    @Override
    public R queryList(ProcessDataQueryVO pageDto) {


        //查询所有的流程id
        List<String> allFlowIdList = new ArrayList<>();
        if (CollUtil.isNotEmpty(pageDto.getFlowIdList())) {
            List<String> data = processService.getAllRelatedFlowId(pageDto.getFlowIdList()).getData();
            allFlowIdList.addAll(data);
        }

        List<NodeUser> starterList = pageDto.getStarterList();
        List<String> startTime = pageDto.getStartTime();
        List<String> finishTime = pageDto.getFinishTime();
        Page<ProcessInstanceRecord> instanceRecordPage = processInstanceRecordService.lambdaQuery()
                .eq(ProcessInstanceRecord::getTenantId, TenantUtil.get())
                .in(CollUtil.isNotEmpty(allFlowIdList), ProcessInstanceRecord::getFlowId,
                        allFlowIdList)
                .eq(pageDto.getStatus() != null, ProcessInstanceRecord::getStatus, pageDto.getStatus())
                .ge(CollUtil.isNotEmpty(startTime) && startTime.size() >= 2, ProcessInstanceRecord::getCreateTime,
                        (CollUtil.isNotEmpty(startTime) && startTime.size() >= 2) ? (DateUtil.parseDate(startTime.get(0))) : null
                )
                .le(CollUtil.isNotEmpty(startTime) && startTime.size() >= 2, ProcessInstanceRecord::getCreateTime,
                        (CollUtil.isNotEmpty(startTime) && startTime.size() >= 2) ? (DateUtil.endOfDay(DateUtil.parseDate(startTime.get(1)))) : null
                )
                .ge(CollUtil.isNotEmpty(finishTime) && finishTime.size() >= 2, ProcessInstanceRecord::getEndTime,
                        (CollUtil.isNotEmpty(finishTime) && finishTime.size() >= 2) ? (DateUtil.parseDate(finishTime.get(0))) : null
                )
                .le(CollUtil.isNotEmpty(finishTime) && finishTime.size() >= 2, ProcessInstanceRecord::getEndTime,
                        (CollUtil.isNotEmpty(finishTime) && finishTime.size() >= 2) ? (DateUtil.endOfDay(DateUtil.parseDate(finishTime.get(1)))) : null
                )
                .in(CollUtil.isNotEmpty(starterList), ProcessInstanceRecord::getUserId, starterList == null ? new ArrayList<>() : starterList.stream().map(w -> w.getId()).collect(Collectors.toList()))
                .eq(StrUtil.isNotBlank(pageDto.getProcessBizCode()), ProcessInstanceRecord::getProcessInstanceBizCode, pageDto.getProcessBizCode())
                .orderByDesc(ProcessInstanceRecord::getCreateTime)
                .page(new Page<>(pageDto.getPageNum(), pageDto.getPageSize()));

        List<ProcessInstanceRecord> records = instanceRecordPage.getRecords();
        if (CollUtil.isEmpty(records)) {
            return com.cxygzl.common.dto.R.success(instanceRecordPage);
        }


        //流程配置
        Set<String> flowIdSet = records.stream().map(w -> w.getFlowId()).collect(Collectors.toSet());
        List<Process> processList = processService.lambdaQuery()
                .in(Process::getFlowId, flowIdSet)
                .eq(Process::getTenantId, TenantUtil.get())
                .list();

        List<ProcessInstanceRecordVO> processInstanceRecordVOList = BeanUtil.copyToList(records, ProcessInstanceRecordVO.class);


        for (ProcessInstanceRecordVO record : processInstanceRecordVOList) {
            String formData = record.getFormData();

            UserDto userDto = ApiStrategyFactory.getStrategy().getUser(record.getUserId());

            //处理表单数据
            Process process = processList.stream().filter(w -> StrUtil.equals(w.getFlowId(), record.getFlowId())).findFirst().get();
            List<Dict> formValueShowList = getFormValueShowList(process, record.getFlowId(), ProcessInstanceConstant.VariableKey.STARTER, JsonUtil.parseObject(formData, new JsonUtil.TypeReference<Map<String, Object>>() {
            }));

            record.setFormValueShowList(formValueShowList);
            record.setFormData(null);
            record.setProcess(null);
            record.setRootUserAvatarUrl(userDto.getAvatarUrl());
            record.setRootUserName(userDto.getName());

        }
        Page page = BeanUtil.copyProperties(instanceRecordPage, Page.class);
        page.setRecords(processInstanceRecordVOList);


        return com.cxygzl.common.dto.R.success(page);
    }

    /**
     * 查询流程实例详情
     *
     * @param processInstanceId
     * @return
     */
    @Override
    public R queryDetailByProcessInstanceId(String processInstanceId) {


        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.lambdaQuery()
                .eq(ProcessInstanceRecord::getProcessInstanceId, processInstanceId)
                .eq(ProcessInstanceRecord::getTenantId, TenantUtil.get())
                .one();

        Process process = processService.getByFlowId(processInstanceRecord.getFlowId());

        ProcessInstanceRecordVO record = BeanUtil.copyProperties(processInstanceRecord, ProcessInstanceRecordVO.class);


        //流程配置

        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(processInstanceRecord.getUserId());


        VariableQueryParamDto variableQueryParamDto = new VariableQueryParamDto();
        variableQueryParamDto.setExecutionId(processInstanceId);
        Map<String, Object> data = CoreHttpUtil.queryVariables(variableQueryParamDto).getData();


        List<Dict> formValueShowList = getFormValueShowList(process, record.getFlowId(), null, data);

        record.setFormValueShowList(formValueShowList);
        record.setFormData(null);
        record.setProcess(null);
        record.setRootUserAvatarUrl(userDto.getAvatarUrl());
        record.setRootUserName(userDto.getName());
        record.setCancelEnable(false);

        if (record.getStatus() == ProcessInstanceRecordStatusEnum.JXZ.getCode()) {


            String settings = process.getSettings();
            FlowSettingDto flowSettingDto = JsonUtil.parseObject(settings, FlowSettingDto.class);

            FlowSettingDto.Cancel cancel = flowSettingDto.getCancel();
            if (cancel != null && cancel.getEnable()) {
                Integer num = cancel.getNum();
                if (DateUtil.offsetDay(record.getCreateTime(), num).after(new Date())) {

                    record.setCancelEnable(true);
                }
            }


        }

        return com.cxygzl.common.dto.R.success(record);
    }

    /**
     * 查询抄送给我的
     *
     * @param pageDto
     * @return
     */
    @Override
    public R queryMineCC(ProcessDataQueryVO pageDto) {

        String userId = StpUtil.getLoginIdAsString();

        Page<ProcessInstanceCopy> page = processCopyService.lambdaQuery()
                .eq(ProcessInstanceCopy::getUserId, userId)
                .eq(ProcessInstanceCopy::getTenantId, TenantUtil.get())
                .in(CollUtil.isNotEmpty(pageDto.getFlowIdList()), ProcessInstanceCopy::getFlowId,
                        pageDto.getFlowIdList())
                .orderByDesc(ProcessInstanceCopy::getNodeTime)
                .page(new Page<>(pageDto.getPageNum(), pageDto.getPageSize()));

        List<ProcessInstanceCopy> records = page.getRecords();

        List<ProcessInstanceCopyVo> processCopyVoList = BeanUtil.copyToList(records, ProcessInstanceCopyVo.class);

        if (CollUtil.isNotEmpty(records)) {

            //发起人
            Set<String> startUserIdSet = records.stream().map(w -> w.getStartUserId()).collect(Collectors.toSet());

            List<UserDto> startUserList = new ArrayList<>();
            for (String s : startUserIdSet) {
                UserDto user = ApiStrategyFactory.getStrategy().getUser(s);
                startUserList.add(user);
            }
            Set<String> processInstanceIdSet = records.stream().map(w -> w.getProcessInstanceId()).collect(Collectors.toSet());

            //流程实例记录
            List<ProcessInstanceRecord> processInstanceRecordList = processInstanceRecordService.lambdaQuery()
                    .in(ProcessInstanceRecord::getProcessInstanceId, processInstanceIdSet)
                    .eq(ProcessInstanceRecord::getTenantId, TenantUtil.get())
                    .list();

            //流程配置
            Set<String> flowIdSet = processInstanceRecordList.stream().map(w -> w.getFlowId()).collect(Collectors.toSet());
            List<Process> processList = processService.lambdaQuery()
                    .in(Process::getFlowId, flowIdSet)
                    .eq(Process::getTenantId, TenantUtil.get())
                    .list();


            for (ProcessInstanceCopyVo record : processCopyVoList) {

                ProcessInstanceRecord processInstanceRecord = processInstanceRecordList.stream().filter(w -> StrUtil.equals(w.getProcessInstanceId(),
                        record.getProcessInstanceId())).findFirst().get();


                UserDto startUser = startUserList.stream().filter(w -> w.getId()
                        .equals(record.getStartUserId())).findAny().orElse(null);
                record.setStartUserName(startUser.getName());


                Process process = processList.stream().filter(w -> StrUtil.equals(w.getFlowId(), record.getFlowId())).findFirst().get();

                List<Dict> formValueShowList = getFormValueShowList(process, record.getFlowId(), ProcessInstanceConstant.VariableKey.STARTER, JsonUtil.parseObject(record.getFormData(), new JsonUtil.TypeReference<Map<String, Object>>() {
                }));

                record.setFormValueShowList(formValueShowList);
                record.setFormData(null);
                record.setProcessInstanceResult(processInstanceRecord.getResult());
                record.setProcessInstanceBizCode(processInstanceRecord.getProcessInstanceBizCode());

            }
        }

        Page p = BeanUtil.copyProperties(page, Page.class);

        p.setRecords(processCopyVoList);

        return com.cxygzl.common.dto.R.success(p);
    }

    /**
     * 获取列表 显示的表单数据 姓名：张三 格式
     *
     * @param process
     * @param flowId
     * @param nodeId
     * @param paramMap
     * @return
     */
    private List<Dict> getFormValueShowList(Process process, String flowId, String nodeId, Map<String, Object> paramMap) {
        String formItems = process.getFormItems();
        List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItems, FormItemVO.class);

        Map<String, String> formPermMap = new HashMap<>();

        if (StrUtil.isNotBlank(nodeId)) {
            Node node = processNodeDataService.getNode(flowId, nodeId).getData();
            Map<String, String> map = node.getFormPerms();
            if (node.getType().intValue() != NodeTypeEnum.SIGN_CONTRACT.getValue()) {
                formPermMap.putAll(map);

            }
        } else {
            for (FormItemVO formItemVO : formItemVOList) {
                formPermMap.put(formItemVO.getId(), ProcessInstanceConstant.FormPermClass.READ);
            }
        }


        List<Dict> formValueShowList = new ArrayList<>();


        buildFormValueShow(paramMap, formItemVOList, formPermMap, formValueShowList);

        List<Dict> list = formValueShowList.size() > 3 ? (formValueShowList.subList(0, 3)) : formValueShowList;
        return list;
    }

    /**
     * 显示流程实例图片
     *
     * @param procInsId
     * @return
     */
    @Override
    public R showImg(String procInsId) {

        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.lambdaQuery()
                .eq(ProcessInstanceRecord::getProcessInstanceId, procInsId)
                .eq(ProcessInstanceRecord::getTenantId, TenantUtil.get())
                .one();
        String flowId = processInstanceRecord.getFlowId();
        Process process = processService.getByFlowId(flowId);
        String content = process.getProcess();
        Node node = JsonUtil.parseObject(content, Node.class);
        // NodeUtil.addEndNode(node);


        NodeImageVO imageVO = new NodeImageVO();
//        imageVO.setNode(JsonUtil.parseObject(processInstanceRecord.getProcess(), Node.class));
        imageVO.setNode(node);

        //获取所有执行的节点
        List<ProcessInstanceNodeRecord> processNodeRecordList = processNodeRecordService.lambdaQuery()
                .eq(ProcessInstanceNodeRecord::getProcessInstanceId, procInsId)
                .eq(ProcessInstanceNodeRecord::getTenantId, TenantUtil.get())
                .in(ProcessInstanceNodeRecord::getStatus, CollUtil.newArrayList(ProcessInstanceNodeRecordStatusEnum.JXZ.getCode(),
                        ProcessInstanceNodeRecordStatusEnum.YJS.getCode(),
                        ProcessInstanceNodeRecordStatusEnum.YCX.getCode()
                ))
                .list();

        Map<String, Integer> nodeStatuMap = new HashMap<>();
        for (ProcessInstanceNodeRecord processInstanceNodeRecord : processNodeRecordList) {
            String nodeId = processInstanceNodeRecord.getNodeId();
            Integer status = processInstanceNodeRecord.getStatus();
            Integer s = nodeStatuMap.get(nodeId);
            if (s == null) {
                nodeStatuMap.put(nodeId, status);
            } else {
                if (status.intValue() == ProcessInstanceNodeRecordStatusEnum.JXZ.getCode()) {
                    nodeStatuMap.put(nodeId, status);
                } else if (s.intValue() != ProcessInstanceNodeRecordStatusEnum.JXZ.getCode()) {
                    nodeStatuMap.put(nodeId, status);
                }
            }

        }

        imageVO.setNodeStatuMap(nodeStatuMap);


        return com.cxygzl.common.dto.R.success(imageVO);
    }


    /**
     * 导出流程实例数据
     *
     * @param processInstanceId
     * @return
     */
    @Override
    public R export(String processInstanceId) {

        List records = exportData(processInstanceId).getRecords();

        String format = StrUtil.format("/tmp/{}.xls", IdUtil.fastSimpleUUID());
        ExcelWriter writer = new ExcelWriter(format, "sheet1");


        //定义宽度
        writer.setColumnWidth(1, 20);
        writer.setColumnWidth(2, 20);
        writer.setColumnWidth(3, 20);
        writer.setColumnWidth(4, 20);
        writer.setColumnWidth(5, 20);
        writer.setColumnWidth(6, 20);
        writer.setColumnWidth(7, 20);
        writer.setColumnWidth(8, 20);
        writer.setColumnWidth(9, 20);
        writer.setColumnWidth(10, 50);

        writer.write(records, true);
        //writer.autoSizeColumnAll();

        writer.close();

        //拼装url

        R<String> r = fileService.save(FileUtil.readBytes(format), StrUtil.format("{}.xls", IdUtil.fastSimpleUUID()));

        return r;
    }

    /**
     * 导出数据
     *
     * @param processInstanceId
     * @return
     */
    public ExportDataVo exportData(String processInstanceId) {
        //查询变量参数
        VariableQueryParamDto variableQueryParamDto = new VariableQueryParamDto();
        variableQueryParamDto.setExecutionId(processInstanceId);
        Map<String, Object> paramMap = CoreHttpUtil.queryVariables(variableQueryParamDto).getData();

        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.lambdaQuery()
                .eq(ProcessInstanceRecord::getProcessInstanceId, processInstanceId)
                .eq(ProcessInstanceRecord::getTenantId, TenantUtil.get())
                .one();


        //审批记录
        List<ProcessInstanceOperRecord> processInstanceOperRecordList = processInstanceOperRecordService.lambdaQuery()
                .eq(ProcessInstanceOperRecord::getProcessInstanceId, processInstanceId)
                .eq(ProcessInstanceOperRecord::getTenantId, TenantUtil.get())
                .list();

        String operDesc = processInstanceOperRecordList.stream().map(w -> w.getOperDesc()).collect(Collectors.joining("\r\n\r\n\r\n"));

        List records = new ArrayList();

        UserDto user = ApiStrategyFactory.getStrategy().getUser(processInstanceRecord.getUserId());
        DeptDto dept = ApiStrategyFactory.getStrategy().getDept(user.getDeptId());

        //计算需要几行
        Process process = processService.getByFlowId(processInstanceRecord.getFlowId());
        String formItems = process.getFormItems();
        List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItems, FormItemVO.class);

        //需要表格内部换行的
        Set<Integer> brColList = new LinkedHashSet<>();

        //找出明细
        List<FormItemVO> layoutFormList = formItemVOList.stream().filter(w -> StrUtil.equals(w.getType(), FormTypeEnum.LAYOUT.getType())).collect(Collectors.toList());
        if (layoutFormList.isEmpty()) {
            Dict set = createExcelCommonContent(processInstanceRecord, user, dept, operDesc);
            int colIndex = 0;
            for (FormItemVO formItemVO : formItemVOList) {
                Object o = paramMap.get(formItemVO.getId());
                set.set(formItemVO.getName(), o == null ? "" :
                        FormStrategyFactory.getStrategy(formItemVO.getType()).getProcessInstanceExcelShow(JsonUtil.toJSONString(o)));
                if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.UPLOAD_IMAGE.getType())) {
                    brColList.add(colIndex);
                }
                colIndex++;
            }
            records.add(set);
        } else {


            for (FormItemVO layoutFormItem : layoutFormList) {

                Object o = paramMap.get(layoutFormItem.getId());
                if (o == null) {
                    continue;
                }
                List<?> list = com.cxygzl.common.utils.JsonUtil.toList(o);
                if (list.isEmpty()) {
                    continue;
                }
                int index = 1;
                for (Object object : list) {
                    int colIndex = 0;
                    Dict set = createExcelCommonContent(processInstanceRecord, user, dept, operDesc);
                    for (FormItemVO formItemVO : formItemVOList) {

                        if (StrUtil.equals(formItemVO.getType(), FormTypeEnum.LAYOUT.getType())) {
                            if (formItemVO.getId().equals(layoutFormItem.getId())) {
                                set.put(formItemVO.getName(), StrUtil.format("{}{}", formItemVO.getName(), index));
                                colIndex++;
                                Map<String, Object> map = BeanUtil.beanToMap(object);
                                List<FormItemVO> subItemList = com.cxygzl.common.utils.JsonUtil.toList(FormItemVO.class,
                                        formItemVO.getProps().getOriForm());
                                for (FormItemVO itemVO : subItemList) {
                                    Object value = map.get(itemVO.getId());
                                    String v = value == null ? "" :
                                            FormStrategyFactory.getStrategy(itemVO.getType()).getProcessInstanceExcelShow(JsonUtil.toJSONString(value));
                                    String name = StrUtil.format("[{}]{}", formItemVO.getName(), itemVO.getName());
                                    set.put(name, v);


                                    if (StrUtil.equalsAny(itemVO.getType(), FormTypeEnum.UPLOAD_IMAGE.getType())) {

                                        if (StrUtil.isNotBlank(v)) {
                                            set.put(name, new XSSFRichTextString(v));

                                        }

                                        brColList.add(colIndex);
                                    }
                                    colIndex++;
                                }

                            } else {
                                set.put(formItemVO.getName(), "");
                                colIndex++;
                                List<FormItemVO> subItemList = com.cxygzl.common.utils.JsonUtil.toList(FormItemVO.class,
                                        formItemVO.getProps().getOriForm());

                                for (FormItemVO itemVO : subItemList) {
                                    String name = StrUtil.format("[{}]{}", formItemVO.getName(), itemVO.getName());
                                    set.put(name, "");

                                    if (StrUtil.equalsAny(itemVO.getType(), FormTypeEnum.UPLOAD_IMAGE.getType())) {
                                        brColList.add(colIndex);
                                    }
                                    colIndex++;

                                }
                            }

                        } else {
                            Object value = paramMap.get(formItemVO.getId());
                            String v = value == null ? "" :
                                    FormStrategyFactory.getStrategy(formItemVO.getType()).getProcessInstanceExcelShow(JsonUtil.toJSONString(value));
                            set.put(formItemVO.getName(), v);

                            if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.UPLOAD_IMAGE.getType())) {
                                if (StrUtil.isNotBlank(v)) {
                                    set.put(formItemVO.getName(), new XSSFRichTextString(v));

                                }

                                brColList.add(colIndex);
                            }
                            colIndex++;
                        }
                    }
                    records.add(set);

                    index++;
                }
            }
        }

        return new ExportDataVo(records, processInstanceRecord.getFlowId(), null);
    }

    /**
     * 批量导出
     *
     * @param processInstanceParamDto
     * @return
     */
    @Override
    public R exportBatch(ProcessInstanceParamDto processInstanceParamDto) {
        List<ExportDataVo> records = new ArrayList();
        for (String processInstanceId : processInstanceParamDto.getProcessInstanceIdList()) {
            ExportDataVo exportDataVo = exportData(processInstanceId);
            String flowId = exportDataVo.getFlowId();
            Process process = processService.getByFlowId(flowId);
            String formItems = process.getFormItems();
            List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItems, FormItemVO.class);
            String flowUniqueFormId = FormUtil.getFlowUniqueFormId(formItemVOList);
            exportDataVo.setUniqueFormId(flowUniqueFormId);
            records.add(exportDataVo);
        }


        String format = StrUtil.format("/tmp/{}.xls", IdUtil.fastSimpleUUID());

        //根据flowid分组导出
        Set<String> uniqueFormIdSet = records.stream().map(w -> w.getUniqueFormId()).collect(Collectors.toSet());
        ExcelWriter writer = ExcelUtil.getWriter(format, DateUtil.format(new Date(), "yyyyMMddHHmmssSSS"));

        int index = 0;
        for (String fid : uniqueFormIdSet) {

            if (index > 0) {
                writer.setSheet(DateUtil.format(new Date(), "yyyyMMddHHmmssSSS"));
            }

            //过滤数据
            List<ExportDataVo> collect = records.stream().filter(w -> StrUtil.equals(w.getUniqueFormId(), fid)).collect(Collectors.toList());

            List list = new ArrayList();
            for (ExportDataVo exportDataVo : collect) {
                list.addAll(exportDataVo.getRecords());
            }


            //定义宽度
            writer.setColumnWidth(1, 20);
            writer.setColumnWidth(2, 20);
            writer.setColumnWidth(3, 20);
            writer.setColumnWidth(4, 20);
            writer.setColumnWidth(5, 20);
            writer.setColumnWidth(6, 20);
            writer.setColumnWidth(7, 20);
            writer.setColumnWidth(8, 20);
            writer.setColumnWidth(9, 20);
            writer.setColumnWidth(10, 50);

            writer.write(list, true);

            index++;
        }
        //writer.autoSizeColumnAll();

        writer.close();

        //拼装url

        R<String> r = fileService.save(FileUtil.readBytes(format), StrUtil.format("{}.xls", IdUtil.fastSimpleUUID()));

        return r;

    }

    private static Dict createExcelCommonContent(ProcessInstanceRecord processInstanceRecord, UserDto user,
                                                 DeptDto dept, String operDesc) {
        String processInstanceId = processInstanceRecord.getProcessInstanceId();
        Integer result = processInstanceRecord.getResult();
        Date endTime = processInstanceRecord.getEndTime();
        Integer duration = null;
        if (endTime != null) {
            int second1 = DateUtil.second(endTime);
            int second2 = DateUtil.second(processInstanceRecord.getCreateTime());

            duration = second1 - second2;
        }

        Dict set = Dict.create()
                .set("标题", processInstanceRecord.getName())
                .set("编号", processInstanceRecord.getProcessInstanceBizCode())
                .set("审批状态", ProcessInstanceRecordStatusEnum.get(processInstanceRecord.getStatus()).getName())
                .set("审批结果", result == null ? "" : (IBaseEnum.getLabelByValue(result, ApproveResultEnum.class)))
                .set("发起时间", processInstanceRecord.getCreateTime())
                .set("完成时间", endTime)
                .set("耗时", DataUtil.getDate(duration))
                .set("发起人UserID", user.getId())
                .set("发起人姓名", user.getName())
                .set("发起人部门", dept.getName())
                .set("审批记录(含处理人UserID)", operDesc);

        if (endTime == null) {
            List<TaskDto> taskDtoList = CoreHttpUtil.queryTaskAssignee(null, processInstanceId).getData();
            Set<String> userIdSet = taskDtoList.stream().map(w -> w.getAssign()).collect(Collectors.toSet());
            List<String> userNameList = new ArrayList<>();
            for (String s : userIdSet) {
                UserDto u = ApiStrategyFactory.getStrategy().getUser(s);
                userNameList.add(u.getName());
            }
            set.set("当前处理人姓名", CollUtil.join(userNameList, ","));
        }


        return set;
    }


    /**
     * 终止流程
     *
     * @param processInstanceId
     * @return
     */
    @Transactional
    @Override
    public R stopProcessInstance(String processInstanceId) {


        String userId = StpUtil.getLoginIdAsString();
        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(userId);


        ProcessInstanceParamDto processInstanceParamDto = new ProcessInstanceParamDto();

        {
            //查询流程信息
            ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.lambdaQuery()
                    .eq(ProcessInstanceRecord::getProcessInstanceId, processInstanceId)
                    .eq(ProcessInstanceRecord::getTenantId, TenantUtil.get())
                    .one();
            if (processInstanceRecord.getStatus() != ProcessInstanceRecordStatusEnum.JXZ.getCode()) {
                return R.fail("流程已结束，不允许撤销");
            }
            String flowId = processInstanceRecord.getFlowId();
            Process process = processService.getByFlowId(flowId);
            String settings = process.getSettings();
            FlowSettingDto flowSettingDto = JsonUtil.parseObject(settings, FlowSettingDto.class);
            FlowSettingDto.Cancel cancel = flowSettingDto.getCancel();
            if (cancel == null || !cancel.getEnable()) {
                return R.fail("流程不允许撤销");
            }
            Integer num = cancel.getNum();
            if (DateUtil.offsetDay(processInstanceRecord.getCreateTime(), num).before(new Date())) {
                return R.fail(StrUtil.format("不允许撤销超过{}天的流程", num));
            }
        }


        List<String> allStopProcessInstanceIdList = getAllStopProcessInstanceIdList(processInstanceId);
        CollUtil.reverse(allStopProcessInstanceIdList);
        allStopProcessInstanceIdList.add(processInstanceId);

        processInstanceParamDto.setProcessInstanceIdList(allStopProcessInstanceIdList);
        processInstanceParamDto.setReason(StrUtil.format("发起人[{}]撤销流程", userDto.getName()));

        com.cxygzl.common.dto.R r = CoreHttpUtil.stopProcessInstance(processInstanceParamDto);

        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }
        processInstanceOperRecordService.saveCancelProcessRecord(userId, processInstanceId);

        return R.success();
    }

    private List<String> getAllStopProcessInstanceIdList(String processInstanceId) {
        List<ProcessInstanceRecord> list = processInstanceRecordService.lambdaQuery()
                .eq(ProcessInstanceRecord::getParentProcessInstanceId, processInstanceId)
                .list();

        List<String> collect = list.stream().map(w -> w.getProcessInstanceId()).collect(Collectors.toList());

        for (ProcessInstanceRecord processInstanceRecord : list) {
            List<String> allStopProcessInstanceIdList = getAllStopProcessInstanceIdList(processInstanceRecord.getProcessInstanceId());

            collect.addAll(allStopProcessInstanceIdList);

        }
        return collect;
    }

    /**
     * 催办
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R urgeProcessInstance(TaskParamDto taskParamDto) {
        List<TaskDto> taskDtoList = CoreHttpUtil.queryTaskAssignee(null, taskParamDto.getProcessInstanceId()).getData();
        if (taskDtoList.isEmpty()) {
            return R.fail("暂无待审批任务需要催办");
        }

        String loginIdAsString = StpUtil.getLoginIdAsString();
        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(loginIdAsString);

        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.lambdaQuery()
                .eq(ProcessInstanceRecord::getProcessInstanceId, taskParamDto.getProcessInstanceId())
                .eq(ProcessInstanceRecord::getTenantId, TenantUtil.get())
                .one();


        for (TaskDto taskDto : taskDtoList) {
            if (StrUtil.equals(taskDto.getAssign(), loginIdAsString)) {
                continue;
            }
            com.cxygzl.common.dto.third.MessageDto messageDto = new com.cxygzl.common.dto.third.MessageDto();
            messageDto.setType(MessageTypeEnum.URGE_TASK.getType());
            messageDto.setReaded(false);
            messageDto.setUserId(taskDto.getAssign());
            messageDto.setBizUniqueId(taskDto.getTaskId());
            messageDto.setContent(StrUtil.format("[{}]提醒您审批他的[{}]:{}", userDto.getName(), processInstanceRecord.getName(),
                    taskParamDto.getApproveDesc()));
            messageDto.setTitle("催办任务");
            messageDto.setFlowId(taskDto.getFlowId());
            messageDto.setTenantId(processInstanceRecord.getTenantId());

            messageDto.setStartUserId(processInstanceRecord.getUserId());
            messageDto.setStartUserName(userDto.getName());
            messageDto.setFlowName(processInstanceRecord.getName());
            messageDto.setGroupName(processInstanceRecord.getGroupName());


            messageDto.setProcessInstanceId(taskParamDto.getProcessInstanceId());

            remoteService.saveMessage(messageDto);
        }

        return R.success();
    }

    /**
     * 查询处理中的任务
     *
     * @param processInstanceId
     * @return
     */
    @Override
    public R queryTaskListInProgress(String processInstanceId) {

        R<List<TaskDto>> listR = CoreHttpUtil.queryTaskAssignee(null, processInstanceId);
        if (!listR.isOk()) {
            return listR;
        }
        List<TaskDto> taskDtoList = listR.getData();
        for (TaskDto taskDto : taskDtoList) {
            UserDto userDto = ApiStrategyFactory.getStrategy().getUser(taskDto.getAssign());
            taskDto.setUserName(userDto.getName());
        }

        return listR;
    }


}
