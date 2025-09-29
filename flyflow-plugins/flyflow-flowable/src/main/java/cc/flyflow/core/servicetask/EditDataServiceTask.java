package cc.flyflow.core.servicetask;

import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.dto.flow.node.Node;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.core.param.ParamDataStoreFactory;
import cc.flyflow.inner.api.api.core.BaseApi;
import cc.flyflow.inner.api.dto.CheckConditionMatchDto;
import cc.flyflow.outer.api.dto.flow.node.EditDataNode;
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
    @Override
    public void execute(DelegateExecution execution) {

        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;
        String nodeId = entity.getActivityId();
        String flowId = entity.getProcessDefinitionKey();
        String processInstanceId = entity.getProcessInstanceId();

        String tenantId = entity.getTenantId();
        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, tenantId);
        EditDataNode editDataNode = (EditDataNode) node;


        Map<String, Object> variables = execution.getVariables();


        Map<String, Object> map = handleDynamicConfigData(execution.getTenantId(), variables, editDataNode.getDynamicFormConfig());
        log.info("修改数据的参数集合--{}:{}", execution.getId(), JsonUtil.toJSONString(map));

        execution.setVariables(map);

    }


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
            if (match) {
                List<FormItemVO.DynamicFormConfig.FormConfig> list = formConfig.getList();
                for (FormItemVO.DynamicFormConfig.FormConfig config : list) {


                    Object value = config.getValue();

                    valueMap.put(config.getFormId(), value);

                }
            }

        }

        return valueMap;
    }

}
