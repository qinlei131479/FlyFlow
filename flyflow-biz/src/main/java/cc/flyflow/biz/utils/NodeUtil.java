package cc.flyflow.biz.utils;

import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.entity.ProcessInstanceNodeRecord;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.biz.service.IProcessInstanceNodeRecordService;
import cc.flyflow.biz.service.IProcessService;
import cc.flyflow.biz.vo.NextNodeQueryVO;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.NodeTypeEnum;
import cc.flyflow.common.dto.CheckConditionMatchDto;
import cc.flyflow.common.dto.flow.*;
import cc.flyflow.common.dto.flow.node.*;
import cc.flyflow.common.service.core.IBaseService;
import cc.flyflow.common.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

import static cc.flyflow.common.constants.FlyFlowConstant.UserTaskNobodyStrategyClass.USER_TASK_NOBODY_HANDLER_TO_PASS;
import static cc.flyflow.common.constants.FlyFlowConstant.UserTaskNobodyStrategyClass.USER_TASK_NOBODY_HANDLER_TO_REFUSE;

/**
 * 节点格式化显示工具
 */
@Slf4j
public class NodeUtil {
    /**
     * 给节点标记顺序
     *
     * @param node
     * @param parentOrd 上级的顺序
     */
    public static int markNodeOrder(Node node, final int parentOrd) {

        if (!cc.flyflow.inner.api.utils.NodeUtil.isNode(node)) {
            return parentOrd;
        }
        node.setOrd(parentOrd + 1);

        int maxOrder = node.getOrd();
        if (NodeTypeEnum.getByValue(node.getType()).getBranch()) {
            //分支
            GatewayNode gatewayNode = (GatewayNode) node;
            List<Node> conditionNodes = gatewayNode.getConditionNodes();
            for (Node conditionNode : conditionNodes) {
                int i = markNodeOrder(conditionNode, node.getOrd());
                if (i > maxOrder) {
                    maxOrder = i;
                }
            }
        }
        log.info("名称：{} 顺序：{}",node.getNodeName(),maxOrder);
        Node childNode = node.getChildNode();
        return markNodeOrder(childNode, maxOrder);
    }

    /**
     * 标记节点的前缀
     * @param node 节点
     * @param parentPrefix 上级节点的前缀
     */
    public static void markNodePrefix(Node node, final String parentPrefix) {

        if (!cc.flyflow.inner.api.utils.NodeUtil.isNode(node)) {
            return ;
        }
        node.setNodePrefix(parentPrefix);

        if (NodeTypeEnum.getByValue(node.getType()).getBranch()) {
            //分支
            GatewayNode gatewayNode = (GatewayNode) node;
            List<Node> conditionNodes = gatewayNode.getConditionNodes();
            int index=0;
            for (Node conditionNode : conditionNodes) {
               markNodePrefix(conditionNode, StrUtil.format("{}:{}",parentPrefix,index));
               index++;
            }
        }
        Node childNode = node.getChildNode();
        markNodePrefix(childNode, parentPrefix);

    }

