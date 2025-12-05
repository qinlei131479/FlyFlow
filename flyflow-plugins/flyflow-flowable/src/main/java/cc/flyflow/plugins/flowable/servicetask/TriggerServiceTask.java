package cc.flyflow.plugins.flowable.servicetask;

import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.TriggerNode;
import cc.flyflow.inner.api.dto.node.config.ExceptionHandlerConfig;
import cc.flyflow.inner.api.utils.FlowUtil;
import cc.flyflow.inner.api.utils.HttpUtil;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.flow.HttpSetting;
import cc.flyflow.outer.api.dto.flow.HttpSettingData;
import cc.flyflow.outer.api.exception.BusinessException;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.plugins.flowable.param.ParamDataStoreFactory;
import cc.flyflow.plugins.flowable.utils.FlowableUtils;
import cn.hutool.core.bean.BeanPath;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.text.CharSequenceUtil;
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
    private static void handleException(String executionId, Integer rule, String returnMsg,

                                        String processInstanceId, String activityId, String defaultJumpNodeId,String currentMainNodeId) {
        if (rule == FlyFlowConstant.TriggerNodeExceptionRule.THORW_EXCEPTION) {
            throw new BusinessException(returnMsg);
        }

        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

        if (rule == FlyFlowConstant.TriggerNodeExceptionRule.END) {
            //终止流程
            String targetKey = FlyFlowConstant.VariableKey.END_NODE_ID;
            runtimeService.createChangeActivityStateBuilder()
                    .processInstanceId(processInstanceId)
                    .moveActivityIdTo(activityId, targetKey)
                    .changeState();
        }
        if (rule == FlyFlowConstant.TriggerNodeExceptionRule.JUMP_NODE) {
            //跳转节点

            //添加跳转变量 为了记录从哪里跳转的 也是为了画图
            runtimeService.setVariable(executionId, CharSequenceUtil.format(NODE_JUMP_KEY, defaultJumpNodeId), currentMainNodeId);

            //跳转
            runtimeService.createChangeActivityStateBuilder()
                    .processInstanceId(processInstanceId)
                    .moveActivityIdTo(activityId, defaultJumpNodeId)
                    .changeState();
        }
    }

    @Override
    public void execute(DelegateExecution execution) {

        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;
        String activityId = entity.getActivityId();


        String flowId = entity.getProcessDefinitionKey();
        String processInstanceId = entity.getProcessInstanceId();

        String mainNodeId = FlowableUtils.getNodeIdFromExtension(processInstanceId, activityId);


        String tenantId = entity.getTenantId();
        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, mainNodeId, tenantId);
        TriggerNode triggerNode = (TriggerNode) node;


        Map<String, Object> variables = execution.getVariables();
//节点唯一id
        Object mainNodeUniqueIdObj = variables.get(FlyFlowConstant.VariableKey.MAIN_NODE_UNIQUE_ID);
        //判断后置事件

        HttpSetting backNotify = triggerNode.getHttpSetting();

        String result = null;
        try {

            result = HttpUtil.flowExtensionHttpRequest(
                    new HttpUtil.ExtensionHttpRequestParams(backNotify, variables, flowId, processInstanceId, null, null, tenantId, mainNodeId, null, FlowUtil.getBizDefineUniqueId(variables), null, Convert.toStr(mainNodeUniqueIdObj)));

            log.info(" 返回值:{}", result);
        } catch (Exception e) {
            log.error("触发器异常", e);
        }

        if (CharSequenceUtil.isNotBlank(result)) {
            R<Map<String, Object>> r = JsonUtil.parseObject(result,
                    new JsonUtil.TypeReference<>() {
                    });
            assert r != null;
            if (r.isOk()) {
                List<HttpSettingData> resultSetting = backNotify.getResult();
                for (HttpSettingData httpSettingData : resultSetting) {
                    String value = httpSettingData.getValue();

                    BeanPath beanPath = new BeanPath(httpSettingData.getField());
                    Object o = beanPath.get(r.getData());
                    execution.setVariable(value, o);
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
                        handleException(execution.getId(), nodeRule.getRule(), r.getMsg(), processInstanceId, activityId,
                                nodeRule.getJumpNodeId(),mainNodeId);
                    } else {
                        Integer defaultRule = exceptionHandler.getDefaultRule();
                        handleException(execution.getId(), defaultRule, r.getMsg(), processInstanceId, activityId,
                                exceptionHandler.getDefaultJumpNodeId(),mainNodeId);
                    }

                } else {
                    throw new BusinessException("未配置异常机制");
                }
            }

        } else {
            throw new BusinessException("网络连接异常");
        }


    }
}
