package cc.flyflow.biz.utils;

import cc.flyflow.common.dto.*;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.node.ProcessInstanceActivityQueryResultDto;
import cc.flyflow.common.dto.task.QueryFinishedTaskParamDto;
import cc.flyflow.common.dto.task.QueryTaskAssigneeDto;
import cc.flyflow.common.service.core.*;
import cc.flyflow.inner.api.utils.HttpUtil;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.extra.spring.SpringUtil;
import org.springframework.core.env.Environment;

import java.util.List;
import java.util.Map;

public class CoreHttpUtil {

    public static String getBaseUrl() {
        Environment environment = SpringUtil.getBean(Environment.class);
        String bizUrl = environment.getProperty("core.url");
        return bizUrl;
    }


    public static String post(Object object, String url, String tenantId) {

        String baseUrl = getBaseUrl();

        return HttpUtil.post(object, url, baseUrl, tenantId);


    }

    public static String get(String url) {
        return get(url, TenantUtil.get());


    }

    public static String get(String url, String tenantId) {

        String baseUrl = getBaseUrl();

        return HttpUtil.get(url, baseUrl, tenantId);


    }

    /**
     * 查询当前存在的任务变量
     * 全部都是
     * <p>
     * 如果任务完成了 返回错误码
     *
     * @param taskId
     * @param keyList
     * @return
     */
    public static R<Map<String, Object>> queryCurrentTaskVariables(String taskId, List<String> keyList) {
        VariableQueryParamDto variableQueryParamDto = new VariableQueryParamDto();
        variableQueryParamDto.setKeyList(keyList);
        variableQueryParamDto.setTaskId(taskId);

        ITaskService taskService = SpringUtil.getBean(ITaskService.class);
        return taskService.queryTaskVariables(variableQueryParamDto);


    }

    /**
     * 查询任务评论
     * 全部都是
     *
     * @param taskId
     * @return
     */
    public static R<List<SimpleApproveDescDto>> queryTaskComments(String taskId) {
        VariableQueryParamDto variableQueryParamDto = new VariableQueryParamDto();
        variableQueryParamDto.setTaskId(taskId);

        ITaskService taskService = SpringUtil.getBean(ITaskService.class);
        return taskService.queryTaskComments(variableQueryParamDto);


    }

    /**
     * 根据流程实例id 获取评论列表
     *
     * @param processInstanceId
     * @param processTenantId 流程租户id
     * @return
     */
    public static R<Map<String, List<SimpleApproveDescDto>>> queryProcessInstanceTaskComments(String processInstanceId, String processTenantId) {
        ITaskService taskService = SpringUtil.getBean(ITaskService.class);
        return taskService.queryProcessInstanceTaskComments(processInstanceId, processTenantId);
    }


    /**
     * queryTaskAssignee
     *
     * @param nodeId
     * @param processInstanceId
     * @param executionId
     * @param parentExecutionId
     * @param containEmptyAssignee
     * @return 这里要注意  如果是抢单 则可能有任务没有执行人的情况
     */
    public static R<List<TaskDto>> queryTaskAssignee(String nodeId, String processInstanceId, String executionId,
                                                     String parentExecutionId, boolean containEmptyAssignee) {
        QueryTaskAssigneeDto variableQueryParamDto = new QueryTaskAssigneeDto();
        variableQueryParamDto.setNodeId(nodeId);
        variableQueryParamDto.setProcessInstanceId(processInstanceId);
        variableQueryParamDto.setExecutionId(executionId);
        variableQueryParamDto.setParentExecutionId(parentExecutionId);
        variableQueryParamDto.setContainEmptyAssignee(containEmptyAssignee);
        ITaskService service = SpringUtil.getBean(ITaskService.class);
        return service.queryTaskAssignee(variableQueryParamDto);


    }

    /**
     * 查询流程变量
     * 全部都是
     *
     * @return
     */
    public static R<IndexPageStatistics> querySimpleData(String userId, String tenantId) {
        IProcessInstanceService service = SpringUtil.getBean(IProcessInstanceService.class);

        return service.querySimpleData(userId);


    }

