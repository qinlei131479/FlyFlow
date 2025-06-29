package cc.flyflow.core.service.impl;

import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.*;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.task.QueryFinishedTaskParamDto;
import cc.flyflow.common.service.core.IFlowService;
import cc.flyflow.common.utils.FlowUtil;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.TenantUtil;
import cc.flyflow.core.param.ParamDataStoreFactory;
import cc.flyflow.core.utils.BizHttpUtil;
import cc.flyflow.core.utils.FlowableUtils;
import cc.flyflow.core.utils.ModelUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.converter.BpmnXMLConverter;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.common.engine.impl.identity.Authentication;
import org.flowable.engine.*;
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

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static cc.flyflow.common.constants.FlyFlowConstant.VariableKey.*;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-08-04 16:40
 */
@Component
@Slf4j
public class FlowServiceImpl implements IFlowService {
    @Resource
    private TaskService taskService;
    @Resource
    private HistoryService historyService;
    @Resource
    private RepositoryService repositoryService;


    @Resource
    private RuntimeService runtimeService;


    @Resource
    private ManagementService managementService;


    /**
     * 创建流程模型
     *
     * @param createFlowDto
     * @return
     */
    @Transactional
    @Override
    public R create(CreateFlowDto createFlowDto) {
        String flowId = "p" + RandomUtil.randomString(6) + System.currentTimeMillis();


        log.info("flowId={}", flowId);
        BpmnModel bpmnModel = ModelUtil.buildBpmnModel(createFlowDto.getNode(), createFlowDto.getProcessName(),
                flowId, TenantUtil.get());
        {
            byte[] bpmnBytess = new BpmnXMLConverter().convertToXML(bpmnModel);
            String filename = "/tmp/flowable-deployment/" + flowId + ".bpmn20.xml";
            log.debug("部署时的模型文件：{}", filename);
            FileUtil.writeBytes(bpmnBytess, filename);
        }
        repositoryService.createDeployment()
                .tenantId(TenantUtil.get())
                .addBpmnModel(StrUtil.format("{}.bpmn20.xml", flowId), bpmnModel).deploy();


        return R.success(flowId);
    }

    /**
     * 发起流程
     * 若是mysql数据库，隔离级别是RR+，则需要加锁，防止并发问题，把下方lock4j的注释打开即可
     * 若是RC模式不用
     *
     * @param processInstanceParamDto
     * @return
     */
//    @Lock4j(keys = {"#processInstanceParamDto.processInstanceId"}, expire = 60000, acquireTimeout = 60000,name =
//            "startProcess")
    @Transactional
    @Override
    public R start(ProcessInstanceParamDto processInstanceParamDto) {
        String flowId = processInstanceParamDto.getFlowId();
        {
            //前置检查

            FlowSettingDto flowSettingDto = BizHttpUtil.queryProcessSetting(flowId, TenantUtil.get()).getData();

            R r = FlowUtil.frontCheck(processInstanceParamDto.getFlowId(), processInstanceParamDto.getParamMap(),
                    flowSettingDto, null, null);
            if (!r.isOk()) {
                return r;
            }
        }
        Authentication.setAuthenticatedUserId(processInstanceParamDto.getStartUserId());
        Map<String, Object> paramMap = processInstanceParamDto.getParamMap();


        ProcessInstance processInstance = runtimeService.startProcessInstanceByKeyAndTenantId(flowId,
                processInstanceParamDto.getBizKey(),
                paramMap, TenantUtil.get());

        String processInstanceId = processInstance.getProcessInstanceId();
        return R.success(processInstanceId);
    }


