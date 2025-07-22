package cc.flyflow.core.node;

import cc.flyflow.common.constants.ApproveResultEnum;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.NodeTypeEnum;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.SignContractNode;
import cc.flyflow.common.dto.flow.node.SubProcessNode;
import cc.flyflow.common.dto.flow.node.parent.SuperUserRootNode;
import cc.flyflow.common.dto.third.UserPropertyDto;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.TenantUtil;
import cc.flyflow.core.param.ParamDataStoreFactory;
import cc.flyflow.core.strategy.usernode.NodeStrategyFactory;
import cc.flyflow.core.utils.BizHttpUtil;
import cc.flyflow.core.utils.FlowableUtils;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.UserTask;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static cc.flyflow.common.constants.FlyFlowConstant.VariableKey.APPROVE_NODE_RESULT;
import static cc.flyflow.common.constants.FlyFlowConstant.VariableKey.APPROVE_RESULT;

/**
 * 多实例任务处理
 */
@Component("multiInstanceHandler")
@Slf4j
public class MultiInstanceHandler {

    /**
     * 处理投票节点的人员
     *
     * @param execution
     * @return
     */
    public List<String> resolveVoteAssignee(DelegateExecution execution) {
        return NodeStrategyFactory.getStrategy(NodeTypeEnum.VOTE.getValue()).resolveAssignee(execution);


    }

    /**
     * 处理办理节点的人员
     *
     * @param execution
     * @return
     */
    public List<String> resolveHandleAssignee(DelegateExecution execution) {
        return NodeStrategyFactory.getStrategy(NodeTypeEnum.HANDLE.getValue()).resolveAssignee(execution);


    }

    /**
     * 处理跨租户办理的办理人
     *
     * @param crossTenantId
     * @param execution
     * @return
     */
    public List<String> resolveCrossTenantHandleAssignee(String crossTenantId, DelegateExecution execution) {
        return NodeStrategyFactory.getStrategy(NodeTypeEnum.CROSS_TENANT_HANDLE.getValue()).resolveAssignee(execution);


    }

    /**
     * 审批人节点
     * 处理执行人
     *
     * @param execution
     * @return 审批人的id列表 记得去重
     */
    public List<String> resolveAssignee(DelegateExecution execution) {

        String tenantId = execution.getTenantId();


        return TenantUtil.setAndReverse(tenantId, () -> {
            return NodeStrategyFactory.getStrategy(NodeTypeEnum.APPROVAL.getValue()).resolveAssignee(execution);

        });


    }

    /**
     * 跨租户审批人处理
     *
     * @param execution
     * @return
     */
    public List<String> resolveCrossTenantAssignee(String tenantId, DelegateExecution execution) {
        List<String> list = NodeStrategyFactory.getStrategy(NodeTypeEnum.CROSS_TENANT_APPROVAL.getValue()).resolveAssignee(execution);
        return list;

    }


    /**
     * 处理子流程
     *
     * @param execution
     * @return
     */
    public List resolveCallActivity(DelegateExecution execution, String nodeId) {
        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;

        String flowId = entity.getProcessDefinitionKey();

        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, execution.getTenantId());

        SubProcessNode subProcessNode = (SubProcessNode) node;

        Integer multipleMode = subProcessNode.getMultipleMode();


        //数字表单