    /**
     * 查询流程表单数据
     *
     * @return
     */
    public static R<Map<String, Object>> queryProcessInstanceVariables(String processInstanceId) {
        VariableQueryParamDto v = new VariableQueryParamDto();
        v.setProcessInstanceId(processInstanceId);

        IProcessInstanceService service = SpringUtil.getBean(IProcessInstanceService.class);

        return service.queryVariables(v);


    }

    /**
     * 查询进行中的执行变量
     *
     * @param executionId
     * @return
     */
    public static R<Map<String, Object>> queryExecutionVariablesOfProcessing(String executionId) {
        VariableQueryParamDto v = new VariableQueryParamDto();
        v.setExecutionId(executionId);

        IProcessInstanceService service = SpringUtil.getBean(IProcessInstanceService.class);

        return service.queryExecutionVariablesOfProcessing(v);


    }

    /**
     * 修改流程变量
     *
     * @param taskParamDto
     * @return
     */
    public static R editFormValue(TaskParamDto taskParamDto) {


        IProcessInstanceService service = SpringUtil.getBean(IProcessInstanceService.class);

        return service.editFormValue(taskParamDto);


    }

    /**
     * 挂起流程实例
     *
     * @param processInstanceId
     * @return
     */
    public static R suspendProcessInstance(String processInstanceId) {
        IProcessInstanceService service = SpringUtil.getBean(IProcessInstanceService.class);
        return service.suspend(processInstanceId);
    }

    /**
     * 激活挂起的流程实例
     *
     * @param processInstanceId
     * @return
     */
    public static R activeProcessInstance(String processInstanceId) {
        IProcessInstanceService service = SpringUtil.getBean(IProcessInstanceService.class);
        return service.active(processInstanceId);
    }

    /**
     * 查询流程实例对象
     *
     * @param processInstanceId
     * @return
     */
    public static R<ProcessInstanceRecordParamDto> queryProcessInstanceRecord(String processInstanceId,
                                                                              String tenantId) {
        IProcessInstanceService service = SpringUtil.getBean(IProcessInstanceService.class);
        return service.queryProcessInstanceRecord(processInstanceId, tenantId);
    }

    /**
     * 创建流程
     *
     * @param node
     * @param processName
     * @param tenantId
     * @return
     */
    public static R<String> createFlow(Node node, String userId, String processName, String tenantId) {
        CreateFlowDto createFlowDto = new CreateFlowDto();
        createFlowDto.setUserId(userId);
        //这里要复制一个对象 是因为在core模块里会默认将node添加一个结束节点  这样会影响到保存的node对象 即流程process表里也会加上这个结束节点了
        createFlowDto.setNode(JsonUtil.parseObject(JsonUtil.toJSONString(node), Node.class));

        createFlowDto.setProcessName(processName);

        IFlowService service = SpringUtil.getBean(IFlowService.class);

        return service.create(createFlowDto);


    }

    /**
     * 启动流程
     *
     * @param jsonObject
     * @return
     */
    public static R<String> startProcess(ProcessInstanceParamDto jsonObject) {

        IFlowService service = SpringUtil.getBean(IFlowService.class);

        return service.start(jsonObject);


    }

    /**
     * 通知消息事件继续执行
     * 异步触发器中使用的
     *
     * @param jsonObject
     * @return
     */
    public static R notifyMsgEvent(ProcessNotifyMessageDto jsonObject) {


        IFlowService service = SpringUtil.getBean(IFlowService.class);

        return service.notifyMsg(jsonObject);


    }

    /**
     * 查询流程的节点数据
     *
     * @param processInstanceId
     * @return
     */
    public static List<ProcessInstanceActivityQueryResultDto> queryNodeListByProcessInstanceId(String processInstanceId) {
        IActivityService service = SpringUtil.getBean(IActivityService.class);
        return service.queryListByProcessInstanceId(processInstanceId).getData();
    }


    /**
     * 清理所有的流程
     *
     * @param jsonObject
     * @return
     */
    public static R clearProcess(ClearProcessParamDto jsonObject) {


        IFlowService service = SpringUtil.getBean(IFlowService.class);

        return service.clearProcess(jsonObject);

    }


