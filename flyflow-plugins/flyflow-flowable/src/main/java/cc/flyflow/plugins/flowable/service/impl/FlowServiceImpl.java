package cc.flyflow.plugins.flowable.service.impl;

import cc.flyflow.plugins.flowable.utils.BizHttpUtil;
import cc.flyflow.plugins.flowable.utils.FlowableUtils;
import cc.flyflow.plugins.flowable.utils.ModelUtil;
import cc.flyflow.inner.api.api.core.FlowApi;
import cc.flyflow.inner.api.dto.process_instance.StartProcessInstanceParamOfInner;
import cc.flyflow.inner.api.dto.request.process.CreateFlowDto;
import cc.flyflow.inner.api.utils.FlowUtil;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.*;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.task.QueryFinishedTaskParamDto;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.converter.BpmnXMLConverter;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.common.engine.impl.identity.Authentication;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.history.HistoricProcessInstanceQuery;
import org.flowable.engine.runtime.Execution;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.engine.runtime.ProcessInstanceQuery;
import org.flowable.task.api.Task;
import org.flowable.task.api.TaskQuery;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.flowable.task.api.history.HistoricTaskInstanceQuery;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.*;

/**
 * @author: xiaoge
 * @description
 * @date 2023-08-04 16:40
 */
@Component
@Slf4j
public class FlowServiceImpl implements FlowApi {
    @Resource
    private TaskService taskService;
    @Resource
    private HistoryService historyService;
    @Resource
    private RepositoryService repositoryService;


    @Resource
    private RuntimeService runtimeService;


    /**
     * 创建流程模型
     *
     * @param createFlowDto
     * @return
     */
    @Transactional
    @Override
    public R<String> create(CreateFlowDto createFlowDto) {
        String flowId = "p" + RandomUtil.randomString(6) + System.currentTimeMillis();


        log.info("flowId={}", flowId);
        BpmnModel bpmnModel = ModelUtil.buildBpmnModel(createFlowDto.getNode(), createFlowDto.getProcessName(),
                flowId, TenantUtil.get());


        repositoryService.createDeployment()
                .tenantId(TenantUtil.get())
                .addBpmnModel(CharSequenceUtil.format("{}.bpmn20.xml", flowId), bpmnModel).deploy();


        return R.success(flowId);
    }

    private static void writeBpmnXmlToLocalFile(BpmnModel bpmnModel, String flowId) {
        byte[] bpmnBytess = new BpmnXMLConverter().convertToXML(bpmnModel);
        String filename = "/tmp/flowable-deployment/" + flowId + ".bpmn20.xml";
        log.debug("部署时的模型文件：{}", filename);
        FileUtil.writeBytes(bpmnBytess, filename);
    }

    /**
     * 发起流程
     * 若是mysql数据库，隔离级别是RR+，则需要加锁，防止并发问题，把下方lock4j的注释打开即可
     * 若是RC模式不用
     *
     * @param processInstanceParamDto
     * @return
     */
    @Transactional
    @Override
    public R<String> start(StartProcessInstanceParamOfInner processInstanceParamDto) {
        String flowId = processInstanceParamDto.getFlowId();
        R<String> r = checkBizParamBeforeStartProcess(processInstanceParamDto, flowId);
        if (!r.isOk()) {
            return r;
        }
        ;
        Authentication.setAuthenticatedUserId(processInstanceParamDto.getStartUserId());
        Map<String, Object> paramMap = processInstanceParamDto.getParamMap();


        ProcessInstance processInstance = runtimeService.startProcessInstanceByKeyAndTenantId(flowId,
                processInstanceParamDto.getBizKey(),
                paramMap, TenantUtil.get());

        String processInstanceId = processInstance.getProcessInstanceId();
        return R.success(processInstanceId);
    }

