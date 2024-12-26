package cc.flyflow.core.servicetask;

import cc.flyflow.common.dto.flow.node.TriggerNode;
import cc.flyflow.common.utils.FlowUtil;
import cn.hutool.core.bean.BeanPath;
import cn.hutool.core.util.StrUtil;
import cc.flyflow.common.dto.flow.HttpSetting;
import cc.flyflow.common.dto.flow.HttpSettingData;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.HttpUtil;
import cc.flyflow.core.param.ParamDataStoreFactory;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;

import java.util.List;
import java.util.Map;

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
        TriggerNode triggerNode= (TriggerNode) node;


        Map<String, Object> variables = execution.getVariables();


        //判断后置事件

        HttpSetting backNotify = triggerNode.getHttpSetting();

        String result = null;
        try {

            result =  HttpUtil.flowExtensionHttpRequest(backNotify, variables, flowId, processInstanceId, null, null
                    , null, tenantId, nodeId, null, FlowUtil.getBizDefineUniqueId(variables), null);

            log.info(" 返回值:{}", result);
        } catch (Exception e) {
            log.error("触发器异常", e);
        }

        if (StrUtil.isNotBlank(result)) {
            Map<String, Object> resultMap = JsonUtil.parseObject(result, new JsonUtil.TypeReference<Map<String, Object>>() {
            });
            List<HttpSettingData> resultSetting = backNotify.getResult();
            for (HttpSettingData httpSettingData : resultSetting) {
                String value = httpSettingData.getValue();
                if (StrUtil.isNotBlank(value)) {
                    BeanPath beanPath = new BeanPath(httpSettingData.getField());
                    Object o = beanPath.get(resultMap);
                    execution.setVariable(value, o);
                }
            }
        }else{
            throw new RuntimeException("网络连接异常");
        }


    }
}
