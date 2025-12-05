package cc.flyflow.plugins.flowable.servicetask;

import cc.flyflow.inner.api.dto.node.ApproveNode;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.config.Refuse;
import cc.flyflow.inner.api.dto.request.UpdateNodeApproveResultDto;
import cc.flyflow.outer.api.constants.ApproveResultEnum;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cc.flyflow.outer.api.dto.ProcessDto;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.dto.form.SelectValue;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.plugins.flowable.param.ParamDataStoreFactory;
import cc.flyflow.plugins.flowable.servicetask.ext.ManualServiceTask;
import cc.flyflow.plugins.flowable.utils.BizHttpUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;

import java.util.List;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.*;

/**
 * 审批任务处理器--java服务任务
 * @author: xiaoge
 */
@Slf4j
public class ApproveServiceTask extends ManualServiceTask {




    /**
     * 执行 业务
     *
     * @param execution  执行对象
     * @param mainNodeId  业务节点id
     * @param activityId 当前节点id
     */
    @Override
    public void executeTask(DelegateExecution execution, String mainNodeId, String activityId) {


        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;
        String nodeIdAtServiceTask = entity.getActivityId();
        String flowId = entity.getProcessDefinitionKey();
        String processInstanceId = entity.getProcessInstanceId();


        Integer result = execution.getVariable(CharSequenceUtil.format("{}_{}", mainNodeId, APPROVE_NODE_RESULT), Integer.class);


        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, mainNodeId, execution.getTenantId());


        //判断整体流程是通过还是拒绝
        if (result != null) {
            execution.setVariable(CharSequenceUtil.format("{}_{}", flowId, APPROVE_RESULT),
                    result);
            String mainNodeUniqueId = (String) runtimeService.getVariableLocal(execution.getId(), FlyFlowConstant.VariableKey.MAIN_NODE_UNIQUE_ID);

            //每个节点的审批结果
            UpdateNodeApproveResultDto approveResultDto = new UpdateNodeApproveResultDto();
            approveResultDto.setProcessInstanceId(processInstanceId);
            approveResultDto.setMainNodeId(mainNodeId);
            approveResultDto.setNodeId(StrUtil.format(NodeTypeEnum.APPROVAL.getCoreNodeIdFormat(),mainNodeId));
            approveResultDto.setMainNodeUniqueId(mainNodeUniqueId);
            approveResultDto.setApproveResult(result);
            BizHttpUtil.updateNodeApproveResult(approveResultDto, execution.getTenantId());


            //判断是否有审批结果回传表单
            if (node instanceof ApproveNode approveNode) {
                String backFormOfApproveResultConfig = approveNode.getBackFormOfApproveResultConfig();
                if (CharSequenceUtil.isNotBlank(backFormOfApproveResultConfig)) {

                    //查询表单
                    ProcessDto processDto = BizHttpUtil.queryProcess(flowId, execution.getTenantId()).getData();
                    List<FormItemVO> formItemVOList = processDto.getFormItems();
                    FormItemVO formItemVO = formItemVOList.stream().filter(w -> CharSequenceUtil.equals(w.getId(), backFormOfApproveResultConfig)).findFirst().orElse(null);

                    if (formItemVO != null) {
                        //查询选项
                        Object options = formItemVO.getProps().getOptions();
                        List<SelectValue> selectValueList = JsonUtil.parseArray(JsonUtil.toJSONString(options), SelectValue.class);
                        SelectValue selectValueOfOption = selectValueList.stream().filter(w -> CharSequenceUtil.equals(w.getKey(), String.valueOf(result))).findFirst().orElse(null);

                        if (selectValueOfOption != null) {
                            SelectValue selectValue = new SelectValue();
                            selectValue.setKey(String.valueOf(result));
                            selectValue.setValue(selectValueOfOption.getValue());

                            runtimeService.setVariable(processInstanceId, backFormOfApproveResultConfig,
                                    CollUtil.newArrayList(selectValue));

                        }

                    }

                }
            }
        }


        if (result != null && result == ApproveResultEnum.REFUSE.getValue().intValue()) {
            //跳转
            String targetKey = FlyFlowConstant.VariableKey.END_NODE_ID;

            if (node instanceof ApproveNode approveNode) {


                Refuse refuse = approveNode.getRefuse();
                if (refuse != null) {
                    String handler = refuse.getHandler();
                    if (CharSequenceUtil.equals(handler, FlyFlowConstant.UserTaskRefuseHandler.TO_NODE)) {
                        targetKey = refuse.getNodeId();
                    }
                }
                //发起人节点
                if (CharSequenceUtil.equals(targetKey, START_NODE)) {
                    runtimeService.setVariable(execution.getId(),
                            FlyFlowConstant.VariableKey.REJECT_TO_STARTER_NODE, true);
                }


                if (!CharSequenceUtil.equals(END_NODE_ID, targetKey)) {
                    //不是结束节点的时候 再添加变量
                    runtimeService.setVariable(execution.getId(), CharSequenceUtil.format(NODE_JUMP_KEY, targetKey), mainNodeId);
                    //设置自动跳回节点
                    assert refuse != null;
                    if (refuse.getJumpBack() != null && refuse.getJumpBack()) {
                        runtimeService.setVariable(execution.getId(), CharSequenceUtil.format(REJECT_PASS_AUTO_BACK_KEY, targetKey), mainNodeId);
                    }


                }

                runtimeService.createChangeActivityStateBuilder()
                        .processInstanceId(processInstanceId)
                        .moveActivityIdTo(nodeIdAtServiceTask, targetKey)
                        .changeState();

            }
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

        boolean isStartNode = CharSequenceUtil.startWith(mainNodeId, START_NODE);
        Integer result = execution.getVariable(CharSequenceUtil.format("{}_{}", mainNodeId, APPROVE_NODE_RESULT), Integer.class);
        return  (isStartNode || (result != null && result == ApproveResultEnum.PASS.getValue().intValue()));
    }
}