    private static R<String> checkBizParamBeforeStartProcess(StartProcessInstanceParamOfInner processInstanceParamDto, String flowId) {
        //前置检查

        FlowSettingDto flowSettingDto = BizHttpUtil.queryProcessSetting(flowId, StrUtil.blankToDefault(processInstanceParamDto.getTenantId(),TenantUtil.get())).getData();

        R<Object> r = FlowUtil.frontCheck(processInstanceParamDto.getFlowId(), processInstanceParamDto.getParamMap(),
                flowSettingDto, null, null);
        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }
        return R.success();
    }


    /**
     * 唤醒接收任务
     *
     * @param processNotifyReceiveTaskDto
     * @return
     */
    @Transactional
    @Override
    public R<Object> notifyReceiveTask(ProcessNotifyReceiveTaskDto processNotifyReceiveTaskDto) {

        String nodeId = processNotifyReceiveTaskDto.getTriggerNodeId();


        Execution execution = runtimeService.createExecutionQuery()
                .activityId(nodeId)
                .processInstanceId(processNotifyReceiveTaskDto.getProcessInstanceId())
                .singleResult();


        if (execution == null) {
            return R.fail("没有找到要激活的流程实例");
        }


        runtimeService.trigger(execution.getId());
        return R.success();
    }

    /**
     * 清理所有的流程
     *
     * @param clearProcessParamDto 清理数据对象
     * @return 成功失败
     */
    @Transactional
    @Override
    public R<Object> clearProcess(ClearProcessParamDto clearProcessParamDto) {

        log.info("清理流程数据参数:{}", JsonUtil.toJSONString(clearProcessParamDto));

        String tenantId = TenantUtil.get();
        List<String> flowIdList = clearProcessParamDto.getFlowIdList();


        String userName = clearProcessParamDto.getUserName();
        String userId = clearProcessParamDto.getUserId();

        Set<String> processInstanceIdSet = new HashSet<>();
        Set<String> hisProcessInstanceIdSet = new HashSet<>();


        if (CollUtil.isNotEmpty(flowIdList)) {
            //查询所有的相关流程实例id

            ProcessInstanceQuery processInstanceQuery = runtimeService.createProcessInstanceQuery();
            List<ProcessInstance> processInstanceList = processInstanceQuery
                    .processDefinitionKeys(CollUtil.newHashSet(flowIdList))
                    .processInstanceTenantId(tenantId)
                    .list();

            Set<String> set1 =
                    processInstanceList.stream().map(Execution::getProcessInstanceId).collect(Collectors.toSet());
            processInstanceIdSet.addAll(set1);

            //已结束的流程
            List<HistoricProcessInstance> historicProcessInstanceList = historyService.createHistoricProcessInstanceQuery()
                    .processInstanceTenantId(tenantId)
                    .processDefinitionKeyIn(flowIdList)
                    .list();
            Set<String> set2 =
                    historicProcessInstanceList.stream().map(HistoricProcessInstance::getId).collect(Collectors.toSet());
            hisProcessInstanceIdSet.addAll(set2);

        }

        log.info("要删除的流程实例id集合：{}  {}", JsonUtil.toJSONString(processInstanceIdSet), JsonUtil.toJSONString(hisProcessInstanceIdSet));
        //清理流程

        if (CollUtil.isNotEmpty(processInstanceIdSet)) {

            //清理已存在流程
            runtimeService.bulkDeleteProcessInstances(processInstanceIdSet, CharSequenceUtil.format("[{}]({})清理流程", userName,
                    userId));
        }
        hisProcessInstanceIdSet.addAll(processInstanceIdSet);
        if (CollUtil.isNotEmpty(hisProcessInstanceIdSet)) {

            //清理历史流程
            historyService.bulkDeleteHistoricProcessInstances(hisProcessInstanceIdSet);
            //清理任务节点等
            historyService.deleteTaskAndActivityDataOfRemovedHistoricProcessInstances();

            historyService.deleteRelatedDataOfRemovedHistoricProcessInstances();

        }

        return R.success();
    }

    /**
     * 查询用户待办任务
     *
     * @param taskQueryParamDto
     * @return
     */
    @Override
    public R<PageResultDto<TaskDto>> queryTodoTask(TodoTaskQueryParamDto taskQueryParamDto) {
        String assign = taskQueryParamDto.getAssign();

        TaskQuery taskQuery = taskService.createTaskQuery().taskTenantId(TenantUtil.get());


        taskQuery = taskQuery.taskCandidateOrAssigned(assign).active();
        if (CharSequenceUtil.isNotBlank(taskQueryParamDto.getFlowName())) {
            taskQuery = taskQuery.processDefinitionNameLike(CharSequenceUtil.format("%{}%", taskQueryParamDto.getFlowName()));
        }
        if (CharSequenceUtil.isNotBlank(taskQueryParamDto.getNodeId())) {
            taskQuery = taskQuery.taskDefinitionKey(taskQueryParamDto.getNodeId());
        }
        if (CharSequenceUtil.isNotBlank(taskQueryParamDto.getProcessBizCode())) {
            taskQuery = taskQuery.processVariableValueEquals(PROCESS_INSTANCE_CODE,taskQueryParamDto.getProcessBizCode());
        }
        if (CollUtil.isNotEmpty(taskQueryParamDto.getTaskStartTime())) {
            taskQuery = taskQuery
                    .taskCreatedAfter(DateUtil.parseDateTime(taskQueryParamDto.getTaskStartTime().get(0)))
                    .taskCreatedBefore(DateUtil.parseDateTime(taskQueryParamDto.getTaskStartTime().get(1)));

        }
        //流程发起时间
        if (CollUtil.isNotEmpty(taskQueryParamDto.getProcessStartTime())) {
            taskQuery = taskQuery
                    .processVariableValueGreaterThanOrEqual(START_PROCESS_TIME, DateUtil.parseDateTime(taskQueryParamDto.getProcessStartTime().get(0)))
                    .processVariableValueLessThanOrEqual(START_PROCESS_TIME, DateUtil.parseDateTime(taskQueryParamDto.getProcessStartTime().get(1)));

        }
        if (CollUtil.isNotEmpty(taskQueryParamDto.getStartUser())) {
            List<NodeUser> startUser = taskQueryParamDto.getStartUser();
            List<String> userIdList = startUser.stream().map(NodeUser::getId).toList();
            taskQuery = taskQuery.processVariableValueEquals(STARTER_USER_ID, userIdList.get(0));
        }

        List<Task> tasks =
                taskQuery
                        .orderByTaskCreateTime()
                        .desc()
                        .listPage((taskQueryParamDto.getPageNum() - 1) * taskQueryParamDto.getPageSize(),
                                taskQueryParamDto.getPageSize());
        long count = taskQuery.count();


        List<TaskDto> taskDtoList = new ArrayList<>();

        for (int i = 0; i < tasks.size(); i++) {
            Task task = tasks.get(i);
            String taskId = task.getId();
            String processInstanceId = task.getProcessInstanceId();

            long l1 = System.currentTimeMillis();
            Map<String, Object> taskServiceVariables = taskService.getVariablesLocal(taskId);
            long l2 = System.currentTimeMillis();
            log.info("获取任务变量耗时：{}", l2 - l1);


            String processTenantId = MapUtil.getStr(taskServiceVariables, FlyFlowConstant.VariableKey.PROCESS_TENANT_ID);

            //nodeid
            String taskDefinitionKey = task.getTaskDefinitionKey();

            String processDefinitionId = task.getProcessDefinitionId();
            //流程id
            String flowId = FlowableUtils.getFlowId(processDefinitionId, CharSequenceUtil.blankToDefault(processTenantId, TenantUtil.get()));

            //业务节点id
            String mainNodeId = FlowableUtils.getNodeIdFromExtension(task.getProcessInstanceId(), task.getTaskDefinitionKey());
            //节点类型
            Integer nodeType = MapUtil.getInt(taskServiceVariables, NODE_TYPE);

            Assert.notNull(nodeType,"节点类型不能为空");
            Assert.notNull(processTenantId,"流程租户id不能为空");


            TaskDto taskDto = new TaskDto();
            taskDto.setFlowId(flowId);
            taskDto.setTaskCreateTime(task.getCreateTime());
            taskDto.setNodeId(taskDefinitionKey);
            taskDto.setProcessInstanceId(processInstanceId);
            taskDto.setTaskId(taskId);
            taskDto.setAssign(task.getAssignee());
            taskDto.setTaskName(task.getName());
            taskDto.setTaskTenantId(task.getTenantId());
            taskDto.setProcessTenantId(CharSequenceUtil.blankToDefault(processTenantId, task.getTenantId()));
            taskDto.setNodeType(nodeType);
            taskDto.setMainNodeId(mainNodeId);
            taskDtoList.add(taskDto);

        }

        PageResultDto<TaskDto> pageResultDto = new PageResultDto<>();
        pageResultDto.setTotal(count);
        pageResultDto.setRecords(taskDtoList);


        return R.success(pageResultDto);
    }

    /**
     * 查询用户已办任务
     *
     * @param taskQueryParamDto
     * @return
     */
    @Override
    public R<PageResultDto<TaskDto>> queryCompletedTask(QueryFinishedTaskParamDto taskQueryParamDto) {
        HistoricTaskInstanceQuery historicTaskInstanceQuery = historyService.createHistoricTaskInstanceQuery()
                .taskVariableValueEquals(TASK_TENANT_ID, TenantUtil.get())

                .customFlyFlowWhereSql(
                     StrUtil.format(   "(" +
                             "( RES.ASSIGNEE_ = '{}' AND RES.END_TIME_ IS NOT NULL )  " +
                             "OR ( " +
                             "( " +
                             "EXISTS ( SELECT LINK.ID_ FROM ACT_HI_IDENTITYLINK LINK WHERE LINK.USER_ID_ = '{}' AND  LINK.TYPE_ !='assignee' AND  LINK.TYPE_ !='candidate' AND LINK.TASK_ID_ = RES.ID_ )  " +

                             ")  " +
                             "))",taskQueryParamDto.getCurrentUserId(),taskQueryParamDto.getCurrentUserId(),taskQueryParamDto.getCurrentUserId(),taskQueryParamDto.getCurrentUserId())

                )
                ;

        if (CharSequenceUtil.isNotBlank(taskQueryParamDto.getFlowName())) {
            historicTaskInstanceQuery = historicTaskInstanceQuery.processDefinitionNameLike(CharSequenceUtil.format("%{}%", taskQueryParamDto.getFlowName()));
        }
        if (CharSequenceUtil.isNotBlank(taskQueryParamDto.getNodeId())) {
            historicTaskInstanceQuery = historicTaskInstanceQuery.taskDefinitionKey(taskQueryParamDto.getNodeId());
        }
        if (CharSequenceUtil.isNotBlank(taskQueryParamDto.getProcessBizCode())) {
            historicTaskInstanceQuery = historicTaskInstanceQuery.processVariableValueEquals(PROCESS_INSTANCE_CODE,taskQueryParamDto.getProcessBizCode());
        }
        //流程发起时间
        if (CollUtil.isNotEmpty(taskQueryParamDto.getProcessStartTime())) {
            historicTaskInstanceQuery = historicTaskInstanceQuery
                    .processVariableValueGreaterThanOrEqual(START_PROCESS_TIME, DateUtil.parseDateTime(taskQueryParamDto.getProcessStartTime().get(0)))
                    .processVariableValueLessThanOrEqual(START_PROCESS_TIME, DateUtil.parseDateTime(taskQueryParamDto.getProcessStartTime().get(1)));

        }
        if (CollUtil.isNotEmpty(taskQueryParamDto.getTaskStartTime())) {
            historicTaskInstanceQuery = historicTaskInstanceQuery
                    .taskCreatedAfter(DateUtil.parseDateTime(taskQueryParamDto.getTaskStartTime().get(0)))
                    .taskCreatedBefore(DateUtil.parseDateTime(taskQueryParamDto.getTaskStartTime().get(1)));

        }
        if (CollUtil.isNotEmpty(taskQueryParamDto.getTaskEndTime())) {
            historicTaskInstanceQuery = historicTaskInstanceQuery
                    .taskCompletedAfter(DateUtil.parseDateTime(taskQueryParamDto.getTaskEndTime().get(0)))
                    .taskCompletedBefore(DateUtil.parseDateTime(taskQueryParamDto.getTaskEndTime().get(1)));

        }
        if (CollUtil.isNotEmpty(taskQueryParamDto.getStartUser())) {
            List<NodeUser> startUser = taskQueryParamDto.getStartUser();
            List<String> userIdList = startUser.stream().map(NodeUser::getId).toList();
            historicTaskInstanceQuery = historicTaskInstanceQuery.processVariableValueEquals(STARTER_USER_ID, userIdList.get(0));
        }


        List<HistoricTaskInstance> list = historicTaskInstanceQuery

                .orderByHistoricTaskInstanceStartTime().desc()
                .listPage((taskQueryParamDto.getPageNum() - 1) * taskQueryParamDto.getPageSize(),
                        taskQueryParamDto.getPageSize());

        long count = historicTaskInstanceQuery.count();
        List<TaskDto> taskDtoList = new ArrayList<>();

        for (HistoricTaskInstance instance : list) {
            String activityId = instance.getTaskDefinitionKey();
            String activityName = instance.getName();
            String taskId = instance.getId();
            Date startTime = instance.getCreateTime();
            Date endTime = instance.getEndTime();
            Long durationInMillis = instance.getDurationInMillis();
            String processInstanceId = instance.getProcessInstanceId();

            String processDefinitionId = instance.getProcessDefinitionId();
            //流程id
            String flowId = FlowableUtils.getFlowId(processDefinitionId, instance.getTenantId());


            TaskDto taskDto = new TaskDto();
            taskDto.setFlowId(flowId);
            taskDto.setTaskCreateTime(startTime);
            taskDto.setTaskEndTime(endTime);
            taskDto.setNodeId(activityId);
            taskDto.setProcessInstanceId(processInstanceId);
            taskDto.setDurationInMillis(durationInMillis);
            taskDto.setTaskId(taskId);
            taskDto.setAssign(instance.getAssignee());
            taskDto.setTaskName(activityName);


            taskDtoList.add(taskDto);
        }
        PageResultDto<TaskDto> pageResultDto = new PageResultDto<>();
        pageResultDto.setTotal(count);
        pageResultDto.setRecords(taskDtoList);


        return R.success(pageResultDto);
    }

    /**
     * 获取我已办的流程实例
     *
     * @param processQueryParamDto
     * @return
     */
    @Override
    public R<PageResultDto<String>> queryCompletedProcessInstance(ProcessQueryParamDto processQueryParamDto) {
        String assign = processQueryParamDto.getAssign();


        Integer pageNum = processQueryParamDto.getPageNum();
        Integer pageSize = processQueryParamDto.getPageSize();
        String tenantId = TenantUtil.get();
        List<String> flowIdList = processQueryParamDto.getFlowIdList();

        HistoricProcessInstanceQuery historicProcessInstanceQuery = historyService.createHistoricProcessInstanceQuery().involvedUser(assign)
                .processInstanceTenantId(tenantId)
                .variableValueNotEquals(STARTER_USER_ID, assign);
        if (CollUtil.isNotEmpty(flowIdList)) {
            historicProcessInstanceQuery = historicProcessInstanceQuery.processDefinitionKeyIn(flowIdList);
        }
        List<HistoricProcessInstance> historicProcessInstanceList = historicProcessInstanceQuery

                .orderByProcessInstanceEndTime().desc()
                .listPage(pageNum - 1, pageSize);

        long count = historicProcessInstanceQuery
                .count();

        List<String> processInstanceIdList = historicProcessInstanceList.stream().map(HistoricProcessInstance::getId).toList();
        PageResultDto<String> pageResultDto = new PageResultDto<>();
        pageResultDto.setTotal(count);
        pageResultDto.setRecords(CollUtil.newArrayList(processInstanceIdList));


        return R.success(pageResultDto);
    }
}
