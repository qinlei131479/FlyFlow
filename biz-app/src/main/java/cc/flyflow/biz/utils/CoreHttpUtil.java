package cc.flyflow.biz.utils;

import cc.flyflow.common.dto.*;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.HttpUtil;
import cc.flyflow.common.utils.TenantUtil;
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

        String post = post(variableQueryParamDto, "/core/task/queryTaskVariables", null);
        return JsonUtil.parseObject(post, new JsonUtil.TypeReference<R<Map<String, Object>>>() {
        });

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

        String post = post(variableQueryParamDto, "/core/task/queryTaskComments", null);
        R<List<SimpleApproveDescDto>> listR = JsonUtil.parseObject(post, new JsonUtil.TypeReference<R<List<SimpleApproveDescDto>>>() {
        });
        return listR;

    }

    /**
     * 查询流程评论
     * 全部都是
     *
     * @param processInstanceId
     * @return
     */
    public static R<List<SimpleApproveDescDto>> queryProcessInstanceComments(String processInstanceId) {


        String post = get("/core/task/queryProcessInstanceComments?processInstanceId=" + processInstanceId);
        R<List<SimpleApproveDescDto>> listR = JsonUtil.parseObject(post, new JsonUtil.TypeReference<R<List<SimpleApproveDescDto>>>() {
        });
        return listR;

    }

    /**
     * queryTaskAssignee
     *
     * @param nodeId
     * @param processInstanceId
     * @return
     */
    public static R<List<TaskDto>> queryTaskAssignee(String nodeId, String processInstanceId) {
        TaskParamDto variableQueryParamDto = new TaskParamDto();
        variableQueryParamDto.setNodeId(nodeId);
        variableQueryParamDto.setProcessInstanceId(processInstanceId);

        String post = post(variableQueryParamDto, "/core/flow/queryTaskAssignee", null);
        R<List<TaskDto>> listR = JsonUtil.parseObject(post, new JsonUtil.TypeReference<R<List<TaskDto>>>() {
        });
        return listR;

    }

    /**
     * 查询流程变量
     * 全部都是
     *
     * @return
     */
    public static R<IndexPageStatistics> querySimpleData(String userId, String tenantId) {

        String s = get("/core/process-instance/querySimpleData?userId=" + userId, tenantId);
        return JsonUtil.parseObject(s, new JsonUtil.TypeReference<R<IndexPageStatistics>>() {
        });

    }

    /**
     * 查询流程表单数据
     *
     * @return
     */
    public static R<Map<String, Object>> queryExecutionVariables(String executionId) {
        VariableQueryParamDto v = new VariableQueryParamDto();
        v.setExecutionId(executionId);


        String s = post(v, "/core/process-instance/queryVariables", null);
        return JsonUtil.parseObject(s, new JsonUtil.TypeReference<R<Map<String, Object>>>() {
        });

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
        createFlowDto.setNode(node);
        createFlowDto.setProcessName(processName);

        String post = post(createFlowDto, "/core/flow/create", tenantId);
        R<String> r = JsonUtil.parseObject(post, R.class);
        return r;

    }

    /**
     * 启动流程
     *
     * @param jsonObject
     * @return
     */
    public static R<String> startProcess(ProcessInstanceParamDto jsonObject) {

        String post = post(jsonObject, "/core/flow/start", TenantUtil.get());
        return JsonUtil.parseObject(post, new JsonUtil.TypeReference<R<String>>() {
        });

    }

    /**
     * 通知消息事件继续执行
     * 异步触发器中使用的
     *
     * @param jsonObject
     * @return
     */
    public static R notifyMsgEvent(ProcessNotifyMessageDto jsonObject) {

        String post = post(jsonObject, "/core/flow/notifyMsg", null);
        return JsonUtil.parseObject(post, new JsonUtil.TypeReference<R>() {
        });
    }


    /**
     * 清理所有的流程
     *
     * @param jsonObject
     * @return
     */
    public static R clearProcess(ClearProcessParamDto jsonObject) {

        String post = post(jsonObject, "/core/flow/clearProcess", null);
        return JsonUtil.parseObject(post, new JsonUtil.TypeReference<R>() {
        });
    }


    /**
     * 查询指派任务
     *
     * @param jsonObject
     * @return
     */
    public static R<PageResultDto<TaskDto>> queryTodoTask(TaskQueryParamDto jsonObject) {

        String post = post(jsonObject, "/core/flow/queryTodoTask", null);

        R<PageResultDto<TaskDto>> r = JsonUtil.parseObject(post, new JsonUtil.TypeReference<R<PageResultDto<TaskDto>>>() {
        });
        return r;

    }

    /**
     * 查询已办任务
     *
     * @param jsonObject
     * @return
     */
    public static R<PageResultDto<TaskDto>> queryCompletedTask(TaskQueryParamDto jsonObject) {

        String post = post(jsonObject, "/core/flow/queryCompletedTask", null);
        R<PageResultDto<TaskDto>> r = JsonUtil.parseObject(post, new JsonUtil.TypeReference<R<PageResultDto<TaskDto>>>() {
        });
        return r;

    }

    /**
     * 查询已办任务的流程实例
     *
     * @param jsonObject
     * @return
     */
    public static R<PageResultDto<ProcessInstanceDto>> queryCompletedProcessInstance(ProcessQueryParamDto jsonObject) {

        String post = post(jsonObject, "/core/flow/queryCompletedProcessInstance", null);
        R<PageResultDto<ProcessInstanceDto>> r = JsonUtil.parseObject(post, new JsonUtil.TypeReference<R<PageResultDto<ProcessInstanceDto>>>() {
        });
        return r;

    }

    /**
     * 完成任务
     *
     * @param jsonObject
     * @return
     */
    public static R completeTask(TaskParamDto jsonObject) {

        String post = post(jsonObject, "/core/task/complete", null);
        return JsonUtil.parseObject(post, R.class);

    }

    /**
     * 完成合同签署任务
     *
     * @param jsonObject
     * @return
     */
    public static R completeSignContractTask(TaskParamDto jsonObject) {

        String post = post(jsonObject, "/core/task/completeSignContractTask", null);
        return JsonUtil.parseObject(post, R.class);

    }

    /**
     * 查询签署的合同地址
     *
     * @param taskIdList
     * @return
     */
    public static R<Map<String, SignContractInfoDto>> queryTaskSignContractInfo(List<String> taskIdList) {

        String post = post(taskIdList, "/core/task/queryTaskSignContractInfo", null);

        R r = JsonUtil.parseObject(post, new JsonUtil.TypeReference<R<Map<String, SignContractInfoDto>>>() {
        });
        return r;

    }

    /**
     * 转交
     *
     * @param jsonObject
     * @return
     */
    public static R setAssignee(TaskParamDto jsonObject) {

        String post = post(jsonObject, "/core/task/setAssignee", null);
        return JsonUtil.parseObject(post, R.class);


    }

    /**
     * 转交--管理员
     *
     * @param jsonObject
     * @return
     */
    public static R setAssigneeByAdmin(AdminHandOverDto jsonObject) {

        String post = post(jsonObject, "/core/task/setAssigneeByAdmin", null);
        return JsonUtil.parseObject(post, R.class);

    }

    /**
     * 加签
     *
     * @param jsonObject
     * @return
     */
    public static String addAssignee(TaskParamDto jsonObject) {

        return post(jsonObject, "/core/task/addAssignee", null);

    }

    /**
     * 减签
     *
     * @param jsonObject
     * @return
     */
    public static R delAssignee(TaskParamDto jsonObject) {

        String post = post(jsonObject, "/core/task/delAssignee", null);
        R r = JsonUtil.parseObject(post, new JsonUtil.TypeReference<R>() {
        });
        return r;

    }

    /**
     * 终止流程
     *
     * @param jsonObject
     * @return
     */
    public static R stopProcessInstance(ProcessInstanceParamDto jsonObject) {

        String post = post(jsonObject, "/core/process-instance/delete", null);
        R r = JsonUtil.parseObject(post, new JsonUtil.TypeReference<R>() {
        });
        return r;

    }

    /**
     * 解决委派任务
     *
     * @param jsonObject
     * @return
     */
    public static String resolveTask(TaskParamDto jsonObject) {

        return post(jsonObject, "/core/task/resolveTask", null);

    }

    /**
     * 退回
     *
     * @param jsonObject
     * @return
     */
    public static String reject(TaskParamDto jsonObject) {

        return post(jsonObject, "/core/task/reject", null);

    }


    /**
     * 撤回
     *
     * @param jsonObject
     * @return
     */
    public static R revoke(TaskParamDto jsonObject) {

        String post = post(jsonObject, "/core/task/revoke", null);
        return JsonUtil.parseObject(post, R.class);

    }

    /**
     * 从当前节点撤回任务
     *
     * @param jsonObject
     * @return
     */
    public static R revokeAtCurrentNode(TaskParamDto jsonObject) {

        String post = post(jsonObject, "/core/task/revokeAtCurrentNode", null);
        return JsonUtil.parseObject(post, R.class);

    }

    /**
     * 提交评论
     *
     * @param jsonObject
     * @return
     */
    public static R submitComment(TaskParamDto jsonObject) {

        String post = post(jsonObject, "/core/task/submitComment", null);
        return JsonUtil.parseObject(post, R.class);

    }

    /**
     * 委派任务
     *
     * @param jsonObject
     * @return
     */
    public static R delegateTask(TaskParamDto jsonObject) {

        String post = post(jsonObject, "/core/task/delegateTask", null);
        R r = JsonUtil.parseObject(post, R.class);

        return r;

    }


    /**
     * 查询任务
     *
     * @param taskId
     * @param userId
     * @return
     */
    public static R<TaskResultDto> queryTask(String taskId, String userId) {

        String s = get(StrUtil.format("/core/task/queryTask?taskId={}&userId={}", taskId, userId));
        R<TaskResultDto> r = JsonUtil.parseObject(s, new JsonUtil.TypeReference<R<TaskResultDto>>() {
        });
        return r;

    }


    /**
     * 删除流程
     *
     * @param processInstanceParamDto
     * @return
     */
    public static R deleteProcessInstance(ProcessInstanceParamDto processInstanceParamDto) {

        String s = post(processInstanceParamDto, StrUtil.format("/core/process-instance/delete"), null);
        R r = JsonUtil.parseObject(s, new JsonUtil.TypeReference<R>() {
        });
        return r;

    }

    /**
     * 检查条件是否符合
     *
     * @param processInstanceParamDto
     * @return
     */
    public static R<Boolean> checkConditionMatch(CheckConditionMatchDto processInstanceParamDto) {

        String s = post(processInstanceParamDto, StrUtil.format("/core/base/checkConditionMatch"), null);
        R<Boolean> r = JsonUtil.parseObject(s, new JsonUtil.TypeReference<R<Boolean>>() {
        });
        return r;

    }


}
