package cc.flyflow.flowable.node;

import cc.flyflow.flowable.param.ParamDataStoreFactory;
import cc.flyflow.flowable.strategy.usernode.NodeStrategyFactory;
import cc.flyflow.flowable.utils.BizHttpUtil;
import cc.flyflow.flowable.utils.FlowableUtils;
import cc.flyflow.inner.api.dto.node.GroupApproveNode;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.SubProcessNode;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.outer.api.constants.ApproveResultEnum;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cc.flyflow.outer.api.constants.NodeUserTypeEnum;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.third.UserPropertyDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.text.CharSequenceUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.UserTask;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.APPROVE_NODE_RESULT;
import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.APPROVE_RESULT;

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
        return NodeStrategyFactory.getStrategy(NodeTypeEnum.VOTE.getValue()).resolveAssignee(execution, -1);


    }

    /**
     * 处理办理节点的人员
     *
     * @param execution
     * @return
     */
    public List<String> resolveHandleAssignee(DelegateExecution execution) {
        return NodeStrategyFactory.getStrategy(NodeTypeEnum.HANDLE.getValue()).resolveAssignee(execution, -1);


    }

    /**
     * 签署合同审批人
     *
     * @param execution
     * @return
     */
    public List<String> resolveSignContractAssignee(DelegateExecution execution) {
        return NodeStrategyFactory.getStrategy(NodeTypeEnum.SIGN_CONTRACT.getValue()).resolveAssignee(execution, -1);


    }

    /**
     * 处理跨租户办理的办理人
     *
     * @param crossTenantId
     * @param execution
     * @return
     */
    public List<String> resolveCrossTenantHandleAssignee(String crossTenantId, DelegateExecution execution) {
        return NodeStrategyFactory.getStrategy(NodeTypeEnum.CROSS_TENANT_HANDLE.getValue()).resolveAssignee(execution, -1);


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


        return TenantUtil.setAndReverse(tenantId, () -> NodeStrategyFactory.getStrategy(NodeTypeEnum.APPROVAL.getValue()).resolveAssignee(execution, -1));


    }

    /**
     * 处理分组审批人
     * @param execution
     * @param uIdex 组索引
     * @return
     */
    public List<String> resolveGroupAssignee(DelegateExecution execution,int uIdex) {

        String tenantId = execution.getTenantId();


        return TenantUtil.setAndReverse(tenantId, () -> NodeStrategyFactory.getStrategy(NodeTypeEnum.GROUP_APPROVAL.getValue()).resolveAssignee(execution, uIdex));


    }

    /**
     * 跨租户审批人处理
     *
     * @param execution
     * @return
     */
    public List<String> resolveCrossTenantAssignee(String tenantId, DelegateExecution execution) {
        List<String> list = NodeStrategyFactory.getStrategy(NodeTypeEnum.CROSS_TENANT_APPROVAL.getValue()).resolveAssignee(execution, -1);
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
                List<UserPropertyDto> dtoList = userPropertyDtoList.stream().filter(w -> CharSequenceUtil.equals(w.getRoleId(), roleId)).toList();
                for (UserPropertyDto userPropertyDto : dtoList) {
                    String userId = userPropertyDto.getUserId();
                    boolean anyMatch = nodeUserRoleList.stream().anyMatch(w -> CharSequenceUtil.equals(w.getId(), userId));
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

        return NodeStrategyFactory.getStrategy(NodeTypeEnum.ROOT.getValue()).resolveAssignee(execution, -1);

    }

    /**
     * 处理发抢单人用户任务
     * 默认情况下自动完成
     *
     * @param execution
     * @return
     */
    public List<String> resolveClaimAssignee(DelegateExecution execution) {


        return NodeStrategyFactory.getStrategy(NodeTypeEnum.CLAIM.getValue()).resolveAssignee(execution, -1);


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
        SuperUserNode superUserRootNode = (SuperUserNode) node;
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
                entity.setVariable(CharSequenceUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                        ApproveResultEnum.PASS.getValue());

                return true;
            }

            if (completeType) {
                //按比例
                if (Convert.toBigDecimal(failNum * 100).compareTo(Convert.toBigDecimal(nrOfInstances).multiply(modePercentage)) >= 0) {
                    entity.setVariable(CharSequenceUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                            ApproveResultEnum.REFUSE.getValue());
                    return true;
                }
            } else {
                //按数量
                if (failNum >= completeNum) {
                    entity.setVariable(CharSequenceUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                            ApproveResultEnum.REFUSE.getValue());
                    return true;
                }


            }

            if (nrOfCompletedInstances == nrOfInstances) {
                //未满足条件
                entity.setVariable(CharSequenceUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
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
                entity.setVariable(CharSequenceUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                        ApproveResultEnum.REFUSE.getValue());

                return true;
            }
            if (nrOfCompletedInstances == nrOfInstances) {
                entity.setVariable(CharSequenceUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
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
                entity.setVariable(CharSequenceUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                        ApproveResultEnum.REFUSE.getValue());
                return true;
            }
            //会签
            if (completeType) {
                //按比例


                if (Convert.toBigDecimal(okNum * 100).compareTo(Convert.toBigDecimal(nrOfInstances).multiply(modePercentage)) >= 0) {
                    entity.setVariable(CharSequenceUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                            ApproveResultEnum.PASS.getValue());
                    return true;
                }
            } else {
                //按数量

                if (okNum >= completeNum) {
                    entity.setVariable(CharSequenceUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                            ApproveResultEnum.PASS.getValue());
                    return true;
                }
            }
            if (nrOfCompletedInstances == nrOfInstances) {
                //未满足条件
                entity.setVariable(CharSequenceUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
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
                    entity.setVariable(CharSequenceUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                            ApproveResultEnum.PASS.getValue());
                    return true;
                }
                //判断 如果后面不可能达到设置的标准 就结束了
                if (Convert.toBigDecimal((nrOfInstances - nrOfCompletedInstances + okNum) * 100).compareTo(Convert.toBigDecimal(nrOfInstances).multiply(modePercentage)) < 0) {

                    entity.setVariable(CharSequenceUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                            ApproveResultEnum.REFUSE.getValue());

                    return true;
                }
            } else {
                //按数量

                if (okNum >= completeNum) {
                    entity.setVariable(CharSequenceUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                            ApproveResultEnum.PASS.getValue());
                    return true;
                }

                //剩余数量不可能达到设置的标准了
                //比如一共100个人审批 设置54个人审批通过即可，现在审批了50个人了 只有3个人通过 其他拒绝  那加上后面的50个人也不可能达到标准了 就直接结束吧
                if (nrOfInstances - nrOfCompletedInstances + okNum < completeNum) {
                    entity.setVariable(CharSequenceUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                            ApproveResultEnum.REFUSE.getValue());

                    return true;
                }
            }
            if (nrOfCompletedInstances == nrOfInstances) {
                //未满足条件
                entity.setVariable(CharSequenceUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                        ApproveResultEnum.REFUSE.getValue());


                return true;
            }


            return false;

        }


        return false;
    }
    public boolean completionConditionOfGroupApproval(DelegateExecution execution,int uIdex) {


        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;


        log.info("开始检查会签或者或签完成条件检查 {}是否是多实例根节点:{}", entity.getId(), entity.isMultiInstanceRoot());


        String flowId = entity.getProcessDefinitionKey();

        UserTask flowNode = (UserTask) FlowableUtils.getFlowNode(execution.getProcessInstanceId(), entity.getActivityId());
        String nodeId = FlowableUtils.getNodeIdFromExtension(flowNode);
        String groupUserIndex = FlowableUtils.getValueFromExtension(flowNode,FlyFlowConstant.VariableKey.GROUP_APPROVAL_USER_INDEX,null);


        log.info("execution tenantId:{}", execution.getTenantId());
        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, execution.getTenantId());
        GroupApproveNode groupApproveNode = (GroupApproveNode) node;

        SuperUserNode superUserRootNode = groupApproveNode.getGroupUserList().get(Convert.toInt(groupUserIndex));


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

        String resultKey = CharSequenceUtil.format("{}_{}_{}", node.getId(), APPROVE_NODE_RESULT, groupUserIndex);

        if (
                multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ONE
        ) {
            //或签
            if (okNum > 0) {
                entity.setVariable(resultKey,
                        ApproveResultEnum.PASS.getValue());

                return true;
            }

            if (completeType) {
                //按比例
                if (Convert.toBigDecimal(failNum * 100).compareTo(Convert.toBigDecimal(nrOfInstances).multiply(modePercentage)) >= 0) {
                    entity.setVariable(resultKey,
                            ApproveResultEnum.REFUSE.getValue());
                    return true;
                }
            } else {
                //按数量
                if (failNum >= completeNum) {
                    entity.setVariable(resultKey,
                            ApproveResultEnum.REFUSE.getValue());
                    return true;
                }


            }

            if (nrOfCompletedInstances == nrOfInstances) {
                //未满足条件
                entity.setVariable(resultKey,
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
                entity.setVariable(resultKey,
                        ApproveResultEnum.REFUSE.getValue());

                return true;
            }
            if (nrOfCompletedInstances == nrOfInstances) {
                entity.setVariable(resultKey,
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
                entity.setVariable(resultKey,
                        ApproveResultEnum.REFUSE.getValue());
                return true;
            }
            //会签
            if (completeType) {
                //按比例


                if (Convert.toBigDecimal(okNum * 100).compareTo(Convert.toBigDecimal(nrOfInstances).multiply(modePercentage)) >= 0) {
                    entity.setVariable(resultKey,
                            ApproveResultEnum.PASS.getValue());
                    return true;
                }
            } else {
                //按数量

                if (okNum >= completeNum) {
                    entity.setVariable(resultKey,
                            ApproveResultEnum.PASS.getValue());
                    return true;
                }
            }
            if (nrOfCompletedInstances == nrOfInstances) {
                //未满足条件
                entity.setVariable(resultKey,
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
                    entity.setVariable(resultKey,
                            ApproveResultEnum.PASS.getValue());
                    return true;
                }
                //判断 如果后面不可能达到设置的标准 就结束了
                if (Convert.toBigDecimal((nrOfInstances - nrOfCompletedInstances + okNum) * 100).compareTo(Convert.toBigDecimal(nrOfInstances).multiply(modePercentage)) < 0) {

                    entity.setVariable(resultKey,
                            ApproveResultEnum.REFUSE.getValue());

                    return true;
                }
            } else {
                //按数量

                if (okNum >= completeNum) {
                    entity.setVariable(resultKey,
                            ApproveResultEnum.PASS.getValue());
                    return true;
                }

                //剩余数量不可能达到设置的标准了
                //比如一共100个人审批 设置54个人审批通过即可，现在审批了50个人了 只有3个人通过 其他拒绝  那加上后面的50个人也不可能达到标准了 就直接结束吧
                if (nrOfInstances - nrOfCompletedInstances + okNum < completeNum) {
                    entity.setVariable(resultKey,
                            ApproveResultEnum.REFUSE.getValue());

                    return true;
                }
            }
            if (nrOfCompletedInstances == nrOfInstances) {
                //未满足条件
                entity.setVariable(resultKey,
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
        SuperUserNode superUserRootNode = (SuperUserNode) node;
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
            return  (nrOfCompletedInstances > 0) ;
        }
        if (
                multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ALL_SORT
        ) {
            //顺签

            return  (nrOfCompletedInstances == nrOfInstances);
        }


        if (
                multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ALL_SAME

        ) {

            if (completeType.booleanValue()) {
                //按比例
                if (Convert.toBigDecimal(nrOfCompletedInstances * 100).compareTo(Convert.toBigDecimal(nrOfInstances).multiply(modePercentage)) >= 0) {

                    return true;
                }
            } else {
                if (nrOfCompletedInstances >= completeNum) {
                    return true;
                }
            }
            return  (nrOfCompletedInstances == nrOfInstances) ;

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
        SuperUserNode superUserRootNode = (SuperUserNode) node;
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


        return  (nrOfCompletedInstances == nrOfInstances);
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


        //实例总数
        int nrOfInstances = (int) execution.getVariableLocal(FlyFlowConstant.FlowableVariable.NR_OF_INSTANCES);
        //完成的实例数
        int nrOfCompletedInstances = (int) execution.getVariableLocal(FlyFlowConstant.FlowableVariable.NR_OF_COMPLETED_INSTANCES);


        //顺签

        if (nrOfCompletedInstances == nrOfInstances) {


            return true;
        }

        return false;

    }
}
