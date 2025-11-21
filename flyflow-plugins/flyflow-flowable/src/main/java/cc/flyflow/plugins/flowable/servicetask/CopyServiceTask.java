package cc.flyflow.plugins.flowable.servicetask;

import cc.flyflow.plugins.flowable.node.AssignUserStrategyFactory;
import cc.flyflow.plugins.flowable.param.ParamDataStoreFactory;
import cc.flyflow.plugins.flowable.utils.BizHttpUtil;
import cc.flyflow.plugins.flowable.utils.FlowableUtils;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.MessageTypeEnum;
import cc.flyflow.outer.api.dto.ProcessInstanceCopyDto;
import cc.flyflow.outer.api.dto.third.MessageDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Assert;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 抄送任务处理器--java服务任务
 */
@Slf4j
public class CopyServiceTask implements JavaDelegate {
    @Override
    public void execute(DelegateExecution execution) {

        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;
        String nodeId = entity.getActivityId();
        String flowId = entity.getProcessDefinitionKey();
        String processInstanceId = entity.getProcessInstanceId();

        String tenantId = execution.getTenantId();
        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, tenantId);


        log.info("CopyServiceTask抄送节点执行id：{}", execution.getId());

//发起人
        String rootUserId = FlowableUtils.getStartUserId(execution);

        if (node != null) {

            Map<String, Object> variables = execution.getVariables();

            SuperUserNode copyNode = (SuperUserNode) node;

            Integer assignedType = copyNode.getAssignedType();

            List<String> userIdList = AssignUserStrategyFactory.getUserIdList(copyNode, rootUserId,
                    variables, tenantId, assignedType, processInstanceId, flowId, nodeId);


            log.info("抄送人数量：{}", userIdList.size());
            if (CollUtil.isNotEmpty(userIdList)) {

                //存储到本地变量
                execution.setVariableLocal(FlyFlowConstant.VariableKey.COPY_USER_ID_LIST, userIdList);

                //节点唯一d
                Object nodeUniqueIdObj = execution.getVariable(FlyFlowConstant.VariableKey.NODE_UNIQUE_ID);
                Assert.notBlank(Convert.toStr(nodeUniqueIdObj));

                //发送抄送任务
                ProcessInstanceCopyDto processInstanceCopyDto = new ProcessInstanceCopyDto();
                processInstanceCopyDto.setNodeTime(new Date());
                processInstanceCopyDto.setStartUserId(rootUserId);
                processInstanceCopyDto.setFlowId(flowId);
                processInstanceCopyDto.setProcessInstanceId(execution.getProcessInstanceId());
                processInstanceCopyDto.setNodeId(nodeId);
                processInstanceCopyDto.setNodeName(node.getNodeName());
                processInstanceCopyDto.setFormData(JsonUtil.toJSONString(variables));
                processInstanceCopyDto.setUserIdList((userIdList));
                processInstanceCopyDto.setTenantId(tenantId);
                processInstanceCopyDto.setNodeUniqueId(Convert.toStr(nodeUniqueIdObj));

                Map<String, String> idMap = BizHttpUtil.saveCC(processInstanceCopyDto, tenantId);

                //发送抄送消息
                for (String s : userIdList) {

                    MessageDto messageDto = MessageDto.builder()
                            .userId(s)
                            .flowId(flowId)
                            .processInstanceId(processInstanceId)
                            .bizUniqueId(idMap.get(s))
                            .tenantId(tenantId)
                            .processTenantId(tenantId)
                            .param(JsonUtil.toJSONString(variables))

                            .type(MessageTypeEnum.COPY_TASK.getValue())
                            .readed(false).build();
                    BizHttpUtil.sendMessage(messageDto, tenantId);
                }
            }


        }


    }
}
