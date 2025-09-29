package cc.flyflow.core.servicetask;

import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.flow.HttpSetting;
import cc.flyflow.outer.api.dto.flow.HttpSettingData;
import cc.flyflow.outer.api.dto.flow.node.Node;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.core.param.ParamDataStoreFactory;
import cc.flyflow.outer.api.dto.flow.node.TriggerNode;
import cc.flyflow.outer.api.dto.flow.node.config.ExceptionHandlerConfig;
import cc.flyflow.inner.api.utils.FlowUtil;
import cc.flyflow.inner.api.utils.HttpUtil;
import cn.hutool.core.bean.BeanPath;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.NODE_JUMP_KEY;

/**
 * 触发器任务处理器--java服务任务
 */
@Slf4j
public class TriggerServiceTask implements JavaDelegate {
    @Override
    public void execute(DelegateExecution execution) {

        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;
        String nodeId = entity.getActivityId();
        String flowId = entity.getProcessDefinitionKey();
        String processInstanceId = entity.getProcessInstanceId();

        String tenantId = entity.getTenantId();
        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, tenantId);
        TriggerNode triggerNode = (TriggerNode) node;


        Map<String, Object> variables = execution.getVariables();

        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

        //判断后置事件

        HttpSetting backNotify = triggerNode.getHttpSetting();

        String result = null;
        try {

            result = HttpUtil.flowExtensionHttpRequest(
                    new HttpUtil.ExtensionHttpRequestParams(backNotify, variables, flowId, processInstanceId, null, null, null, tenantId, nodeId, null, FlowUtil.getBizDefineUniqueId(variables), null));

            log.info(" 返回值:{}", result);
        } catch (Exception e) {
            log.error("触发器异常", e);
        }

        if (StrUtil.isNotBlank(result)) {
            R<Map<String, Object>> r = JsonUtil.parseObject(result,
                    new JsonUtil.TypeReference<R<Map<String, Object>>>() {
                    });
            if (r.isOk()) {
                List<HttpSettingData> resultSetting = backNotify.getResult();
                for (HttpSettingData httpSettingData : resultSetting) {
                    String value = httpSettingData.getValue();
                    if (StrUtil.isNotBlank(value)) {
                        BeanPath beanPath = new BeanPath(httpSettingData.getField());
                        Object o = beanPath.get(r.getData());
                        execution.setVariable(value, o);
                    }
                }
            } else {
                //异常处理机制
                Integer code = r.getCode();
                ExceptionHandlerConfig exceptionHandler = triggerNode.getExceptionHandler();
                if (exceptionHandler != null) {
                    List<ExceptionHandlerConfig.NodeRule> rules = exceptionHandler.getRules();
                    if (rules == null) {
                        rules = new ArrayList<>();
                    }
                    //看看是否有单独为code配置了规则
                    ExceptionHandlerConfig.NodeRule nodeRule = rules.stream().filter(w -> code != null && w.getCode() == code.intValue()).findFirst().orElse(null);

                    if (nodeRule != null) {
                        handleException(execution.getId(), nodeRule.getRule(), r.getMsg(), processInstanceId, nodeId,
                                nodeRule.getJumpNodeId());
                    } else {
                        Integer defaultRule = exceptionHandler.getDefaultRule();
                        handleException(execution.getId(), defaultRule, r.getMsg(), processInstanceId, nodeId,
                                exceptionHandler.getDefaultJumpNodeId());
                    }

                } else {
                    throw new RuntimeException("未配置异常机制");
                }
            }

        } else {
            throw new RuntimeException("网络连接异常");
        }


    }

    private static void handleException(String executionId, Integer rule, String returnMsg,

                                        String processInstanceId, String currentNodeId, String defaultJumpNodeId) {
        if (rule == FlyFlowConstant.TriggerNodeExceptionRule.THORW_EXCEPTION) {
            throw new RuntimeException(returnMsg);
        }
        if (rule == FlyFlowConstant.TriggerNodeExceptionRule.IGNORE) {
            //忽略异常了 不管了
        }
        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

        if (rule == FlyFlowConstant.TriggerNodeExceptionRule.END) {
            //终止流程
            String targetKey = FlyFlowConstant.VariableKey.END_NODE_ID;
            runtimeService.createChangeActivityStateBuilder()
                    .processInstanceId(processInstanceId)
                    .moveActivityIdTo(currentNodeId, targetKey)
                    .changeState();
        }
        if (rule == FlyFlowConstant.TriggerNodeExceptionRule.JUMP_NODE) {
            //跳转节点

            //添加跳转变量 为了记录从哪里跳转的 也是为了画图
            runtimeService.setVariable(executionId, StrUtil.format(NODE_JUMP_KEY, defaultJumpNodeId), currentNodeId);

            //跳转
            runtimeService.createChangeActivityStateBuilder()
                    .processInstanceId(processInstanceId)
                    .moveActivityIdTo(currentNodeId, defaultJumpNodeId)
                    .changeState();
        }
    }
}
