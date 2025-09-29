package cc.flyflow.core.listeners;

import cc.flyflow.core.param.ParamDataStoreFactory;
import cc.flyflow.core.utils.FlowableUtils;
import cc.flyflow.inner.api.utils.HttpUtil;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.flow.HttpSetting;
import cc.flyflow.outer.api.dto.flow.node.ApproveNode;
import cc.flyflow.outer.api.dto.flow.node.Node;
import cc.flyflow.outer.api.dto.flow.node.config.Listener;
import cc.flyflow.outer.api.exception.BusinessException;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.TaskService;
import org.flowable.task.service.delegate.DelegateTask;
import org.flowable.task.service.delegate.TaskListener;
import org.flowable.task.service.impl.persistence.entity.TaskEntityImpl;

import java.util.Map;

/**
 * 审批节点
 */
@Slf4j
public class ApprovalCreateListener implements TaskListener {
    @Override
    public void notify(DelegateTask delegateTask) {

        TaskService taskService = SpringUtil.getBean(TaskService.class);


        String assignee = delegateTask.getAssignee();
        String name = delegateTask.getName();
        log.info("审批人创建了 任务{}-执行人:{}", name, assignee);
        String processInstanceId = delegateTask.getProcessInstanceId();
        org.flowable.task.service.impl.persistence.entity.TaskEntityImpl taskEntity = (TaskEntityImpl) delegateTask;


        String tenantId = taskEntity.getTenantId();

        String nodeId = taskEntity.getTaskDefinitionKey();
        String processDefinitionId = taskEntity.getProcessDefinitionId();
        //流程id
        String flowId = FlowableUtils.getFlowId(processDefinitionId, tenantId);

        //设置流程唯一id
        String taskId = taskEntity.getId();
        taskService.setVariableLocal(taskId, FlyFlowConstant.VariableKey.FLOW_UNIQUE_ID,
                FlowableUtils.getFlowUniqueId(nodeId, flowId, processInstanceId, delegateTask.getTenantId())
        );
        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, tenantId);

        ApproveNode approveNode = (ApproveNode) node;

        //所有的变量
        Map<String, Object> variables = taskService.getVariables(taskId);

        //任务创建了
        Listener listener = approveNode.getListener();
        if (listener != null) {
            HttpSetting create = listener.getCreate();
            if (create != null) {
                Boolean enable = create.getEnable();
                if (enable) {
                    //任务通知第三方接口
                    Dict set = Dict.create()
                            .set("userId", assignee)
                            .set("nodeId", nodeId)
                            .set("taskId", taskId);
                    String s = HttpUtil.flowExtensionHttpRequest(
                            new HttpUtil.ExtensionHttpRequestParams(create, variables, flowId, processInstanceId, null, null, set, tenantId, null, null, null, null));
                    if (StrUtil.isNotBlank(s)) {
                        R r = JsonUtil.parseObject(s, R.class);
                        if (!r.isOk()) {
                            throw new BusinessException(r.getMsg());
                        }
                    }
                }
            }
        }

    }
}
