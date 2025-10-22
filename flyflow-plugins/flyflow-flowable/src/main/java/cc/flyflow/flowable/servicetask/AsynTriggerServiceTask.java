package cc.flyflow.flowable.servicetask;

import cc.flyflow.flowable.param.ParamDataStoreFactory;
import cc.flyflow.flowable.utils.FlowableUtils;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.TriggerNode;
import cc.flyflow.inner.api.utils.FlowUtil;
import cc.flyflow.inner.api.utils.HttpUtil;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.flow.HttpSetting;
import cc.flyflow.outer.api.exception.BusinessException;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.ServiceTask;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;

import java.util.Map;

/**
 * 异步触发器任务处理器--java服务任务
 */
@Slf4j
public class AsynTriggerServiceTask implements JavaDelegate {
    @Override
    public void execute(DelegateExecution execution) {

        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;

        String tenantId = entity.getTenantId();

        ServiceTask currentFlowElement = (ServiceTask) entity.getCurrentFlowElement();


        String nodeId = FlowableUtils.getNodeIdFromExtension(currentFlowElement);
        String flowId = entity.getProcessDefinitionKey();
        String processInstanceId = entity.getProcessInstanceId();

        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, tenantId);

        TriggerNode triggerNode = (TriggerNode) node;

        String messageId = CharSequenceUtil.format("message_notify_{}", node.getId());


        Map<String, Object> variables = execution.getVariables();

        String s = IdUtil.fastSimpleUUID();
        ParamDataStoreFactory.getInstance().saveAll("msgId", s, messageId, tenantId);
        ParamDataStoreFactory.getInstance().saveAll("nodeId", s, node.getId(), tenantId);


        //节点唯一id
        Object nodeUniqueIdObj = variables.get(FlyFlowConstant.VariableKey.NODE_UNIQUE_ID);

        //判断后置事件

        HttpSetting backNotify = triggerNode.getHttpSetting();

        String result = null;
        try {

            result = HttpUtil.flowExtensionHttpRequest(
                    new HttpUtil.ExtensionHttpRequestParams(backNotify, variables, flowId, processInstanceId, s, null, null, tenantId, null, null, FlowUtil.getBizDefineUniqueId(variables), null, Convert.toStr(nodeUniqueIdObj)));

            log.info(" 返回值:{}", result);
        } catch (Exception e) {
            log.error("触发器异常", e);
        }

        if (CharSequenceUtil.isBlank(result)) {
            throw new BusinessException("网络连接异常");
        }

    }
}
