package cc.flyflow.plugins.flowable.servicetask;

import cc.flyflow.plugins.flowable.param.ParamDataStoreFactory;
import cc.flyflow.plugins.flowable.servicetask.ext.ManualServiceTask;
import cc.flyflow.plugins.flowable.utils.BizHttpUtil;
import cc.flyflow.plugins.flowable.utils.FlowableUtils;
import cc.flyflow.inner.api.dto.node.GroupApproveNode;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.inner.api.dto.request.UpdateNodeApproveResultDto;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;

import java.util.List;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.APPROVE_NODE_RESULT;

/**
 * 分组审批每个用户任务后面的任务处理器--java服务任务
 *
 * @author: xiaoge
 */
@Slf4j
public class GroupApproveUserTaskServiceTask extends ManualServiceTask {


    /**
     * 执行 业务
     *
     * @param execution  执行对象
     * @param mainNodeId  业务节点id
     * @param activityId 当前节点id
     */
    @Override
    public void executeTask(DelegateExecution execution, String mainNodeId, String activityId) {
        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);


        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;
        String flowId = entity.getProcessDefinitionKey();
        String processInstanceId = entity.getProcessInstanceId();

        String uIndex = FlowableUtils.getValueFromExtension(execution.getCurrentFlowElement(), FlyFlowConstant.VariableKey.GROUP_APPROVAL_USER_INDEX, null);
        Integer result = execution.getVariable(CharSequenceUtil.format("{}_{}_{}", mainNodeId, APPROVE_NODE_RESULT, uIndex), Integer.class);

        if (result != null) {
            String mainNodeUniqueId = (String) runtimeService.getVariableLocal(execution.getId(), FlyFlowConstant.VariableKey.MAIN_NODE_UNIQUE_ID);



            GroupApproveNode approveNode = (GroupApproveNode) ParamDataStoreFactory.getInstance().getNode(flowId, mainNodeId, execution.getTenantId());

            List<SuperUserNode> groupUserList = approveNode.getGroupUserList();
            SuperUserNode superUserNode = groupUserList.get(Convert.toInt(uIndex));
            //每个节点的审批结果
            UpdateNodeApproveResultDto approveResultDto = new UpdateNodeApproveResultDto();
            approveResultDto.setProcessInstanceId(processInstanceId);
            approveResultDto.setMainNodeId(mainNodeId);
            approveResultDto.setNodeId(superUserNode.getId());
            approveResultDto.setMainNodeUniqueId(mainNodeUniqueId);
            approveResultDto.setApproveResult(result);
            BizHttpUtil.updateNodeApproveResult(approveResultDto, execution.getTenantId());
        }




    }

    /**
     * 是否运行跳回
     *
     * @param execution  执行对象
     * @param mainNodeId  业务节点id
     * @param activityId 当前节点id
     */
    @Override
    public boolean allowJumBack(DelegateExecution execution, String mainNodeId, String activityId) {
        return false;
    }
}
