package cc.flyflow.biz.utils;

import cc.flyflow.inner.api.api.core.BaseApi;
import cc.flyflow.inner.api.api.core.FlowApi;
import cc.flyflow.inner.api.api.core.ProcessInstanceApi;
import cc.flyflow.inner.api.api.core.TaskApi;
import cc.flyflow.inner.api.dto.CheckConditionMatchDto;
import cc.flyflow.inner.api.utils.HttpUtil;
import cc.flyflow.outer.api.dto.*;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.outer.api.dto.task.QueryFinishedTaskParamDto;
import cc.flyflow.outer.api.dto.task.QueryTaskAssigneeDto;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.core.env.Environment;

import java.util.List;
import java.util.Map;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CoreHttpUtil {

    public static String getBaseUrl() {
        Environment environment = SpringUtil.getBean(Environment.class);
        return  environment.getProperty("core.url");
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

        TaskApi taskService = SpringUtil.getBean(TaskApi.class);
        return taskService.queryTaskVariables(variableQueryParamDto);


    }




    /**
     * queryTaskAssignee
     *
     * @param nodeId
     * @param processInstanceId
     * @param containEmptyAssignee
     * @param nodeUniqueId
     * @param processInstanceIdList
     * @return 这里要注意  如果是抢单 则可能有任务没有执行人的情况
     */
    public static R<List<TaskDto>> queryTaskAssignee(String nodeId, String processInstanceId,
                                                     boolean containEmptyAssignee, String nodeUniqueId, List<String> processInstanceIdList) {
        QueryTaskAssigneeDto variableQueryParamDto = new QueryTaskAssigneeDto();
        variableQueryParamDto.setNodeId(nodeId);
        variableQueryParamDto.setProcessInstanceId(processInstanceId);
        variableQueryParamDto.setContainEmptyAssignee(containEmptyAssignee);
        variableQueryParamDto.setNodeUniqueId(nodeUniqueId);
        variableQueryParamDto.setProcessInstanceIdList(processInstanceIdList);
        TaskApi service = SpringUtil.getBean(TaskApi.class);
        return service.queryTaskAssignee(variableQueryParamDto);


    }

    /**
     * 查询流程变量
     * 全部都是
     *
     * @return
     */
    public static R<IndexPageStatistics> querySimpleData(String userId) {
        ProcessInstanceApi service = SpringUtil.getBean(ProcessInstanceApi.class);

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

        cc.flyflow.inner.api.api.core.ProcessInstanceApi service = SpringUtil.getBean(ProcessInstanceApi.class);

        return service.queryVariables(v);


    }

    /**
     * 查询进行中的执行变量
     *
     * @return
     */
    public static R<Map<String, Object>> queryExecutionVariablesOfProcessing(String processInstanceId,String nodeUniqueId) {

        ProcessInstanceApi service = SpringUtil.getBean(ProcessInstanceApi.class);

        return service.queryExecutionVariablesOfProcessing(processInstanceId, nodeUniqueId);


    }

    /**
     * 修改流程变量
     *
     * @param taskParamDto
     * @return
     */
    public static R<Object> editFormValue(TaskParamDto taskParamDto) {


        ProcessInstanceApi service = SpringUtil.getBean(ProcessInstanceApi.class);

        return service.editFormValue(taskParamDto);


    }

    /**
     * 挂起流程实例
     *
     * @param processInstanceId
     * @return
     */
    public static R<Object> suspendProcessInstance(String processInstanceId) {
        ProcessInstanceApi service = SpringUtil.getBean(ProcessInstanceApi.class);
        return service.suspend(processInstanceId);
    }

    /**
     * 激活挂起的流程实例
     *
     * @param processInstanceId
     * @return
     */
    public static R<Object> activeProcessInstance(String processInstanceId) {
        ProcessInstanceApi service = SpringUtil.getBean(ProcessInstanceApi.class);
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
        ProcessInstanceApi service = SpringUtil.getBean(ProcessInstanceApi.class);
        return service.queryProcessInstanceRecord(processInstanceId, tenantId);
    }

    /**
     * 创建流程
     *
     * @param node
     * @param processName
     * @return
     */
    public static R<String> createFlow(Node node, String userId, String processName) {
        cc.flyflow.inner.api.dto.request.process.CreateFlowDto createFlowDto = new cc.flyflow.inner.api.dto.request.process.CreateFlowDto();
        createFlowDto.setUserId(userId);
        //这里要复制一个对象 是因为在core模块里会默认将node添加一个结束节点  这样会影响到保存的node对象 即流程process表里也会加上这个结束节点了
        createFlowDto.setNode(JsonUtil.parseObject(JsonUtil.toJSONString(node), Node.class));

        createFlowDto.setProcessName(processName);

        FlowApi service = SpringUtil.getBean(FlowApi.class);

        return service.create(createFlowDto);


    }

    /**
     * 启动流程
     *
     * @param jsonObject
     * @return
     */
    public static R<String> startProcess(ProcessInstanceParamDto jsonObject) {

        FlowApi service = SpringUtil.getBean(FlowApi.class);

        return service.start(jsonObject);


    }

    /**
     * 通知消息事件继续执行
     * 异步触发器中使用的
     *
     * @param jsonObject
     * @return
     */
    public static R<Object> notifyMsgEvent(ProcessNotifyMessageDto jsonObject) {


        FlowApi service = SpringUtil.getBean(FlowApi.class);

        return service.notifyMsg(jsonObject);


    }


    /**
     * 清理所有的流程
     *
     * @param jsonObject
     * @return
     */
    public static R<Object> clearProcess(ClearProcessParamDto jsonObject) {


        FlowApi service = SpringUtil.getBean(FlowApi.class);

        return service.clearProcess(jsonObject);

    }


    /**
     * 查询指派任务
     *
     * @param jsonObject
     * @return
     */
    public static R<PageResultDto<TaskDto>> queryTodoTask(TodoTaskQueryParamDto jsonObject) {


        FlowApi service = SpringUtil.getBean(FlowApi.class);

        return service.queryTodoTask(jsonObject);


    }

    /**
     * 查询已办任务
     *
     * @param jsonObject
     * @return
     */
    public static R<PageResultDto<TaskDto>> queryCompletedTask(QueryFinishedTaskParamDto jsonObject) {

        FlowApi service = SpringUtil.getBean(FlowApi.class);

        return service.queryCompletedTask(jsonObject);


    }

    /**
     * 查询已办任务的流程实例
     *
     * @param jsonObject
     * @return
     */
    public static R<PageResultDto<String>> queryCompletedProcessInstance(ProcessQueryParamDto jsonObject) {

        FlowApi service = SpringUtil.getBean(FlowApi.class);

        return service.queryCompletedProcessInstance(jsonObject);


    }

    /**
     * 完成任务
     *
     * @param jsonObject
     * @return
     */
    public static R<Object> completeTask(TaskParamDto jsonObject) {

        TaskApi taskService = SpringUtil.getBean(TaskApi.class);
        return taskService.complete(jsonObject);


    }

    /**
     * 办理任务
     *
     * @param jsonObject
     * @return
     */
    public static R<Object> completeHandleTask(TaskParamDto jsonObject) {

        TaskApi taskService = SpringUtil.getBean(TaskApi.class);
        return taskService.completeHandleTask(jsonObject);


    }

    /**
     * 办理任务
     *
     * @param jsonObject
     * @return
     */
    public static R<Object> completeVoteTask(TaskParamDto jsonObject) {

        TaskApi taskService = SpringUtil.getBean(TaskApi.class);
        return taskService.completeVoteTask(jsonObject);


    }

    /**
     * 弃权投票
     *
     * @param jsonObject
     * @return
     */
    public static R<Object> abstainVoteTask(TaskParamDto jsonObject) {

        TaskApi taskService = SpringUtil.getBean(TaskApi.class);
        return taskService.abstainVoteTask(jsonObject);


    }

    /**
     * 完成抢单任务
     *
     * @param jsonObject
     * @return
     */
    public static R<Object> completeClaimTask(TaskParamDto jsonObject) {

        TaskApi taskService = SpringUtil.getBean(TaskApi.class);
        return taskService.completeClaimTask(jsonObject);


    }

    /**
     * 抢单任务
     *
     * @param jsonObject
     * @return
     */
    public static R<Object> claimTask(TaskParamDto jsonObject) {

        TaskApi taskService = SpringUtil.getBean(TaskApi.class);
        return taskService.claimTask(jsonObject);


    }

    /**
     * 退单任务
     *
     * @param jsonObject
     * @return
     */
    public static R<Object> unclaimTask(TaskParamDto jsonObject) {

        TaskApi taskService = SpringUtil.getBean(TaskApi.class);
        return taskService.unclaimTask(jsonObject);


    }

    /**
     * 完成合同签署任务
     *
     * @param jsonObject
     * @return
     */
    public static R<Object> completeSignContractTask(TaskParamDto jsonObject) {

        TaskApi taskService = SpringUtil.getBean(TaskApi.class);
        return taskService.completeSignContractTask(jsonObject);


    }

    /**
     * 查询签署的合同地址
     *
     * @param taskIdList
     * @return
     */
    public static R<Map<String, SignContractInfoDto>> queryTaskSignContractInfo(List<String> taskIdList) {


        TaskApi taskService = SpringUtil.getBean(TaskApi.class);
        return taskService.queryTaskSignContractInfo(taskIdList);


    }

    /**
     * 转交
     *
     * @param jsonObject
     * @return
     */
    public static R<Object> setAssignee(TaskParamDto jsonObject) {

        TaskApi taskService = SpringUtil.getBean(TaskApi.class);
        return taskService.setAssignee(jsonObject);


    }

    /**
     * 转交--管理员
     *
     * @param jsonObject
     * @return
     */
    public static R<Object> setAssigneeByAdmin(AdminHandOverDto jsonObject) {
        TaskApi taskService = SpringUtil.getBean(TaskApi.class);
        return taskService.setAssigneeByAdmin(jsonObject);


    }

    /**
     * 加签
     *
     * @param jsonObject
     * @return
     */
    public static R<Object> addAssignee(TaskParamDto jsonObject) {
        TaskApi taskService = SpringUtil.getBean(TaskApi.class);
        return taskService.addAssignee(jsonObject);


    }

    /**
     * 减签
     *
     * @param jsonObject
     * @return
     */
    public static R<Object> delAssignee(TaskParamDto jsonObject) {

        TaskApi taskService = SpringUtil.getBean(TaskApi.class);
        return taskService.delAssignee(jsonObject);


    }

    /**
     * 终止流程
     *
     * @param jsonObject
     * @return
     */
    public static R<Object> stopProcessInstance(ProcessInstanceParamDto jsonObject) {

        ProcessInstanceApi service = SpringUtil.getBean(ProcessInstanceApi.class);

        return service.delete(jsonObject);


    }

    /**
     * 解决委派任务
     *
     * @param jsonObject
     * @return
     */
    public static R<Object> resolveTask(TaskParamDto jsonObject) {
        TaskApi taskService = SpringUtil.getBean(TaskApi.class);
        return taskService.resolveTask(jsonObject);

    }

    /**
     * 退回
     *
     * @param jsonObject
     * @return
     */
    public static R<Object> reject(TaskParamDto jsonObject) {
        TaskApi taskService = SpringUtil.getBean(TaskApi.class);
        return taskService.reject(jsonObject);

    }


    /**
     * 撤回
     *
     * @param jsonObject
     * @return
     */
    public static R<Object> revoke(RevokeTaskParamDto jsonObject) {
        TaskApi taskService = SpringUtil.getBean(TaskApi.class);
        return taskService.revoke(jsonObject);


    }

    /**
     * 从当前节点撤回任务
     *
     * @param jsonObject
     * @return
     */
    public static R<Object> revokeAtCurrentNode(TaskParamDto jsonObject) {
        TaskApi taskService = SpringUtil.getBean(TaskApi.class);
        return taskService.revokeAtCurrentNode(jsonObject);


    }


    /**
     * 委派任务
     *
     * @param jsonObject
     * @return
     */
    public static R<Object> delegateTask(TaskParamDto jsonObject) {
        TaskApi taskService = SpringUtil.getBean(TaskApi.class);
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

        TaskApi taskService = SpringUtil.getBean(TaskApi.class);
        return taskService.queryTask(taskId, userId, processTenantId);


    }





    /**
     * 根据节点唯一id查询任务id
     * @param processInstanceId
     * @param nodeUniqueId
     * @return
     */
    public static R<List<String>> getTaskIdByNodeUniqueId(String processInstanceId, String nodeUniqueId) {
        TaskApi bean = SpringUtil.getBean(TaskApi.class);
        return bean.getTaskIdByNodeUniqueId(processInstanceId, nodeUniqueId);
    }


    /**
     * 检查条件是否符合
     *
     * @param processInstanceParamDto
     * @return
     */
    public static R<Boolean> checkConditionMatch(CheckConditionMatchDto processInstanceParamDto) {

        BaseApi service = SpringUtil.getBean(BaseApi.class);

        return service.checkConditionMatch(processInstanceParamDto, TenantUtil.get());


    }


}