        if (FlyFlowConstant.SubProcessMultipleMode.FORM_NUMBER == multipleMode.intValue()) {
            Object variable = execution.getVariable(subProcessNode.getMultipleModeValue().toString());
            if (variable == null) {
                return new ArrayList<>();
            }

            int num = Convert.toInt(variable);
            List<String> list = new ArrayList<>();

            for (int k = 0; k < num; k++) {
                list.add("");
            }
            return list;
        }
        //多表单
        if (FlyFlowConstant.SubProcessMultipleMode.FORM_MULTIPLE == multipleMode.intValue()) {

            Object variable = execution.getVariable(subProcessNode.getMultipleModeValue().toString());
            if (variable == null) {
                return new ArrayList<>();
            }
            List<?> list = JsonUtil.toList(
                    variable);

            return list;
        }
        //角色
        if (FlyFlowConstant.SubProcessMultipleMode.ROLE == multipleMode.intValue()) {

            Object multipleModeValue = subProcessNode.getMultipleModeValue();
            List<NodeUser> nodeUserList = JsonUtil.parseArray(JsonUtil.toJSONString(multipleModeValue), NodeUser.class);
            List<String> roleIdList = nodeUserList.stream().map(NodeUser::getId).collect(Collectors.toList());

            List<UserPropertyDto> userPropertyDtoList = BizHttpUtil.queryUserPropertyListByRoleIdList(roleIdList,
                    execution.getTenantId()).getData();

            List<NodeUser> nodeUserRoleList = new ArrayList<>();

            for (String roleId : roleIdList) {
                List<UserPropertyDto> dtoList = userPropertyDtoList.stream().filter(w -> StrUtil.equals(w.getRoleId(), roleId)).collect(Collectors.toList());
                for (UserPropertyDto userPropertyDto : dtoList) {
                    String userId = userPropertyDto.getUserId();
                    boolean anyMatch = nodeUserRoleList.stream().anyMatch(w -> StrUtil.equals(w.getId(), userId));
                    if (anyMatch) {
                        continue;
                    }

                    NodeUser nodeUser =
                            NodeUser.builder().id(userId).name(userPropertyDto.getUserName()).type(NodeUserTypeEnum.USER.getValue()).containChildrenDept(false).build();
                    nodeUserRoleList.add(nodeUser);
                }
            }

            List list = new ArrayList();
            for (NodeUser nodeUser : nodeUserRoleList) {
                list.add(BeanUtil.beanToMap(nodeUser));
            }
            return list;
        }
        return new ArrayList();

    }

    /**
     * 处理发起人用户任务
     * 默认情况下自动完成
     *
     * @param execution
     * @return
     */
    @Deprecated
    public List<String> resolveStarAssignee(DelegateExecution execution) {

        return resolveRootNodeAssignee(execution);

    }

    /**
     * 发起人执行人
     *
     * @param execution
     * @return
     */
    public List<String> resolveRootNodeAssignee(DelegateExecution execution) {

        return NodeStrategyFactory.getStrategy(NodeTypeEnum.ROOT.getValue()).resolveAssignee(execution);

    }

    /**
     * 处理发抢单人用户任务
     * 默认情况下自动完成
     *
     * @param execution
     * @return
     */
    public List<String> resolveClaimAssignee(DelegateExecution execution) {


        return NodeStrategyFactory.getStrategy(NodeTypeEnum.CLAIM.getValue()).resolveAssignee(execution);


    }


    /**
     * 会签或者或签完成条件检查
     *
     * @param execution
     */
    public boolean completionCondition(DelegateExecution execution) {


        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;


        log.info("开始检查会签或者或签完成条件检查 {}是否是多实例根节点:{}", entity.getId(), entity.isMultiInstanceRoot());


        String flowId = entity.getProcessDefinitionKey();

        UserTask flowNode = (UserTask) FlowableUtils.getFlowNode(execution.getProcessInstanceId(), entity.getActivityId());
        String nodeId = FlowableUtils.getNodeIdFromExtension(flowNode);


        log.info("execution tenantId:{}", execution.getTenantId());
        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, execution.getTenantId());
        SuperUserRootNode superUserRootNode = (SuperUserRootNode) node;
        Integer multipleMode = superUserRootNode.getMultipleMode();
        BigDecimal completeRate = superUserRootNode.getCompleteRate();

        Boolean completeType = superUserRootNode.getCompleteType();

        Integer completeNum = superUserRootNode.getCompleteNum();


        //实例总数
        int nrOfInstances = (int) execution.getVariableLocal(FlyFlowConstant.FlowableVariable.NR_OF_INSTANCES);
        //完成的实例数
        int nrOfCompletedInstances = (int) execution.getVariableLocal(FlyFlowConstant.FlowableVariable.NR_OF_COMPLETED_INSTANCES);


        //完成比例
        BigDecimal modePercentage = BigDecimal.valueOf(100);
        if (completeRate != null) {
            modePercentage = completeRate;
        }
        log.info("当前节点完成实例数：{}  总实例数:{} 需要完成比例:{}", nrOfCompletedInstances, nrOfInstances, modePercentage);


        int okNum = 0;
        int failNum = 0;
        List<? extends DelegateExecution> executionList = execution.getExecutions();


        for (DelegateExecution delegateExecution : executionList) {
            Boolean variableLocal = delegateExecution.getVariableLocal(APPROVE_RESULT, Boolean.class);
            if (variableLocal != null && variableLocal) {
                okNum++;
            }
            if (variableLocal != null && !variableLocal) {
                failNum++;
            }
        }

        log.debug("okNum:{} failNum:{}", okNum, failNum);


        if (
                multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ONE
        ) {
            //或签
            if (okNum > 0) {
                entity.setVariable(StrUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                        ApproveResultEnum.PASS.getValue());

                return true;
            }

            if (completeType) {
                //按比例
                if (Convert.toBigDecimal(failNum * 100).compareTo(Convert.toBigDecimal(nrOfInstances).multiply(modePercentage)) >= 0) {
                    entity.setVariable(StrUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                            ApproveResultEnum.REFUSE.getValue());
                    return true;
                }
            } else {
                //按数量
                if (failNum >= completeNum) {
                    entity.setVariable(StrUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                            ApproveResultEnum.REFUSE.getValue());
                    return true;
                }


            }

            if (nrOfCompletedInstances == nrOfInstances) {
                //未满足条件
                entity.setVariable(StrUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                        ApproveResultEnum.REFUSE.getValue());

                return true;
            }

            return false;
        }
        if (
                multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ALL_SORT
        ) {
            //顺签
            if (failNum > 0) {
                entity.setVariable(StrUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                        ApproveResultEnum.REFUSE.getValue());

                return true;
            }
            if (nrOfCompletedInstances == nrOfInstances) {
                entity.setVariable(StrUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                        ApproveResultEnum.PASS.getValue());

                return true;
            }

            return false;
        }


        if (
                multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ALL_SAME

        ) {
            //会签
            if (failNum > 0) {
                //有拒绝的
                entity.setVariable(StrUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                        ApproveResultEnum.REFUSE.getValue());
                return true;
            }
            //会签
            if (completeType) {
                //按比例


                if (Convert.toBigDecimal(okNum * 100).compareTo(Convert.toBigDecimal(nrOfInstances).multiply(modePercentage)) >= 0) {
                    entity.setVariable(StrUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                            ApproveResultEnum.PASS.getValue());
                    return true;
                }
            } else {
                //按数量

                if (okNum >= completeNum) {
                    entity.setVariable(StrUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                            ApproveResultEnum.PASS.getValue());
                    return true;
                }
            }
            if (nrOfCompletedInstances == nrOfInstances) {
                //未满足条件
                entity.setVariable(StrUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                        ApproveResultEnum.REFUSE.getValue());


                return true;
            }


            return false;

        }


        if (multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_PART_SAME) {
            //并签
            if (completeType) {
                //按比例


                if (Convert.toBigDecimal(okNum * 100).compareTo(Convert.toBigDecimal(nrOfInstances).multiply(modePercentage)) >= 0) {
                    entity.setVariable(StrUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                            ApproveResultEnum.PASS.getValue());
                    return true;
                }
                //判断 如果后面不可能达到设置的标准 就结束了
                if (Convert.toBigDecimal((nrOfInstances - nrOfCompletedInstances + okNum) * 100).compareTo(Convert.toBigDecimal(nrOfInstances).multiply(modePercentage)) < 0) {

                    entity.setVariable(StrUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                            ApproveResultEnum.REFUSE.getValue());

                    return true;
                }
            } else {
                //按数量

                if (okNum >= completeNum) {
                    entity.setVariable(StrUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                            ApproveResultEnum.PASS.getValue());
                    return true;
                }

                //剩余数量不可能达到设置的标准了
                //比如一共100个人审批 设置54个人审批通过即可，现在审批了50个人了 只有3个人通过 其他拒绝  那加上后面的50个人也不可能达到标准了 就直接结束吧
                if (nrOfInstances - nrOfCompletedInstances + okNum < completeNum) {
                    entity.setVariable(StrUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                            ApproveResultEnum.REFUSE.getValue());

                    return true;
                }
            }
            if (nrOfCompletedInstances == nrOfInstances) {
                //未满足条件
                entity.setVariable(StrUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                        ApproveResultEnum.REFUSE.getValue());


                return true;
            }


            return false;

        }


        return false;
    }

    /**
     * 经办节点完成条件检查
     *
     * @param execution
     * @return
     */
    public boolean completionConditionOfHandle(DelegateExecution execution) {


        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;


        String flowId = entity.getProcessDefinitionKey();

        UserTask flowNode = (UserTask) FlowableUtils.getFlowNode(execution.getProcessInstanceId(), entity.getActivityId());
        String nodeId = FlowableUtils.getNodeIdFromExtension(flowNode);


        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, execution.getTenantId());
        SuperUserRootNode superUserRootNode = (SuperUserRootNode) node;
        Integer multipleMode = superUserRootNode.getMultipleMode();
        BigDecimal completeRate = superUserRootNode.getCompleteRate();
        Boolean completeType = superUserRootNode.getCompleteType();
        Integer completeNum = superUserRootNode.getCompleteNum();

        //实例总数
        int nrOfInstances = (int) execution.getVariableLocal(FlyFlowConstant.FlowableVariable.NR_OF_INSTANCES);
        //完成的实例数
        int nrOfCompletedInstances = (int) execution.getVariableLocal(FlyFlowConstant.FlowableVariable.NR_OF_COMPLETED_INSTANCES);


        //完成比例
        BigDecimal modePercentage = BigDecimal.valueOf(100);
        if (completeRate != null) {
            modePercentage = completeRate;
        }
        log.info("当前节点完成实例数：{}  总实例数:{} 需要完成比例:{}", nrOfCompletedInstances, nrOfInstances, modePercentage);


        if (multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ONE) {
            //或签
            if (nrOfCompletedInstances > 0) {


                return true;
            }

            return false;
        }
        if (
                multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ALL_SORT
        ) {
            //顺签

            if (nrOfCompletedInstances == nrOfInstances) {


                return true;
            }

            return false;
        }


        if (
                multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ALL_SAME

        ) {

            if (completeType) {
                //按比例
                if (Convert.toBigDecimal(nrOfCompletedInstances * 100).compareTo(Convert.toBigDecimal(nrOfInstances).multiply(modePercentage)) >= 0) {

                    return true;
                }
            } else {
                if (nrOfCompletedInstances >= completeNum) {
                    return true;
                }
            }
            if (nrOfCompletedInstances == nrOfInstances) {
                //未满足条件


                return true;
            }


            return false;

        }


        return false;
    }

    /**
     * 投票节点完成条件
     *
     * @param execution
     * @return
     */
    public boolean completionConditionOfVote(DelegateExecution execution) {


        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;


        String flowId = entity.getProcessDefinitionKey();

        UserTask flowNode = (UserTask) FlowableUtils.getFlowNode(execution.getProcessInstanceId(), entity.getActivityId());
        String nodeId = FlowableUtils.getNodeIdFromExtension(flowNode);


        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, execution.getTenantId());
        SuperUserRootNode superUserRootNode = (SuperUserRootNode) node;
        BigDecimal completeRate = superUserRootNode.getCompleteRate();


        //实例总数
        int nrOfInstances = (int) execution.getVariableLocal(FlyFlowConstant.FlowableVariable.NR_OF_INSTANCES);
        //完成的实例数
        int nrOfCompletedInstances = (int) execution.getVariableLocal(FlyFlowConstant.FlowableVariable.NR_OF_COMPLETED_INSTANCES);
        if (nrOfCompletedInstances == nrOfInstances) {
            //未满足条件


            return true;
        }


        //完成比例
        BigDecimal modePercentage = BigDecimal.valueOf(100);
        if (completeRate != null) {
            modePercentage = completeRate;
        }
        log.info("当前节点完成实例数：{}  总实例数:{} 需要完成比例:{}", nrOfCompletedInstances, nrOfInstances, modePercentage);


        //会签
        if (Convert.toBigDecimal(nrOfCompletedInstances * 100).compareTo(Convert.toBigDecimal(nrOfInstances).multiply(modePercentage)) >= 0) {

            return true;
        } else {
            //如果剩余的数量不可能达到比例 也结束了
            if (Convert.toBigDecimal((nrOfInstances - nrOfCompletedInstances + nrOfCompletedInstances) * 100).compareTo(Convert.toBigDecimal(nrOfInstances).multiply(modePercentage)) < 0) {


                return true;
            }


        }


        return false;
    }

    /**
     * 抢单完成条件检查
     *
     * @param execution
     * @return
     */
    public boolean completionConditionOfClaim(DelegateExecution execution) {


        //实例总数
        int nrOfInstances = (int) execution.getVariableLocal(FlyFlowConstant.FlowableVariable.NR_OF_INSTANCES);
        //完成的实例数
        int nrOfCompletedInstances = (int) execution.getVariableLocal(FlyFlowConstant.FlowableVariable.NR_OF_COMPLETED_INSTANCES);


        if (nrOfCompletedInstances == nrOfInstances) {
            return true;
        }


        return false;
    }

    /**
     * 发起人节点
     *
     * @param execution
     * @return
     */
    public boolean completionConditionAtRoot(DelegateExecution execution) {

        return true;
    }

    /**
     * 签署合同会签或者或签完成条件检查
     *
     * @param execution
     */
    public boolean completionConditionAtSignContract(DelegateExecution execution) {

        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;
        String flowId = entity.getProcessDefinitionKey();

        UserTask flowNode = (UserTask) FlowableUtils.getFlowNode(execution.getProcessInstanceId(), entity.getActivityId());
        String nodeId = FlowableUtils.getNodeIdFromExtension(flowNode);


        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, execution.getTenantId());

        SignContractNode signContractNode = (SignContractNode) node;

        Integer multipleMode = signContractNode.getMultipleMode();

        //实例总数
        int nrOfInstances = (int) execution.getVariableLocal(FlyFlowConstant.FlowableVariable.NR_OF_INSTANCES);
        //完成的实例数
        int nrOfCompletedInstances = (int) execution.getVariableLocal(FlyFlowConstant.FlowableVariable.NR_OF_COMPLETED_INSTANCES);


        //完成比例
        BigDecimal modePercentage = BigDecimal.valueOf(100);
        if (signContractNode.getCompleteRate() != null) {
            modePercentage = signContractNode.getCompleteRate();
        }
        log.debug("当前节点完成实例数：{}  总实例数:{} 需要完成比例:{}", nrOfCompletedInstances, nrOfInstances, modePercentage);


        if (
                multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ONE
        ) {
            //或签


            return true;

        }
        if (
                multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ALL_SORT
        ) {
            //顺签

            if (nrOfCompletedInstances == nrOfInstances) {


                return true;
            }

            return false;
        }


        if (
                multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ALL_SAME

        ) {


            //会签


            if (nrOfCompletedInstances == nrOfInstances) {


                return true;
            }


            return false;


        }


        return false;
    }
}