    /**
     * 消息唤醒异步触发器
     *
     * @param messageDto
     * @return
     */
    @Transactional
    @Override
    public R notifyMsg(ProcessNotifyMessageDto messageDto) {
        String msgId = ParamDataStoreFactory.getInstance().get("msgId", messageDto.getMessageNotifyId(), TenantUtil.get());
        String nodeId = ParamDataStoreFactory.getInstance().get("nodeId", messageDto.getMessageNotifyId(),
                TenantUtil.get());


        Execution execution = runtimeService.createExecutionQuery()
                .activityId(nodeId)
                .executionTenantId(TenantUtil.get())
                .processInstanceId(messageDto.getProcessInstanceId())
                .singleResult();

        runtimeService.messageEventReceived(msgId, execution.getId());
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
    public R clearProcess(ClearProcessParamDto clearProcessParamDto) {

        log.info("清理流程数据参数:{}", JsonUtil.toJSONString(clearProcessParamDto));

        String tenantId = TenantUtil.get();
        List<String> flowIdList = clearProcessParamDto.getFlowIdList();


        String userName = clearProcessParamDto.getUserName();
        String userId = clearProcessParamDto.getUserId();

        Set<String> processInstanceIdSet = new HashSet<>();
        Set<String> hisProcessInstanceIdSet = new HashSet<>();


        if (CollUtil.isNotEmpty(flowIdList)) {
            //查询所有的相关流程实例id
            {
                ProcessInstanceQuery processInstanceQuery = runtimeService.createProcessInstanceQuery();
                List<ProcessInstance> processInstanceList = processInstanceQuery
                        .processDefinitionKeys(CollUtil.newHashSet(flowIdList))
                        .processInstanceTenantId(tenantId)
                        .list();

                Set<String> set =
                        processInstanceList.stream().map(Execution::getProcessInstanceId).collect(Collectors.toSet());
                processInstanceIdSet.addAll(set);
            }
            {
                //已结束的流程
                List<HistoricProcessInstance> historicProcessInstanceList = historyService.createHistoricProcessInstanceQuery()
                        .processInstanceTenantId(tenantId)
                        .processDefinitionKeyIn(flowIdList)
                        .list();
                Set<String> set =
                        historicProcessInstanceList.stream().map(HistoricProcessInstance::getId).collect(Collectors.toSet());
                hisProcessInstanceIdSet.addAll(set);
            }
        }

        log.info("要删除的流程实例id集合：{}  {}", JsonUtil.toJSONString(processInstanceIdSet), JsonUtil.toJSONString(hisProcessInstanceIdSet));
        //清理流程

        if (CollUtil.isNotEmpty(processInstanceIdSet)) {

            //清理已存在流程
            runtimeService.bulkDeleteProcessInstances(processInstanceIdSet, StrUtil.format("[{}]({})清理流程", userName,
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
    public R<cc.flyflow.common.dto.third.PageResultDto<TaskDto>> queryTodoTask(TodoTaskQueryParamDto taskQueryParamDto) {
        String assign = taskQueryParamDto.getAssign();

        TaskQuery taskQuery = taskService.createTaskQuery().taskTenantId(TenantUtil.get());


        taskQuery = taskQuery.taskCandidateOrAssigned(assign).active();
        if (StrUtil.isNotBlank(taskQueryParamDto.getFlowName())) {
            taskQuery = taskQuery.processDefinitionNameLike(StrUtil.format("%{}%", taskQueryParamDto.getFlowName()));
        }
        if (StrUtil.isNotBlank(taskQueryParamDto.getNodeId())) {
            taskQuery = taskQuery.taskDefinitionKey(taskQueryParamDto.getNodeId());
        }
        if (CollUtil.isNotEmpty(taskQueryParamDto.getTaskStartTime())) {
            taskQuery = taskQuery
                    .taskCreatedAfter(DateUtil.parseDateTime(taskQueryParamDto.getTaskStartTime().get(0)))
                    .taskCreatedBefore(DateUtil.parseDateTime(taskQueryParamDto.getTaskStartTime().get(1)));

        }
        //流程发起时间
        if (CollUtil.isNotEmpty(taskQueryParamDto.getProcessStartTime())) {
            taskQuery = taskQuery
                    .processVariableValueGreaterThanOrEqual(START_PROCESS_TIME,DateUtil.parseDateTime(taskQueryParamDto.getProcessStartTime().get(0)))
                    .processVariableValueLessThanOrEqual(START_PROCESS_TIME,DateUtil.parseDateTime(taskQueryParamDto.getProcessStartTime().get(1)));

        }
        if (CollUtil.isNotEmpty(taskQueryParamDto.getStartUser())) {
            List<NodeUser> startUser = taskQueryParamDto.getStartUser();
            List<String> userIdList = startUser.stream().map(NodeUser::getId).collect(Collectors.toList());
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
        log.debug("当前有" + count + " 个任务:");
        for (int i = 0; i < tasks.size(); i++) {
            Task task = tasks.get(i);
            String taskId = task.getId();
            String processInstanceId = task.getProcessInstanceId();
            log.debug((i + 1) + ") (" + taskId + ") " + task.getName() + " processInstanceId={} executrionId={}",
                    processInstanceId, task.getExecutionId());

            Map<String, Object> taskServiceVariables = taskService.getVariables(task.getId());
            log.debug("任务变量:{}", JsonUtil.toJSONString(taskServiceVariables));

            String processTenantId = MapUtil.getStr(taskServiceVariables, FlyFlowConstant.VariableKey.PROCESS_TENANT_ID);


            //nodeid
            String taskDefinitionKey = task.getTaskDefinitionKey();

            String processDefinitionId = task.getProcessDefinitionId();
            //流程id
            String flowId = FlowableUtils.getFlowId(processDefinitionId, StrUtil.blankToDefault(processTenantId, TenantUtil.get()));


            TaskDto taskDto = new TaskDto();
            taskDto.setFlowId(flowId);
            taskDto.setTaskCreateTime(task.getCreateTime());
            taskDto.setNodeId(taskDefinitionKey);
            taskDto.setParamMap(taskServiceVariables);
            taskDto.setProcessInstanceId(processInstanceId);
            taskDto.setTaskId(taskId);
            taskDto.setAssign(task.getAssignee());
            taskDto.setTaskName(task.getName());
            taskDto.setTaskTenantId(task.getTenantId());
            taskDto.setProcessTenantId(StrUtil.blankToDefault(processTenantId,task.getTenantId()));
            taskDto.setNodeType(MapUtil.getInt(taskServiceVariables, NODE_TYPE));
            taskDtoList.add(taskDto);

        }

        cc.flyflow.common.dto.third.PageResultDto<TaskDto> pageResultDto = new cc.flyflow.common.dto.third.PageResultDto<>();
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
    public R<cc.flyflow.common.dto.third.PageResultDto<TaskDto>> queryCompletedTask(QueryFinishedTaskParamDto taskQueryParamDto) {
        HistoricTaskInstanceQuery historicTaskInstanceQuery = historyService.createHistoricTaskInstanceQuery()
                .taskVariableValueEquals(TASK_TENANT_ID, TenantUtil.get())
                .taskAssignee(taskQueryParamDto.getCurrentUserId())
                .taskWithoutDeleteReason()
                .finished()
              ;

        if (StrUtil.isNotBlank(taskQueryParamDto.getFlowName())) {
            historicTaskInstanceQuery = historicTaskInstanceQuery.processDefinitionNameLike(StrUtil.format("%{}%", taskQueryParamDto.getFlowName()));
        }
        if (StrUtil.isNotBlank(taskQueryParamDto.getNodeId())) {
            historicTaskInstanceQuery = historicTaskInstanceQuery.taskDefinitionKey(taskQueryParamDto.getNodeId());
        }
        //流程发起时间
        if (CollUtil.isNotEmpty(taskQueryParamDto.getProcessStartTime())) {
            historicTaskInstanceQuery = historicTaskInstanceQuery
                    .processVariableValueGreaterThanOrEqual(START_PROCESS_TIME,DateUtil.parseDateTime(taskQueryParamDto.getProcessStartTime().get(0)))
                    .processVariableValueLessThanOrEqual(START_PROCESS_TIME,DateUtil.parseDateTime(taskQueryParamDto.getProcessStartTime().get(1)));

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
            List<String> userIdList = startUser.stream().map(NodeUser::getId).collect(Collectors.toList());
            historicTaskInstanceQuery = historicTaskInstanceQuery.processVariableValueEquals(STARTER_USER_ID, userIdList.get(0));
        }

        List<HistoricTaskInstance> list = historicTaskInstanceQuery

                .orderByHistoricTaskInstanceEndTime().desc()
                .listPage((taskQueryParamDto.getPageNum() - 1) * taskQueryParamDto.getPageSize(),
                        taskQueryParamDto.getPageSize());

        long count = historicTaskInstanceQuery.count();
        List<TaskDto> taskDtoList = new ArrayList<>();

        for (HistoricTaskInstance instance : list) {
            String activityId = instance.getTaskDefinitionKey();
            String activityName = instance.getName();
            String executionId = instance.getExecutionId();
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
            taskDto.setExecutionId(executionId);
            taskDto.setProcessInstanceId(processInstanceId);
            taskDto.setDurationInMillis(durationInMillis);
            taskDto.setTaskId(taskId);
            taskDto.setAssign(instance.getAssignee());
            taskDto.setTaskName(activityName);


            taskDtoList.add(taskDto);
        }
        cc.flyflow.common.dto.third.PageResultDto<TaskDto> pageResultDto = new cc.flyflow.common.dto.third.PageResultDto<>();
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
    public R<cc.flyflow.common.dto.third.PageResultDto<String>> queryCompletedProcessInstance(ProcessQueryParamDto processQueryParamDto) {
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
//
//        CustomSqlExecution<CustomMapper, List<String>> listExecution =
//                new AbstractCustomSqlExecution<CustomMapper, List<String>>(CustomMapper.class) {
//                    @Override
//                    public List<String> execute(CustomMapper customMapper) {
//
//                        return customMapper.queryCompletedProcessInstanceIdList((pageNum - 1) * pageSize, pageSize, assign,
//                                tenantId, flowIdList, processQueryParamDto.getStatusList());
//
//
//                    }
//                };
//
//        CustomSqlExecution<CustomMapper, Long> countExecution =
//                new AbstractCustomSqlExecution<CustomMapper, Long>(CustomMapper.class) {
//                    @Override
//                    public Long execute(CustomMapper customMapper) {
//
//                        return customMapper.queryCompletedProcessInstanceIdCount(assign,
//                                tenantId, flowIdList, processQueryParamDto.getStatusList());
//
//                    }
//                };

        //获取流程实例id集合
//        List<String> processInstanceIdList = managementService.executeCustomSql(listExecution);
//        Long count = managementService.executeCustomSql(countExecution);

        List<String> processInstanceIdList = historicProcessInstanceList.stream().map(HistoricProcessInstance::getId).collect(Collectors.toList());
        cc.flyflow.common.dto.third.PageResultDto<String> pageResultDto = new cc.flyflow.common.dto.third.PageResultDto<>();
        pageResultDto.setTotal(count);
        pageResultDto.setRecords(processInstanceIdList);


        return R.success(pageResultDto);
    }
}