    /**
     * 找出当前匹配的分支的所有节点id
     *
     * @param node
     * @param matchNodeIdList
     */
    public static void findCurrentMatchNodeId(Node node, List<String> matchNodeIdList, boolean parentMatch,
                                              String tenantId, Map<String, Object> paramMap) {
        if (!cc.flyflow.inner.api.utils.NodeUtil.isNode(node)) {
            return;
        }
        if (!parentMatch) {
            return;
        }
        matchNodeIdList.add(node.getId());
        if (NodeTypeEnum.getByValue(node.getType()).getBranch()) {
            //当前是分支
            if (node.getType().intValue() == NodeTypeEnum.PARALLEL_GATEWAY.getValue()) {
                //并行分支
                ParallelGatewayNode parallelGatewayNode = (ParallelGatewayNode) node;
                List<Node> conditionNodes = parallelGatewayNode.getConditionNodes();
                for (Node conditionNode : conditionNodes) {
                    findCurrentMatchNodeId(conditionNode, matchNodeIdList, true, tenantId, paramMap);
                }
            }
            if (node.getType().intValue() == NodeTypeEnum.EXCLUSIVE_GATEWAY.getValue()) {
                //条件分支
                ExclusiveGatewayNode exclusiveGatewayNode = (ExclusiveGatewayNode) node;
                List<Node> conditionNodes = exclusiveGatewayNode.getConditionNodes();
                int index = 0;
                boolean findMatch = false;
                for (Node conditionNode : conditionNodes) {
                    if (index >= conditionNodes.size() - 1) {
                        break;
                    }
                    EmptyNode emptyNode = (EmptyNode) conditionNode;
                    IBaseService baseService = SpringUtil.getBean(IBaseService.class);
                    CheckConditionMatchDto conditionMatchDto = new CheckConditionMatchDto();
                    conditionMatchDto.setNode(emptyNode);
                    conditionMatchDto.setParamMap(paramMap);
                    Boolean match = baseService.checkConditionMatch(conditionMatchDto, tenantId).getData();
                    index++;
                    if (match) {
                        findMatch = true;
                        findCurrentMatchNodeId(conditionNode, matchNodeIdList, true, tenantId, paramMap);
                        break;
                    }

                }
                if (!findMatch && CollUtil.isNotEmpty(conditionNodes)) {
                    findCurrentMatchNodeId(conditionNodes.get(conditionNodes.size() - 1), matchNodeIdList, true, tenantId,
                            paramMap);

                }
            }
            if (node.getType().intValue() == NodeTypeEnum.INCLUSIVE_GATEWAY.getValue()) {
                //包容分支
                InclusiveGatewayNode inclusiveGatewayNode = (InclusiveGatewayNode) node;
                List<Node> conditionNodes = inclusiveGatewayNode.getConditionNodes();
                int index = 0;
                boolean findMatch = false;
                for (Node conditionNode : conditionNodes) {
                    if (index >= conditionNodes.size() - 1) {
                        break;
                    }
                    EmptyNode emptyNode = (EmptyNode) conditionNode;
                    IBaseService baseService = SpringUtil.getBean(IBaseService.class);
                    CheckConditionMatchDto conditionMatchDto = new CheckConditionMatchDto();
                    conditionMatchDto.setNode(emptyNode);
                    conditionMatchDto.setParamMap(paramMap);
                    Boolean match = baseService.checkConditionMatch(conditionMatchDto, tenantId).getData();
                    if (match) {
                        findMatch = true;
                        findCurrentMatchNodeId(conditionNode, matchNodeIdList, true, tenantId, paramMap);
                    }
                    index++;
                }
                if (!findMatch) {
                    findCurrentMatchNodeId(conditionNodes.get(conditionNodes.size() - 1), matchNodeIdList, true, tenantId,
                            paramMap);

                }
            }
        }
        findCurrentMatchNodeId(node.getChildNode(), matchNodeIdList, true, tenantId, paramMap);

    }

