package cc.flyflow.core.servicetask;

import cc.flyflow.core.param.ParamDataStoreFactory;
import cc.flyflow.core.utils.BizHttpUtil;
import cc.flyflow.inner.api.api.core.BaseApi;
import cc.flyflow.inner.api.dto.CheckConditionMatchDto;
import cc.flyflow.outer.api.constants.FormTypeEnum;
import cc.flyflow.outer.api.dto.ProcessDto;
import cc.flyflow.outer.api.dto.flow.node.DelDataNode;
import cc.flyflow.outer.api.dto.flow.node.Node;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 删除数据任务处理器--java服务任务
 */
@Slf4j
public class DelDataServiceTask implements JavaDelegate {
    public static Map<String, Object> handleDynamicConfigData(String tenantId, List<FormItemVO> formItemVOList,
                                                              Map<String, Object> paramMap, List<FormItemVO.DynamicFormConfig> dynamicFormConfig1) {

        Map<String, Object> valueMap = new HashMap<>();

        //处理条件是否匹配
        for (FormItemVO.DynamicFormConfig formConfig : dynamicFormConfig1) {
            if (formConfig.getCondition() == null || CollUtil.isEmpty(formConfig.getCondition().getConditionList())) {
                continue;
            }
            cc.flyflow.inner.api.dto.CheckConditionMatchDto conditionMatchDto = new CheckConditionMatchDto();
            conditionMatchDto.setNode(formConfig.getCondition());

            conditionMatchDto.setParamMap(paramMap);

            BaseApi service = SpringUtil.getBean(BaseApi.class);

            Boolean match = service.checkConditionMatch(conditionMatchDto, tenantId).getData();
            if (match) {
                List<FormItemVO.DynamicFormConfig.FormConfig> list = formConfig.getList();
                for (FormItemVO.DynamicFormConfig.FormConfig config : list) {

                    FormItemVO formItemVO = formItemVOList.stream().filter(w -> StrUtil.equalsAny(w.getId(), config.getFormId())).findFirst().get();
                    String type = formItemVO.getType();
                    Object defaultValue = Arrays.stream(FormTypeEnum.values()).filter(w -> StrUtil.equalsAny(w.getValue(), type)).findFirst().get().getDefaultValue();

                    valueMap.put(config.getFormId(), defaultValue);

                }
            }

        }

        return valueMap;
    }

    @Override
    public void execute(DelegateExecution execution) {

        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;
        String nodeId = entity.getActivityId();
        String flowId = entity.getProcessDefinitionKey();
        String processInstanceId = entity.getProcessInstanceId();

        String tenantId = entity.getTenantId();
        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, tenantId);
        DelDataNode delDataNode = (DelDataNode) node;


        Map<String, Object> variables = execution.getVariables();

        ProcessDto processDto = BizHttpUtil.queryProcess(flowId, tenantId).getData();
        String formItems = processDto.getFormItems();
        List<FormItemVO> formItemVOS = JsonUtil.parseArray(formItems, FormItemVO.class);


        Map<String, Object> map = handleDynamicConfigData(execution.getTenantId(), formItemVOS, variables,
                delDataNode.getDynamicFormConfig());
        log.info("删除数据的参数集合--{}:{}", execution.getId(), JsonUtil.toJSONString(map));

        execution.setVariables(map);

    }

}