    /**
     * 查询指派任务
     *
     * @param jsonObject
     * @return
     */
    public static R<cc.flyflow.common.dto.third.PageResultDto<TaskDto>> queryTodoTask(TodoTaskQueryParamDto jsonObject) {


        IFlowService service = SpringUtil.getBean(IFlowService.class);

        return service.queryTodoTask(jsonObject);


    }

    /**
     * 查询已办任务
     *
     * @param jsonObject
     * @return
     */
    public static R<cc.flyflow.common.dto.third.PageResultDto<TaskDto>> queryCompletedTask(QueryFinishedTaskParamDto jsonObject) {

        IFlowService service = SpringUtil.getBean(IFlowService.class);

        return service.queryCompletedTask(jsonObject);


    }

    /**
     * 查询已办任务的流程实例
     *
     * @param jsonObject
     * @return
     */
    public static R<cc.flyflow.common.dto.third.PageResultDto<String>> queryCompletedProcessInstance(ProcessQueryParamDto jsonObject) {

        IFlowService service = SpringUtil.getBean(IFlowService.class);

        return service.queryCompletedProcessInstance(jsonObject);


    }

    /**
     * 完成任务
     *
     * @param jsonObject
     * @return
     */
    public static R completeTask(TaskParamDto jsonObject) {

        ITaskService taskService = SpringUtil.getBean(ITaskService.class);
        return taskService.complete(jsonObject);


    }

    /**
     * 办理任务
     *
     * @param jsonObject
     * @return
     */
    public static R completeHandleTask(TaskParamDto jsonObject) {

        ITaskService taskService = SpringUtil.getBean(ITaskService.class);
        return taskService.completeHandleTask(jsonObject);


    }

    /**
     * 办理任务
     *
     * @param jsonObject
     * @return
     */
    public static R completeVoteTask(TaskParamDto jsonObject) {

        ITaskService taskService = SpringUtil.getBean(ITaskService.class);
        return taskService.completeVoteTask(jsonObject);


    }

    /**
     * 弃权投票
     *
     * @param jsonObject
     * @return
     */
    public static R abstainVoteTask(TaskParamDto jsonObject) {

        ITaskService taskService = SpringUtil.getBean(ITaskService.class);
        return taskService.abstainVoteTask(jsonObject);


    }

    /**
     * 完成抢单任务
     *
     * @param jsonObject
     * @return
     */
    public static R completeClaimTask(TaskParamDto jsonObject) {

        ITaskService taskService = SpringUtil.getBean(ITaskService.class);
        return taskService.completeClaimTask(jsonObject);


    }

    /**
     * 抢单任务
     *
     * @param jsonObject
     * @return
     */
    public static R claimTask(TaskParamDto jsonObject) {

        ITaskService taskService = SpringUtil.getBean(ITaskService.class);
        return taskService.claimTask(jsonObject);


    }

    /**
     * 退单任务
     *
     * @param jsonObject
     * @return
     */
    public static R unclaimTask(TaskParamDto jsonObject) {

        ITaskService taskService = SpringUtil.getBean(ITaskService.class);
        return taskService.unclaimTask(jsonObject);


    }

    /**
     * 完成合同签署任务
     *
     * @param jsonObject
     * @return
     */
    public static R completeSignContractTask(TaskParamDto jsonObject) {

        ITaskService taskService = SpringUtil.getBean(ITaskService.class);
        return taskService.completeSignContractTask(jsonObject);


    }

    /**
     * 查询签署的合同地址
     *
     * @param taskIdList
     * @return
     */
    public static R<Map<String, SignContractInfoDto>> queryTaskSignContractInfo(List<String> taskIdList) {


        ITaskService taskService = SpringUtil.getBean(ITaskService.class);
        return taskService.queryTaskSignContractInfo(taskIdList);


    }

    /**
     * 转交
     *
     * @param jsonObject
     * @return
     */
    public static R setAssignee(TaskParamDto jsonObject) {

        ITaskService taskService = SpringUtil.getBean(ITaskService.class);
        return taskService.setAssignee(jsonObject);


    }