    /**
     * 找出来跳转节点之前的实际赋值的节点id  比如跳出分支 那分支实际是赋值的节点
     *
     * @param rootNode     原始root节点
     * @param nodeId       跳转前的节点id
     * @param targetNodeId 跳转后的节点id
     * @return 网关的执行id
     */
    public static ProcessInstanceNodeRecord getJumpNodeRelatedGateWayNodeInfo(Node rootNode, String nodeId, String targetNodeId,
                                                                              String processInstanceId, String targetExecutionId
    ) {

        //从当前节点向上查找所有的节点直到根节点

        List<Node> parentNodeUntilRoot = new ArrayList<>();
        cc.flyflow.inner.api.utils.NodeUtil.getParentNodeUntilRoot(rootNode, nodeId, parentNodeUntilRoot, false);



        String gatewayNodeId = null;
        boolean match = false;

        //是否已经经过分支节点了
        for (Node node : parentNodeUntilRoot) {
            //找到驳回的节点了
            if (StrUtil.equals(node.getId(), targetNodeId) || cc.flyflow.inner.api.utils.NodeUtil.isSameNode(node.getId()
                    , targetNodeId)) {
                match = true;
                if (NodeTypeEnum.getByValue(node.getType()).getBranch() && Convert.toBool(node.getMarkIsBranchNode(), false)) {
                    //是分支
                    gatewayNodeId = node.getId();
                }
                break;
            }

            if (NodeTypeEnum.getByValue(node.getType()).getBranch() && Convert.toBool(node.getMarkIsBranchNode(), false)) {
                //有一个是 那就是分支下的节点了
                gatewayNodeId = node.getId();
            }
        }
        if (!match) {
            //未找到
            gatewayNodeId = null;
        }



        //没有经过网关 则可以直接set值
        if (StrUtil.isBlankIfStr(gatewayNodeId)) {
            return null;

        }

        //如果节点id存在 找最近的执行id
        IProcessInstanceNodeRecordService processInstanceNodeRecordService = SpringUtil.getBean(IProcessInstanceNodeRecordService.class);

        List<ProcessInstanceNodeRecord> instanceNodeRecordList = processInstanceNodeRecordService

                .list(QueryWrapper.create().eq(ProcessInstanceNodeRecord::getProcessInstanceId, processInstanceId)
                        .eq(ProcessInstanceNodeRecord::getNodeId, gatewayNodeId)
                        .ne(ProcessInstanceNodeRecord::getExecutionId, targetExecutionId)
                        .orderBy(ProcessInstanceNodeRecord::getCreateTime, false));
        ProcessInstanceNodeRecord processInstanceNodeRecord = instanceNodeRecordList.get(0);
        return processInstanceNodeRecord;

    }


    /**
     * 处理节点添加执行id和流程唯一id
     *
     * @param node
     * @param nodeId
     * @param executionId
     * @param nodeUniqueId
     */
    public static void handleNodeAddExecutionId(Node node, String nodeId, String executionId,
                                                String nodeUniqueId) {

        if (!cc.flyflow.inner.api.utils.NodeUtil.isNode(node)) {
            return;
        }

        if ((!Convert.toBool(node.isRemarkedAtNodeShow(), false)) && (((StrUtil.contains(nodeId, node.getId()) && StrUtil.startWith(nodeId,
                FlyFlowConstant.VariableKey.START_NODE)) ||
                (StrUtil.equals(nodeId, node.getId()))) && StrUtil.isBlank(node.getExecutionId()))) {
            node.setExecutionId(executionId);
            node.setNodeUniqueId(nodeUniqueId);
            return;
        }


        Integer type = node.getType();

        if (NodeTypeEnum.getByValue(type).getBranch()) {

            GatewayNode gatewayNode = (GatewayNode) node;

            //条件分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            if (CollUtil.isNotEmpty(branchs)) {
                for (Node branch : branchs) {
                    Node children = branch.getChildNode();
                    handleNodeAddExecutionId(children, nodeId, executionId, nodeUniqueId);
                }
            }
        }

