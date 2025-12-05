package cc.flyflow.plugins.flowable.servicetask;

import cc.flyflow.inner.api.api.core.BaseApi;
import cc.flyflow.inner.api.dto.CheckConditionMatchDto;
import cc.flyflow.inner.api.dto.node.EditDataNode;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.plugins.flowable.param.ParamDataStoreFactory;
import cc.flyflow.plugins.flowable.utils.FlowableUtils;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 修改数据任务处理器--java服务任务
 */
@Slf4j
public class EditDataServiceTask implements JavaDelegate {
    public static Map<String, Object> handleDynamicConfigData(String tenantId,
                                                              Map<String, Object> paramMap, List<FormItemVO.DynamicFormConfig> dynamicFormConfig1) {

        Map<String, Object> valueMap = new HashMap<>();

        //处理条件是否匹配
        for (FormItemVO.DynamicFormConfig formConfig : dynamicFormConfig1) {
            if (formConfig.getCondition() == null || CollUtil.isEmpty(formConfig.getCondition().getConditionList())) {
                continue;
            }
            CheckConditionMatchDto conditionMatchDto = new CheckConditionMatchDto();
            conditionMatchDto.setNode(formConfig.getCondition());

            conditionMatchDto.setParamMap(paramMap);

            BaseApi service = SpringUtil.getBean(BaseApi.class);

            Boolean match = service.checkConditionMatch(conditionMatchDto, tenantId).getData();
            if (match.booleanValue()) {
                List<FormItemVO.DynamicFormConfig.FormConfig> list = formConfig.getList();
                for (FormItemVO.DynamicFormConfig.FormConfig config : list) {


                    Object value = config.getValue();

                    valueMap.put(config.getFormId(), value);

                }
            }

        }

        return valueMap;
    }

    @Override
    public void execute(DelegateExecution execution) {

        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;
        String activityId = entity.getActivityId();
        String flowId = entity.getProcessDefinitionKey();

        String tenantId = entity.getTenantId();
        String processInstanceId = entity.getProcessInstanceId();

        String mainNodeId = FlowableUtils.getNodeIdFromExtension(processInstanceId, activityId);


        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, mainNodeId, tenantId);
        EditDataNode editDataNode = (EditDataNode) node;


        Map<String, Object> variables = execution.getVariables();


        Map<String, Object> map = handleDynamicConfigData(execution.getTenantId(), variables, editDataNode.getDynamicFormConfig());
        log.info("修改数据的参数集合--{}:{}", execution.getId(), JsonUtil.toJSONString(map));

        execution.setVariables(map);

    }

}
