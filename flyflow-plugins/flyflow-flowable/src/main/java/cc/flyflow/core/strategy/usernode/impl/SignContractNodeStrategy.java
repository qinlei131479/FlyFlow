package cc.flyflow.core.strategy.usernode.impl;

import cc.flyflow.core.param.ParamDataStoreFactory;
import cc.flyflow.core.strategy.usernode.NodeStrategy;
import cc.flyflow.core.utils.BizHttpUtil;
import cc.flyflow.core.utils.FlowableUtils;
import cc.flyflow.inner.api.dto.ProcessInstanceSignContractUserRecordDto;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cc.flyflow.outer.api.constants.SealMethodEnum;
import cc.flyflow.outer.api.constants.SignResultEnum;
import cc.flyflow.outer.api.dto.flow.node.Node;
import cc.flyflow.outer.api.dto.flow.node.SignContractNode;
import cc.flyflow.outer.api.dto.flow.node.config.Nobody;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.exception.BusinessException;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.log.StaticLog;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.ASSIGNEE_LIST;

@Component("coreSignContractNodeStrategy")
@Slf4j
public class SignContractNodeStrategy implements NodeStrategy, InitializingBean {

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(NodeTypeEnum.SIGN_CONTRACT.getValue());
    }

    /**
     * 返回执行人id列表
     *
     * @param execution
     * @return
     */
    @Override
    public List<String> resolveAssignee(DelegateExecution execution) {
        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

        String executionId = execution.getId();
        //节点唯一id
        String nodeUniqueId = Convert.toStr(runtimeService.getVariableLocal(executionId, FlyFlowConstant.VariableKey.NODE_UNIQUE_ID));

        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;

        String tenantId = execution.getTenantId();


        String flowId = entity.getProcessDefinitionKey();
        String nodeId = entity.getActivityId();
        String processInstanceId = entity.getProcessInstanceId();

        ExecutionEntityImpl parent = entity.getParent();

        if (parent.isMultiInstanceRoot()) {

            Object assignee = runtimeService.getVariableLocal(parent.getId(), ASSIGNEE_LIST);


            if (assignee != null) {
                return (List<String>) assignee;
            }
        }


        //执行人集合
        List<String> userIdList = new ArrayList<>();


        //发起人
        String rootUserId = FlowableUtils.getStartUserId(execution);

        //节点数据
        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, tenantId);

//        String flowUniqueId = null;

        if (node != null) {

//            flowUniqueId = FlowableUtils.getFlowUniqueId(nodeId, flowId, processInstanceId, tenantId);

            SignContractNode signContractNode = (SignContractNode) node;

            Integer sealMethod = signContractNode.getSealMethod();


            ArrayList<ProcessInstanceSignContractUserRecordDto> processInstanceSignContractUserRecordDtoList = new ArrayList<>();

            List<SignContractNode.FreeConfig> configList = new ArrayList<>();
            if (sealMethod == SealMethodEnum.KEYWORDS.getValue().intValue()) {
                //关键字
                List<SignContractNode.KeywordsConfig> keywordsConfigList = signContractNode.getKeywordsConfigList();
                configList.addAll(keywordsConfigList);


            }
            if (sealMethod == SealMethodEnum.COORDINATES.getValue().intValue()) {
                //坐标
                List<SignContractNode.CoordinatesConfig> coordinatesConfigList = signContractNode.getCoordinatesConfigList();
                configList.addAll(coordinatesConfigList);


            }
            if (sealMethod == SealMethodEnum.FREE.getValue().intValue()) {
                //自由
                List<SignContractNode.FreeConfig> freeConfigList = signContractNode.getFreeConfigList();
                configList.addAll(freeConfigList);


            }
            Map<String, Object> variables = execution.getVariables();


            for (SignContractNode.FreeConfig freeConfig : configList) {

                String sealType = freeConfig.getSealType();
                ProcessInstanceSignContractUserRecordDto processInstanceSignContractUserRecordDto = new ProcessInstanceSignContractUserRecordDto();
                processInstanceSignContractUserRecordDto.setFlowId(flowId);
                processInstanceSignContractUserRecordDto.setProcessInstanceId(processInstanceId);
                processInstanceSignContractUserRecordDto.setNodeId(nodeId);
                processInstanceSignContractUserRecordDto.setNodeUniqueId(nodeUniqueId);
                processInstanceSignContractUserRecordDto.setSignResult(SignResultEnum.UNSTARTED.getValue());
                processInstanceSignContractUserRecordDto.setSealType(sealType);
                processInstanceSignContractUserRecordDto.setConfig(JsonUtil.toJSONString(freeConfig));


                if (!FlyFlowConstant.SIGN_CONTRACT_PERSONAL_SEAL_KEY.equals(sealType)) {
                    //根据公章类型查询管理人
                    String userId = BizHttpUtil.querySealAdministrator(sealType, tenantId);
                    if (StrUtil.isBlank(userId)) {
                        throw new BusinessException(StrUtil.format("印章：[{}] 没有设置管理员，请联系系统管理员处理", sealType));
                    }
                    processInstanceSignContractUserRecordDto.setUserId(userId);
                    userIdList.add(userId);

                } else {
                    List<NodeUser> nodeUser = freeConfig.getUser();
                    String userId = nodeUser.get(0).getId();
                    userIdList.add(userId);

                    processInstanceSignContractUserRecordDto.setUserId(userId);

                }
                processInstanceSignContractUserRecordDtoList.add(processInstanceSignContractUserRecordDto);
            }


            //保存签署记录
            BizHttpUtil.saveSignContractUserRecordList(processInstanceSignContractUserRecordDtoList, tenantId);

        } else {
            //默认值
            StaticLog.error("设置执行人没有找到节点");
        }


        if (entity.isMultiInstanceRoot()) {
            runtimeService.setVariableLocal(executionId, ASSIGNEE_LIST, userIdList);
            StaticLog.info("执行人变量存入到私有变量中:{}----{}", executionId, JsonUtil.toJSONString(userIdList));
        }

        return userIdList;
    }


    /**
     * 查询处理人为空的配置
     *
     * @param node 节点
     * @return
     */
    @Override
    public Nobody getNobody(Node node) {
        return null;
    }


}