        handleNodeAddExecutionId(node.getChildNode(), nodeId, executionId,nodeUniqueId );
    }

    /**
     * 根据nodeid 获取最终的nodeid列表
     * 主要是考虑发起节点
     *
     * @param nodeId 节点id
     * @return
     */
    public static List<String> getFinalNodeIdList(String nodeId) {
        if (StrUtil.startWith(nodeId, FlyFlowConstant.VariableKey.START_NODE)) {
            return CollUtil.newArrayList(FlyFlowConstant.VariableKey.START_NODE, StrUtil.format("{}_user_task",
                    FlyFlowConstant.VariableKey.START_NODE));

        }
        return CollUtil.newArrayList(nodeId);
    }


    /**
     * 处理发起人节点表单权限
     *
     * @param node 根节点
     */
    public static void handleStarterFormPerm(RootNode node, List<FormItemVO> formItemVOList) {


        Map<String, String> formPerms = node.getFormPerms();
        handlerPerm(formItemVOList, formPerms, FlyFlowConstant.FormPermClass.EDIT);
        node.setFormPerms(formPerms);
    }

    private static void handlerPerm(List<FormItemVO> formItemVOList, Map<String,
            String> formPerms, String defaultPerm) {
        for (FormItemVO formItemVO : formItemVOList) {
            FormStrategyFactory.getStrategy(formItemVO.getType()).handleFormPermAtCreateNode(formItemVO, formPerms, defaultPerm);
        }
    }

    /**
     * 处理抄送节点的表单权限--如果没设置上 默认是只读
     *
     * @param node 跟节点
     */
    public static void handleCopyNode(Node node, List<FormItemVO> formItemVOList) {
        if (!cc.flyflow.inner.api.utils.NodeUtil.isNode(node)) {
            return;
        }

        Integer type = node.getType();
        if (type.intValue() == NodeTypeEnum.CC.getValue()) {
            //审批节点
            //当前节点的权限
            CopyNode copyNode = (CopyNode) node;
            Map<String, String> formPerms = copyNode.getFormPerms();
            handlerPerm(formItemVOList, formPerms, FlyFlowConstant.FormPermClass.READ);
            copyNode.setFormPerms(formPerms);

        }


        if (NodeTypeEnum.getByValue(type).getBranch()) {
            GatewayNode gatewayNode = (GatewayNode) node;

            //分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                branch.setParentId(node.getId());
                Node children = branch.getChildNode();
                handleCopyNode(children, formItemVOList);
            }

        }

        handleCopyNode(node.getChildNode(), formItemVOList);

    }

    public static void addCommentNode(Node node, String userId, Object value) {
        if (!cc.flyflow.inner.api.utils.NodeUtil.isNode(node)) {
            return;
        }
        log.info("添加评论节点：{} - {} ", node.getId(), node.getNodeName());

        Node childNode = node.getChildNode();
        if (!cc.flyflow.inner.api.utils.NodeUtil.isNode(childNode)) {
            return;
        }
        log.info("添加评论下级节点：{} - {} ", childNode.getId(), childNode.getNodeName());

        if (childNode.getType() != NodeTypeEnum.END.getValue().intValue() && (NodeTypeEnum.COMMENT.getValue().intValue() == childNode.getType() || StrUtil.isNotBlank(childNode.getExecutionId()))) {
            addCommentNode(childNode, userId, value);
            return;
        }


        if (StrUtil.isNotBlank(node.getExecutionId()) || NodeTypeEnum.COMMENT.getValue().intValue() == node.getType() || childNode.getType() == NodeTypeEnum.END.getValue().intValue()) {
            CommentNode tempNode = new CommentNode();
            tempNode.setId("N" + IdUtil.fastSimpleUUID());
            tempNode.setNodeName("评论");
            tempNode.setChildNode(childNode);
            tempNode.setType(NodeTypeEnum.COMMENT.getValue());
            tempNode.setTempId(userId);
            tempNode.setValue(value);

            node.setChildNode(tempNode);

            return;
        }

        addCommentNode(childNode, userId, value);
    }


    /**
     * 如果下级不是节点 设置为null
     *
     * @param node
     */
    public static void handEmptyNode(Node node) {

        if (!cc.flyflow.inner.api.utils.NodeUtil.isNode(node)) {
            return;
        }

        if (!cc.flyflow.inner.api.utils.NodeUtil.isNode(node.getChildNode())) {
            node.setChildNode(null);
            return;
        }

        Integer type = node.getType();


        if (NodeTypeEnum.getByValue(type).getBranch()) {
            GatewayNode gatewayNode = (GatewayNode) node;

            //分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                branch.setParentId(node.getId());
                Node children = branch.getChildNode();
                handEmptyNode(children);
            }

        }

        handEmptyNode(node.getChildNode());
    }

    /**
     * 处理抢单节点
     *
     * @param node
     */
    public static void handleClaimNode(Node node, List<FormItemVO> formItemVOList) {

        if (!cc.flyflow.inner.api.utils.NodeUtil.isNode(node)) {
            return;
        }

        Integer type = node.getType();
        if (type.intValue() == NodeTypeEnum.CLAIM.getValue()) {

            ClaimNode claimNode = (ClaimNode) node;


            Map<String, String> formPerms = claimNode.getFormPerms();

            //处理权限
            handlerPerm(formItemVOList, formPerms, FlyFlowConstant.FormPermClass.READ);
            claimNode.setFormPerms(formPerms);


            //如果是系统自动拒绝 则审批人为空选项置为自动拒绝
            if (claimNode.getAssignedType() == FlyFlowConstant.AssignedTypeClass.SYSTEM_PASS) {
                Nobody nobody = new Nobody();
                nobody.setHandler(USER_TASK_NOBODY_HANDLER_TO_PASS);
                claimNode.setNobody(nobody);
            }
        }


        if (NodeTypeEnum.getByValue(type).getBranch()) {
            GatewayNode gatewayNode = (GatewayNode) node;

            //分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                branch.setParentId(node.getId());
                Node children = branch.getChildNode();
                handleClaimNode(children, formItemVOList);
            }

        }

        handleClaimNode(node.getChildNode(), formItemVOList);
    }

    /**
     * 处理用户任务节点
     * 如果是系统自动拒绝 则审批人为空选项置为自动拒绝
     *
     * @param node 跟节点
     */
    public static void handleApproveNode(Node node, List<FormItemVO> formItemVOList) {
        if (!cc.flyflow.inner.api.utils.NodeUtil.isNode(node)) {
            return;
        }

        Integer type = node.getType();
        if (type.intValue() == NodeTypeEnum.APPROVAL.getValue()) {

            ApproveNode approveNode = (ApproveNode) node;

            Map<String, String> formPerms = approveNode.getFormPerms();

            //处理权限
            handlerPerm(formItemVOList, formPerms, FlyFlowConstant.FormPermClass.READ);
            approveNode.setFormPerms(formPerms);

            //如果是系统自动拒绝 则审批人为空选项置为自动拒绝
            if (approveNode.getAssignedType() == FlyFlowConstant.AssignedTypeClass.SYSTEM_REFUSE) {
                Nobody nobody = new Nobody();
                nobody.setHandler(USER_TASK_NOBODY_HANDLER_TO_REFUSE);
                approveNode.setNobody(nobody);
            } else if (approveNode.getAssignedType() == FlyFlowConstant.AssignedTypeClass.SYSTEM_PASS) {
                Nobody nobody = new Nobody();
                nobody.setHandler(USER_TASK_NOBODY_HANDLER_TO_PASS);
                approveNode.setNobody(nobody);
            }
        }


        if (NodeTypeEnum.getByValue(type).getBranch()) {
            GatewayNode gatewayNode = (GatewayNode) node;

            //分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                branch.setParentId(node.getId());
                Node children = branch.getChildNode();
                handleApproveNode(children, formItemVOList);
            }

        }

        handleApproveNode(node.getChildNode(), formItemVOList);

    }

    /**
     * 处理签署合同节点
     * @param node
     * @param formItemVOList
     */
    public static void handleSignContraceNode(Node node, List<FormItemVO> formItemVOList) {

        if (!cc.flyflow.inner.api.utils.NodeUtil.isNode(node)) {
            return;
        }

        Integer type = node.getType();
        if (type.intValue() == NodeTypeEnum.SIGN_CONTRACT.getValue()) {

            SignContractNode signContractNode = (SignContractNode) node;

            Map<String, String> formPerms = new HashMap<>();

            //处理权限
            handlerPerm(formItemVOList, formPerms, FlyFlowConstant.FormPermClass.READ);
            signContractNode.setFormPerms(formPerms);

            //判断是word 并且没有参数 直接生成pdf
            UploadValue template = signContractNode.getTemplate();
            List<HttpSettingData> paramList = signContractNode.getParamList();
            if (CollUtil.isEmpty(paramList) && StrUtil.equalsAnyIgnoreCase(FileUtil.getSuffix(template.getUrl()), "docx")) {
                signContractNode.setPdfUrl(WordUtil.convertToPdf(template.getUrl()));
            }else if(StrUtil.equalsAnyIgnoreCase(FileUtil.getSuffix(template.getUrl()), "pdf")){
                signContractNode.setPdfUrl(template.getUrl());
            }
        }


        if (NodeTypeEnum.getByValue(type).getBranch()) {
            GatewayNode gatewayNode = (GatewayNode) node;

            //分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                branch.setParentId(node.getId());
                Node children = branch.getChildNode();
                handleSignContraceNode(children, formItemVOList);
            }

        }

        handleSignContraceNode(node.getChildNode(), formItemVOList);
    }
    /**
     * 处理办理任务节点
     *
     * @param node 跟节点
     */
    public static void handleHandleNode(Node node, List<FormItemVO> formItemVOList) {
        if (!cc.flyflow.inner.api.utils.NodeUtil.isNode(node)) {
            return;
        }

        Integer type = node.getType();
        if (type.intValue() == NodeTypeEnum.HANDLE.getValue()) {

            HandleNode handleNode = (HandleNode) node;

            Map<String, String> formPerms = handleNode.getFormPerms();

            //处理权限
            handlerPerm(formItemVOList, formPerms, FlyFlowConstant.FormPermClass.READ);
            handleNode.setFormPerms(formPerms);

        }


        if (NodeTypeEnum.getByValue(type).getBranch()) {
            GatewayNode gatewayNode = (GatewayNode) node;

            //分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                branch.setParentId(node.getId());
                Node children = branch.getChildNode();
                handleHandleNode(children, formItemVOList);
            }

        }

        handleHandleNode(node.getChildNode(), formItemVOList);

    }


    public static String getLastNodeId(String flowId, String nodeId, String parentNodeId) {

        if (StrUtil.isNotBlank(parentNodeId)) {
            return parentNodeId;
        }

        IProcessService processService = SpringUtil.getBean(IProcessService.class);
        Process process = processService.getByFlowId(flowId);
        Node node = JsonUtil.parseObject(process.getProcess(), Node.class);

        Node parentNode = cc.flyflow.inner.api.utils.NodeUtil.getParentNode(node, nodeId, false);
        if (parentNode == null) {
            return null;
        }
        return parentNode.getId();

    }

    /**
     * 获取下一个节点，不包含分支
     *
     * @param processInstanceId
     * @return
     */
    public static NextNodeQueryVO queryNextNode(String processInstanceId, String nodeId, Date startTime) {

        IProcessInstanceNodeRecordService processInstanceNodeRecordService = SpringUtil.getBean(IProcessInstanceNodeRecordService.class);

        NextNodeQueryVO nodeQueryVO = new NextNodeQueryVO();
        //默认不包含网关
        nodeQueryVO.setContainGateway(false);

        List<ProcessInstanceNodeRecord> processInstanceNodeRecordList = new ArrayList<>();

        //查询所有的父节点是参数的nodeId的节点数据
        List<ProcessInstanceNodeRecord> list = processInstanceNodeRecordService

                .list(QueryWrapper.create().eq(ProcessInstanceNodeRecord::getProcessInstanceId, processInstanceId)
                        .in(
                                ProcessInstanceNodeRecord::getParentNodeId,
                                getFinalNodeIdList(nodeId)
                        )
                        .ge(ProcessInstanceNodeRecord::getStartTime, startTime));
        if (CollUtil.isEmpty(list)) {
            nodeQueryVO.setProcessInstanceNodeRecordList(processInstanceNodeRecordList);
            return nodeQueryVO;
        }
        for (ProcessInstanceNodeRecord instanceNodeRecord : list) {
            Integer nodeType = instanceNodeRecord.getNodeType();
            if (NodeTypeEnum.getByValue(nodeType).getBranch()) {
                //分支
                nodeQueryVO.setContainGateway(true);
                nodeQueryVO.setGatewayId(list.get(0).getNodeId());
                nodeQueryVO.setGatewayType(nodeType);

                NextNodeQueryVO nodeQueryVO1 = queryNextNode(instanceNodeRecord.getProcessInstanceId(),
                        instanceNodeRecord.getNodeId(), instanceNodeRecord.getStartTime());
                processInstanceNodeRecordList.addAll(nodeQueryVO1.getProcessInstanceNodeRecordList());
                if (nodeQueryVO1.getContainGateway()) {
                    nodeQueryVO.setContainGateway(true);
                }

            } else {
                processInstanceNodeRecordList.add(instanceNodeRecord);

            }
        }

        nodeQueryVO.setProcessInstanceNodeRecordList(processInstanceNodeRecordList);
        return nodeQueryVO;
    }
}
