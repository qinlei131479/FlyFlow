package cc.flyflow.core.servicetask;

import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.flow.node.Node;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.core.param.ParamDataStoreFactory;
import cc.flyflow.core.utils.FlowableUtils;
import cc.flyflow.outer.api.dto.flow.node.SubProcessNode;
import cc.flyflow.outer.api.dto.flow.node.config.SubProcessTimeOutConfig;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.ServiceTask;
import org.flowable.common.engine.impl.de.odysseus.el.ExpressionFactoryImpl;
import org.flowable.common.engine.impl.de.odysseus.el.util.SimpleContext;
import org.flowable.common.engine.impl.javax.el.ExpressionFactory;
import org.flowable.common.engine.impl.javax.el.PropertyNotFoundException;
import org.flowable.common.engine.impl.javax.el.ValueExpression;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;

import java.util.HashMap;
import java.util.Map;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.NODE_JUMP_KEY;

/**
 * 子流程节点  过期了  先跳转到这里 然后跳转到指定节点--java服务任务
 */
@Slf4j
public class SubProcessTimeOutServiceTask implements JavaDelegate {
    @Override
    public void execute(DelegateExecution execution) {

        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;

        String flowId = entity.getProcessDefinitionKey();
        String processInstanceId = entity.getProcessInstanceId();

        ServiceTask currentFlowElement = (ServiceTask) entity.getCurrentFlowElement();


        String nodeId = FlowableUtils.getNodeIdFromExtension(currentFlowElement);

        String tenantId = entity.getTenantId();
        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, tenantId);

        SubProcessNode subProcessNode = (SubProcessNode) node;


        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

        SubProcessTimeOutConfig timeoutSetting = subProcessNode.getTimeoutSetting();


        //判断发起人
        String targetKey = timeoutSetting.getTargetNodeId();
        if (StrUtil.equals(targetKey, FlyFlowConstant.VariableKey.START_NODE)) {
            targetKey = StrUtil.format("{}_user_task", targetKey);
            runtimeService.setVariable(execution.getId(),
                    FlyFlowConstant.VariableKey.REJECT_TO_STARTER_NODE, true);
        }

        runtimeService.setVariable(execution.getId(), StrUtil.format(NODE_JUMP_KEY, targetKey), nodeId);


        //跳转
        runtimeService.createChangeActivityStateBuilder()
                .processInstanceId(processInstanceId)
                .moveActivityIdTo(entity.getActivityId(), targetKey)
                .changeState();


    }

    /**
     * 原生的解析表达式
     *
     * @param params 变量的值
     * @param exp    表达式
     * @param clazz  映射出来的值
     * @return
     */
    public <T> T getValue(Map<String, Object> params, String exp, Class<T> clazz) {
        ExpressionFactory factory = new ExpressionFactoryImpl();
        SimpleContext context = new SimpleContext();
        if (CollUtil.isNotEmpty(params)) {
            params.forEach((k, v) -> {
                if (v instanceof ObjectNode) {
                    Map<Object, Object> jsonObject = JsonUtil.parseObject(v.toString());
                    Map<Object, Object> vs = new HashMap<>();
                    for (Object objkey : jsonObject.keySet()) {
                        vs.put(objkey, jsonObject.get(objkey));
                    }
                    context.setVariable(k, factory.createValueExpression(vs, Map.class));
                } else {
                    context.setVariable(k, factory.createValueExpression(v, Object.class));
                }
            });
        }

        try {
            ValueExpression e = factory.createValueExpression(context, exp, clazz);
            Object returnObj = e.getValue(context);
            log.info("表达式返回值：{}", returnObj);
            return JsonUtil.parseObject(returnObj.toString(), clazz);
        } catch (PropertyNotFoundException e) {
            log.error("流程变量的属性找不到，请确认!", e);
            throw new RuntimeException("流程变量的属性找不到，请确认!", e);
        }

    }

}
