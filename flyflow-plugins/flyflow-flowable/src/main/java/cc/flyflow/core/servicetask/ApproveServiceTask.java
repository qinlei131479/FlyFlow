package cc.flyflow.core.servicetask;

import cc.flyflow.core.param.ParamDataStoreFactory;
import cc.flyflow.core.servicetask.ext.ManualServiceTask;
import cc.flyflow.core.utils.BizHttpUtil;
import cc.flyflow.core.utils.FlowableUtils;
import cc.flyflow.outer.api.constants.ApproveResultEnum;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.ProcessDto;
import cc.flyflow.outer.api.dto.flow.node.ApproveNode;
import cc.flyflow.outer.api.dto.flow.node.Node;
import cc.flyflow.outer.api.dto.flow.node.config.Refuse;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.dto.form.SelectValue;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.ServiceTask;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;

import java.util.List;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.*;

/**
 * 审批任务处理器--java服务任务
 */
@Slf4j
public class ApproveServiceTask extends ManualServiceTask {
    @Override
    public void execute(DelegateExecution execution) {

        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;
        String nodeIdAtServiceTask = entity.getActivityId();
        String flowId = entity.getProcessDefinitionKey();
        String processInstanceId = entity.getProcessInstanceId();

        ServiceTask currentFlowElement = (ServiceTask) entity.getCurrentFlowElement();


        String nodeId = FlowableUtils.getNodeIdFromExtension(currentFlowElement);

        boolean isStartNode = StrUtil.startWith(nodeId, START_NODE);

        Integer result = execution.getVariable(StrUtil.format("{}_{}", nodeId, APPROVE_NODE_RESULT), Integer.class);

        //审批通过自动跳转节点
        String autoJumpBackNodeId = execution.getVariable(StrUtil.format(REJECT_PASS_AUTO_BACK_KEY,
                nodeId), String.class);

        log.info("审批服务任务 结果:{}  {} {} 自动跳到节点：{}", flowId, nodeIdAtServiceTask, result, autoJumpBackNodeId);

        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

        //删除自动跳回节点
        runtimeService.removeVariable(processInstanceId, StrUtil.format(REJECT_PASS_AUTO_BACK_KEY, nodeId));
        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, execution.getTenantId());


