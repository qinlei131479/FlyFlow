package cc.flyflow.flowable.servicetask;

import cc.flyflow.flowable.param.ParamDataStoreFactory;
import cc.flyflow.flowable.servicetask.ext.ManualServiceTask;
import cc.flyflow.flowable.utils.BizHttpUtil;
import cc.flyflow.inner.api.dto.node.GroupApproveNode;
import cc.flyflow.inner.api.dto.node.config.Refuse;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.outer.api.constants.ApproveResultEnum;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.ProcessDto;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.dto.form.SelectValue;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;

import java.util.List;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.*;

/**
 * 分组审批任务处理器--java服务任务
 *
 * @author xiaoge
 */
@Slf4j
public class GroupApproveServiceTask extends ManualServiceTask {


    private final String strTemplate = "{}_{}";

    /**
     * 执行 业务
     *
     * @param execution  执行对象
     * @param bizNodeId  业务节点id
     * @param activityId 当前节点id
     */
    @Override
    public void executeTask(DelegateExecution execution, String bizNodeId, String activityId) {


        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;
        String nodeIdAtServiceTask = entity.getActivityId();
        String flowId = entity.getProcessDefinitionKey();
        String processInstanceId = entity.getProcessInstanceId();


        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

        GroupApproveNode approveNode = (GroupApproveNode) ParamDataStoreFactory.getInstance().getNode(flowId, bizNodeId, execution.getTenantId());

        List<SuperUserNode> groupUserList = approveNode.getGroupUserList();

        //多个节点的审批结果汇总
        List<Integer> resultList = new java.util.ArrayList<>();

        int uIndex = 0;
        for (SuperUserNode superUserNode : groupUserList) {


            Integer result = execution.getVariable(CharSequenceUtil.format("{}_{}_{}", bizNodeId, APPROVE_NODE_RESULT, uIndex), Integer.class);
            if (result != null) {
                uIndex++;
                resultList.add(result);
            }


        }

        //判断是否是否审批通过
        Integer approvePassNum = approveNode.getApprovePassNum();
        long passNum = resultList.stream().filter(w -> w == ApproveResultEnum.PASS.getValue().intValue()).count();
        int result = passNum >= approvePassNum ? ApproveResultEnum.PASS.getValue() : ApproveResultEnum.REFUSE.getValue();
        //节点的审批结果
        ((ExecutionEntityImpl) execution).setVariable(CharSequenceUtil.format(strTemplate, bizNodeId, APPROVE_NODE_RESULT), result);
        //判断整体流程是通过还是拒绝
        {
            execution.setVariable(CharSequenceUtil.format(strTemplate, flowId, APPROVE_RESULT),
                    result);

            //判断是否有审批结果回传表单
            {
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


        if (result == ApproveResultEnum.REFUSE.getValue().intValue()) {
            //跳转
            String targetKey = FlyFlowConstant.VariableKey.END_NODE_ID;

            {


                Refuse refuse = approveNode.getRefuse();
                if (refuse != null) {
                    String handler = refuse.getHandler();
                    if (CharSequenceUtil.equals(handler, FlyFlowConstant.UserTaskRefuseHandler.TO_NODE)) {
                        targetKey = refuse.getNodeId();
                    }
                }
                //发起人节点
                if (CharSequenceUtil.equals(targetKey, START_NODE)) {
                    targetKey = CharSequenceUtil.format("{}_user_task", targetKey);
                    runtimeService.setVariable(execution.getId(),
                            FlyFlowConstant.VariableKey.REJECT_TO_STARTER_NODE, true);
                }


                if (!CharSequenceUtil.equals(END_NODE_ID, targetKey)) {
                    //不是结束节点的时候 再添加变量
                    runtimeService.setVariable(execution.getId(), CharSequenceUtil.format(NODE_JUMP_KEY, targetKey), bizNodeId);
                    //设置自动跳回节点
                    assert refuse != null;
                    if (refuse.getJumpBack() != null && refuse.getJumpBack()) {
                        runtimeService.setVariable(execution.getId(), CharSequenceUtil.format(REJECT_PASS_AUTO_BACK_KEY, targetKey), bizNodeId);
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
     * @param bizNodeId  业务节点id
     * @param activityId 当前节点id
     */
    @Override
    public boolean allowJumBack(DelegateExecution execution, String bizNodeId, String activityId) {

        Integer result = execution.getVariable(CharSequenceUtil.format(strTemplate, bizNodeId, APPROVE_NODE_RESULT), Integer.class);
        return (result != null && result == ApproveResultEnum.PASS.getValue().intValue());
    }
}
