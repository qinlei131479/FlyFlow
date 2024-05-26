package cc.flyflow.core.servicetask;

import cc.flyflow.common.constants.ApproveResultEnum;
import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.Refuse;
import cc.flyflow.common.dto.flow.node.ApproveNode;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.core.node.NodeDataStoreFactory;
import cc.flyflow.core.utils.FlowableUtils;
import cn.hutool.core.map.MapUtil;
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

import static cc.flyflow.common.constants.ProcessInstanceConstant.VariableKey.*;

/**
 * 审批任务处理器--java服务任务
 */
@Slf4j
public class ApproveServiceTask implements JavaDelegate {
    @Override
    public void execute(DelegateExecution execution) {

        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;
        String nodeIdAtServiceTask = entity.getActivityId();
        String flowId = entity.getProcessDefinitionKey();
        String processInstanceId = entity.getProcessInstanceId();

        ServiceTask currentFlowElement = (ServiceTask) entity.getCurrentFlowElement();


        String nodeId = FlowableUtils.getNodeIdFromExtension(currentFlowElement);

        Integer result = execution.getVariable(StrUtil.format("{}_{}", nodeId, APPROVE_NODE_RESULT), Integer.class);
        if(result==null||StrUtil.startWith(nodeId, START_NODE)){
            result = execution.getVariable(StrUtil.format("{}_{}", START_NODE, APPROVE_NODE_RESULT), Integer.class);
        }

        //审批通过自动跳转节点
        String autoJumpBackNodeId = execution.getVariable(StrUtil.format(REJECT_PASS_AUTO_BACK_KEY,
                nodeId), String.class);

        log.info("审批服务任务 结果:{}  {} {} 自动跳到节点：{}", flowId, nodeIdAtServiceTask, result, autoJumpBackNodeId);

        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

        //删除自动跳回节点
        runtimeService.removeVariable(execution.getId(), StrUtil.format(REJECT_PASS_AUTO_BACK_KEY, nodeId));


        if (result != null) {

            //判断整体流程是通过还是拒绝
            execution.setVariable(StrUtil.format("{}_{}", flowId, APPROVE_RESULT),
                    result);


            if (result == ApproveResultEnum.PASS.getValue().intValue()) {
                //审批通过

                if (StrUtil.isNotBlank(autoJumpBackNodeId)) {

                    runtimeService.setVariable(execution.getId(), StrUtil.format(NODE_JUMP_KEY, autoJumpBackNodeId), nodeId);

                    runtimeService.createChangeActivityStateBuilder()
                            .processInstanceId(processInstanceId)
                            .moveActivityIdTo(nodeIdAtServiceTask, autoJumpBackNodeId)
                            .changeState();
                }


            }
            if (result == ApproveResultEnum.REFUSE.getValue().intValue()) {
                //跳转
                String targetKey = ProcessInstanceConstant.VariableKey.END;

                Node node = NodeDataStoreFactory.getInstance().getNode(flowId, nodeId, execution.getTenantId());
                if (node instanceof ApproveNode) {

                    ApproveNode approveNode = (ApproveNode) node;

                    Refuse refuse = approveNode.getRefuse();
                    if (refuse != null) {
                        String handler = refuse.getHandler();
                        if (StrUtil.equals(handler, ProcessInstanceConstant.UserTaskRefuseHandler.TO_NODE)) {
                            targetKey = refuse.getNodeId();
                        }
                    }
                    if (StrUtil.equals(targetKey, START_NODE)) {
                        targetKey = StrUtil.format("{}_user_task", targetKey);
                        runtimeService.setVariable(execution.getId(),
                                ProcessInstanceConstant.VariableKey.REJECT_TO_STARTER_NODE, true);
                    }
//                runtimeService.setVariable(execution.getId(), FLOW_UNIQUE_ID, IdUtil.fastSimpleUUID());

                    if (!StrUtil.equals(END, targetKey)) {
                        //不是结束节点的时候 再添加变量
                        runtimeService.setVariable(execution.getId(), StrUtil.format(NODE_JUMP_KEY, targetKey), nodeId);
                        //设置自动跳回节点
                        if (refuse.getJumpBack() != null && refuse.getJumpBack()) {
                            runtimeService.setVariable(execution.getId(), StrUtil.format(REJECT_PASS_AUTO_BACK_KEY, targetKey), nodeId);
                        }


                    }

                    runtimeService.createChangeActivityStateBuilder()
                            .processInstanceId(processInstanceId)
                            .moveActivityIdTo(nodeIdAtServiceTask, targetKey)
                            .changeState();

                }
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
        if (MapUtil.isNotEmpty(params)) {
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