    /**
     * 转交--管理员
     *
     * @param jsonObject
     * @return
     */
    public static R setAssigneeByAdmin(AdminHandOverDto jsonObject) {
        ITaskService taskService = SpringUtil.getBean(ITaskService.class);
        return taskService.setAssigneeByAdmin(jsonObject);


    }

    /**
     * 加签
     *
     * @param jsonObject
     * @return
     */
    public static R addAssignee(TaskParamDto jsonObject) {
        ITaskService taskService = SpringUtil.getBean(ITaskService.class);
        return taskService.addAssignee(jsonObject);


    }

    /**
     * 减签
     *
     * @param jsonObject
     * @return
     */
    public static R delAssignee(TaskParamDto jsonObject) {

        ITaskService taskService = SpringUtil.getBean(ITaskService.class);
        return taskService.delAssignee(jsonObject);


    }

    /**
     * 终止流程
     *
     * @param jsonObject
     * @return
     */
    public static R stopProcessInstance(ProcessInstanceParamDto jsonObject) {

        IProcessInstanceService service = SpringUtil.getBean(IProcessInstanceService.class);

        return service.delete(jsonObject);


    }

    /**
     * 解决委派任务
     *
     * @param jsonObject
     * @return
     */
    public static R resolveTask(TaskParamDto jsonObject) {
        ITaskService taskService = SpringUtil.getBean(ITaskService.class);
        return taskService.resolveTask(jsonObject);

    }

    /**
     * 退回
     *
     * @param jsonObject
     * @return
     */
    public static R reject(TaskParamDto jsonObject) {
        ITaskService taskService = SpringUtil.getBean(ITaskService.class);
        return taskService.reject(jsonObject);

    }


    /**
     * 撤回
     *
     * @param jsonObject
     * @return
     */
    public static R revoke(TaskParamDto jsonObject) {
        ITaskService taskService = SpringUtil.getBean(ITaskService.class);
        return taskService.revoke(jsonObject);


    }

    /**
     * 从当前节点撤回任务
     *
     * @param jsonObject
     * @return
     */
    public static R revokeAtCurrentNode(TaskParamDto jsonObject) {
        ITaskService taskService = SpringUtil.getBean(ITaskService.class);
        return taskService.revokeAtCurrentNode(jsonObject);


    }


    /**
     * 委派任务
     *
     * @param jsonObject
     * @return
     */
    public static R delegateTask(TaskParamDto jsonObject) {
        ITaskService taskService = SpringUtil.getBean(ITaskService.class);
        return taskService.delegateTask(jsonObject);


    }


    /**
     * 查询任务
     *
     * @param taskId
     * @param userId
     * @param processTenantId
     * @return
     */
    public static R<TaskResultDto> queryTask(String taskId, String userId, String processTenantId) {

        ITaskService taskService = SpringUtil.getBean(ITaskService.class);
        return taskService.queryTask(taskId, userId,processTenantId );


    }


    /**
     * 根据执行id获取任务id的集合
     *
     * @param executionId
     * @return
     */
    public static R<List<String>> queryTaskIdListByExecutionId(String executionId) {

        ITaskService taskService = SpringUtil.getBean(ITaskService.class);
        return taskService.queryTaskIdListByExecutionId(executionId);


    }
    /**
     * 查询下级执行id集合
     *
     * @param processInstanceId
     * @param executionId
     * @return
     */
    public static R<List<String>> queryChildrenExecutionIdList(String processInstanceId, String executionId) {
        IExecutionService bean = SpringUtil.getBean(IExecutionService.class);
        return bean.queryChildrenExecutionIdList(processInstanceId, executionId);
    }


    /**
     * 检查条件是否符合
     *
     * @param processInstanceParamDto
     * @return
     */
    public static R<Boolean> checkConditionMatch(CheckConditionMatchDto processInstanceParamDto) {

        IBaseService service = SpringUtil.getBean(IBaseService.class);

        return service.checkConditionMatch(processInstanceParamDto, TenantUtil.get());


    }


}