        //判断整体流程是通过还是拒绝
        if (result != null) {
            execution.setVariable(StrUtil.format("{}_{}", flowId, APPROVE_RESULT),
                    result);

            //判断是否有审批结果回传表单
            if (node instanceof ApproveNode) {

                ApproveNode approveNode = (ApproveNode) node;
                String backFormOfApproveResultConfig = approveNode.getBackFormOfApproveResultConfig();
                if (StrUtil.isNotBlank(backFormOfApproveResultConfig)) {

                    //查询表单
                    ProcessDto processDto = BizHttpUtil.queryProcess(flowId, execution.getTenantId()).getData();
                    String formItems = processDto.getFormItems();
                    List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItems, FormItemVO.class);
                    FormItemVO formItemVO = formItemVOList.stream().filter(w -> StrUtil.equals(w.getId(), backFormOfApproveResultConfig)).findFirst().orElse(null);

                    if (formItemVO != null) {
                        //查询选项
                        Object options = formItemVO.getProps().getOptions();
                        List<SelectValue> selectValueList = JsonUtil.parseArray(JsonUtil.toJSONString(options), SelectValue.class);
                        SelectValue selectValueOfOption = selectValueList.stream().filter(w -> StrUtil.equals(w.getKey(), String.valueOf(result))).findFirst().orElse(null);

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

        if (isStartNode || (result != null && result == ApproveResultEnum.PASS.getValue().intValue())) {
            //审批通过

            if (StrUtil.isNotBlank(autoJumpBackNodeId)) {

                runtimeService.setVariable(execution.getId(), StrUtil.format(NODE_JUMP_KEY, autoJumpBackNodeId), nodeId);

                runtimeService.createChangeActivityStateBuilder()
                        .processInstanceId(processInstanceId)
                        .moveActivityIdTo(nodeIdAtServiceTask, autoJumpBackNodeId)
                        .changeState();
            }


        }
        if (result != null && result == ApproveResultEnum.REFUSE.getValue().intValue()) {
            //跳转
            String targetKey = FlyFlowConstant.VariableKey.END_NODE_ID;

            if (node instanceof ApproveNode) {

                ApproveNode approveNode = (ApproveNode) node;

                Refuse refuse = approveNode.getRefuse();
                if (refuse != null) {
                    String handler = refuse.getHandler();
                    if (StrUtil.equals(handler, FlyFlowConstant.UserTaskRefuseHandler.TO_NODE)) {
                        targetKey = refuse.getNodeId();
                    }
                }
                if (StrUtil.equals(targetKey, START_NODE)) {
                    targetKey = StrUtil.format("{}_user_task", targetKey);
                    runtimeService.setVariable(execution.getId(),
                            FlyFlowConstant.VariableKey.REJECT_TO_STARTER_NODE, true);
                }


                if (!StrUtil.equals(END_NODE_ID, targetKey)) {
                    //不是结束节点的时候 再添加变量
                    runtimeService.setVariable(execution.getId(), StrUtil.format(NODE_JUMP_KEY, targetKey), nodeId);
                    //设置自动跳回节点
                    if (refuse.getJumpBack() != null && refuse.getJumpBack()) {
                        runtimeService.setVariable(execution.getId(), StrUtil.format(REJECT_PASS_AUTO_BACK_KEY, targetKey), nodeId);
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


        boolean isStartNode = StrUtil.startWith(bizNodeId, START_NODE);

        Integer result = execution.getVariable(StrUtil.format("{}_{}", bizNodeId, APPROVE_NODE_RESULT), Integer.class);


        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, bizNodeId, execution.getTenantId());


        //判断整体流程是通过还是拒绝
        if (result != null) {
            execution.setVariable(StrUtil.format("{}_{}", flowId, APPROVE_RESULT),
                    result);

            //判断是否有审批结果回传表单
            if (node instanceof ApproveNode) {

                ApproveNode approveNode = (ApproveNode) node;
                String backFormOfApproveResultConfig = approveNode.getBackFormOfApproveResultConfig();
                if (StrUtil.isNotBlank(backFormOfApproveResultConfig)) {

                    //查询表单
                    ProcessDto processDto = BizHttpUtil.queryProcess(flowId, execution.getTenantId()).getData();
                    String formItems = processDto.getFormItems();
                    List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItems, FormItemVO.class);
                    FormItemVO formItemVO = formItemVOList.stream().filter(w -> StrUtil.equals(w.getId(), backFormOfApproveResultConfig)).findFirst().orElse(null);

                    if (formItemVO != null) {
                        //查询选项
                        Object options = formItemVO.getProps().getOptions();
                        List<SelectValue> selectValueList = JsonUtil.parseArray(JsonUtil.toJSONString(options), SelectValue.class);
                        SelectValue selectValueOfOption = selectValueList.stream().filter(w -> StrUtil.equals(w.getKey(), String.valueOf(result))).findFirst().orElse(null);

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
                    if (StrUtil.equals(handler, FlyFlowConstant.UserTaskRefuseHandler.TO_NODE)) {
                        targetKey = refuse.getNodeId();
                    }
                }
                if (StrUtil.equals(targetKey, START_NODE)) {
                    targetKey = StrUtil.format("{}_user_task", targetKey);
                    runtimeService.setVariable(execution.getId(),
                            FlyFlowConstant.VariableKey.REJECT_TO_STARTER_NODE, true);
                }


                if (!StrUtil.equals(END_NODE_ID, targetKey)) {
                    //不是结束节点的时候 再添加变量
                    runtimeService.setVariable(execution.getId(), StrUtil.format(NODE_JUMP_KEY, targetKey), bizNodeId);
                    //设置自动跳回节点
                    if (refuse.getJumpBack() != null && refuse.getJumpBack()) {
                        runtimeService.setVariable(execution.getId(), StrUtil.format(REJECT_PASS_AUTO_BACK_KEY, targetKey), bizNodeId);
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

        boolean isStartNode = StrUtil.startWith(bizNodeId, START_NODE);
        Integer result = execution.getVariable(StrUtil.format("{}_{}", bizNodeId, APPROVE_NODE_RESULT), Integer.class);
        if (isStartNode || (result != null && result == ApproveResultEnum.PASS.getValue().intValue())) {
            return true;
        }
        return false;
    }
}
