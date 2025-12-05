package cc.flyflow.plugins.flowable.servicetask;

import cc.flyflow.inner.api.convert.MatchConditionConvert;
import cc.flyflow.inner.api.dto.node.EmptyNode;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.RouteNode;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.plugins.flowable.expression.condition.NodeExpressionResultStrategyFactory;
import cc.flyflow.plugins.flowable.param.ParamDataStoreFactory;
import cc.flyflow.plugins.flowable.utils.FlowableUtils;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.impl.de.odysseus.el.ExpressionFactoryImpl;
import org.flowable.common.engine.impl.de.odysseus.el.util.SimpleContext;
import org.flowable.common.engine.impl.javax.el.ExpressionFactory;
import org.flowable.common.engine.impl.javax.el.ValueExpression;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.NODE_JUMP_KEY;

/**
 * 触发器任务处理器--java服务任务
 */
@Slf4j
public class RouteServiceTask implements JavaDelegate {
    @Override
    public void execute(DelegateExecution execution) {

        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;
        String activityId = entity.getActivityId();
        String flowId = entity.getProcessDefinitionKey();
        String processInstanceId = entity.getProcessInstanceId();

        String mainNodeId = FlowableUtils.getNodeIdFromExtension(processInstanceId, activityId);


        String tenantId = entity.getTenantId();
        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, mainNodeId, tenantId);

        RouteNode rn = (RouteNode) node;

        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);


        List<EmptyNode> list = rn.getList();

        for (EmptyNode routeNode : list) {

            boolean match = NodeExpressionResultStrategyFactory.handle(SpringUtil.getBean(MatchConditionConvert.class).toFromEmptyNode(routeNode), execution.getVariables(),
                    tenantId);
            if (match) {


                //判断发起人
                String targetKey = routeNode.getNodeId();
                if (CharSequenceUtil.equals(targetKey, FlyFlowConstant.VariableKey.START_NODE)) {
                    runtimeService.setVariable(execution.getId(),
                            FlyFlowConstant.VariableKey.REJECT_TO_STARTER_NODE, true);
                }

                runtimeService.setVariable(execution.getId(), CharSequenceUtil.format(NODE_JUMP_KEY, targetKey), mainNodeId);


                //跳转
                runtimeService.createChangeActivityStateBuilder()
                        .processInstanceId(processInstanceId)
                        .moveActivityIdTo(activityId, targetKey)
                        .changeState();
                break;
            }
        }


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

                    for (Map.Entry<Object, Object> entry : jsonObject.entrySet()) {
                        vs.put(entry.getKey(),entry.getValue());
                    }
                    context.setVariable(k, factory.createValueExpression(vs, Map.class));
                } else {
                    context.setVariable(k, factory.createValueExpression(v, Object.class));
                }
            });
        }


            ValueExpression e = factory.createValueExpression(context, exp, clazz);
            Object returnObj = e.getValue(context);
            log.info("表达式返回值：{}", returnObj);
            return JsonUtil.parseObject(returnObj.toString(), clazz);


    }

}
