package cc.flyflow.biz.utils;

import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.entity.ProcessInstanceNodeRecord;
import cc.flyflow.biz.service.IProcessInstanceNodeRecordService;
import cc.flyflow.biz.service.IProcessService;
import cc.flyflow.common.dto.flow.node.*;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cc.flyflow.biz.vo.NextNodeQueryVO;
import cc.flyflow.common.constants.FormTypeEnum;
import cc.flyflow.common.constants.NodeTypeEnum;
import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.dto.flow.FormItemVO;
import cc.flyflow.common.dto.flow.Nobody;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.utils.JsonUtil;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static cc.flyflow.common.constants.ProcessInstanceConstant.USER_TASK_NOBODY_HANDLER_TO_PASS;
import static cc.flyflow.common.constants.ProcessInstanceConstant.USER_TASK_NOBODY_HANDLER_TO_REFUSE;

/**
 * 节点格式化显示工具
 */
public class NodeUtil {

    /**
     * 处理节点添加执行id和流程唯一id
     *
     * @param node
     * @param nodeId
     * @param executionId
     */
    public static void handleNodeAddExecutionId(Node node, String nodeId, String executionId
    ) {

        if (!cc.flyflow.common.utils.NodeUtil.isNode(node)) {
            return;
        }

        if ((!Convert.toBool(node.isRemarkedAtNodeShow(), false)) && (((StrUtil.contains(nodeId, node.getId()) && StrUtil.startWith(nodeId,
                ProcessInstanceConstant.VariableKey.START_NODE)) ||
                (StrUtil.equals(nodeId, node.getId()))) && StrUtil.isBlank(node.getExecutionId()))) {
            node.setExecutionId(executionId);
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
                    handleNodeAddExecutionId(children, nodeId, executionId);
                }
            }
        }

        handleNodeAddExecutionId(node.getChildNode(), nodeId, executionId);
    }

    /**
     * 根据nodeid 获取最终的nodeid列表
     *
     * @param nodeId 节点id
     * @return
     */
    public static List<String> getFinalNodeIdList(String nodeId) {
        if (StrUtil.startWith(nodeId, ProcessInstanceConstant.VariableKey.START_NODE)) {
            return CollUtil.newArrayList(ProcessInstanceConstant.VariableKey.START_NODE, StrUtil.format("{}_user_task",
                    ProcessInstanceConstant.VariableKey.START_NODE));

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
        handlerPerm(formItemVOList, formPerms, ProcessInstanceConstant.FormPermClass.EDIT);
    }

    private static void handlerPerm(List<FormItemVO> formItemVOList, Map<String,
            String> formPerms, String defaultPerm) {
        for (FormItemVO formItemVO : formItemVOList) {
            if (StrUtil.equals(FormTypeEnum.LAYOUT.getType(), formItemVO.getType())) {
                //如果是明细表单 循环挨个设置
                Object oriForm = formItemVO.getProps().getOriForm();
                List<FormItemVO> subFormItemVoList = JsonUtil.toList(FormItemVO.class, oriForm);
                for (FormItemVO itemVO : subFormItemVoList) {
                    formPerms.putIfAbsent(itemVO.getId(), defaultPerm);
                }
            }
            formPerms.putIfAbsent(formItemVO.getId(), defaultPerm);


        }
    }

    /**
     * 处理用户任务节点的表单--如果没设置上 默认是只读
     *
     * @param node 跟节点
     */
    public static void handleApproveFormPerm(Node node, List<FormItemVO> formItemVOList) {
        if (!cc.flyflow.common.utils.NodeUtil.isNode(node)) {
            return;
        }

        Integer type = node.getType();
        if (type.intValue() == NodeTypeEnum.APPROVAL.getValue()) {
            //审批节点
            //当前节点的权限

            ApproveNode approveNode = (ApproveNode) node;

            Map<String, String> formPerms = approveNode.getFormPerms();

            handlerPerm(formItemVOList, formPerms, ProcessInstanceConstant.FormPermClass.READ);

        }


        if (NodeTypeEnum.getByValue(type).getBranch()) {

            GatewayNode gatewayNode= (GatewayNode) node;
            //分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                branch.setParentId(node.getId());
                Node children = branch.getChildNode();
                handleApproveFormPerm(children, formItemVOList);
            }

        }

        handleApproveFormPerm(node.getChildNode(), formItemVOList);

    }

    /**
     * 处理抄送节点的表单权限--如果没设置上 默认是只读
     *
     * @param node 跟节点
     */
    public static void handleCopyFormPerm(Node node, List<FormItemVO> formItemVOList) {
        if (!cc.flyflow.common.utils.NodeUtil.isNode(node)) {
            return;
        }

        Integer type = node.getType();
        if (type.intValue() == NodeTypeEnum.CC.getValue()) {
            //审批节点
            //当前节点的权限
            CopyNode copyNode = (CopyNode) node;
            Map<String, String> formPerms = copyNode.getFormPerms();
            handlerPerm(formItemVOList, formPerms, ProcessInstanceConstant.FormPermClass.READ);

        }


        if (NodeTypeEnum.getByValue(type).getBranch()) {
            GatewayNode gatewayNode= (GatewayNode) node;

            //分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                branch.setParentId(node.getId());
                Node children = branch.getChildNode();
                handleCopyFormPerm(children, formItemVOList);
            }

        }

        handleCopyFormPerm(node.getChildNode(), formItemVOList);

    }

    public static void addCommentNode(Node node, String userId, Object value) {
        if (!cc.flyflow.common.utils.NodeUtil.isNode(node)) {
            return;
        }
        Node childNode = node.getChildNode();
        if (!cc.flyflow.common.utils.NodeUtil.isNode(childNode)) {
            return;
        }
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

        if (!cc.flyflow.common.utils.NodeUtil.isNode(node)) {
            return;
        }

        if (!cc.flyflow.common.utils.NodeUtil.isNode(node.getChildNode())) {
            node.setChildNode(null);
            return;
        }

        Integer type = node.getType();


        if (NodeTypeEnum.getByValue(type).getBranch()) {
            GatewayNode gatewayNode= (GatewayNode) node;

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
     * 处理用户任务节点
     *如果是系统自动拒绝 则审批人为空选项置为自动拒绝
     * @param node 跟节点
     */
    public static void handleApprove(Node node) {
        if (!cc.flyflow.common.utils.NodeUtil.isNode(node)) {
            return;
        }

        Integer type = node.getType();
        if (type.intValue() == NodeTypeEnum.APPROVAL.getValue()) {

            ApproveNode approveNode = (ApproveNode) node;
            //如果是系统自动拒绝 则审批人为空选项置为自动拒绝
            if (approveNode.getAssignedType() == ProcessInstanceConstant.AssignedTypeClass.SYSTEM_REFUSE) {
                Nobody nobody = new Nobody();
                nobody.setHandler(USER_TASK_NOBODY_HANDLER_TO_REFUSE);
                approveNode.setNobody(nobody);
            } else if (approveNode.getAssignedType() == ProcessInstanceConstant.AssignedTypeClass.SYSTEM_PASS) {
                Nobody nobody = new Nobody();
                nobody.setHandler(USER_TASK_NOBODY_HANDLER_TO_PASS);
                approveNode.setNobody(nobody);
            }
        }


        if (NodeTypeEnum.getByValue(type).getBranch()) {
            GatewayNode gatewayNode= (GatewayNode) node;

            //分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                branch.setParentId(node.getId());
                Node children = branch.getChildNode();
                handleApprove(children);
            }

        }

        handleApprove(node.getChildNode());

    }


    public static String getLastNodeId(String flowId, String nodeId, String parentNodeId) {

        if (StrUtil.isNotBlank(parentNodeId)) {
            return parentNodeId;
        }

        IProcessService processService = SpringUtil.getBean(IProcessService.class);
        Process process = processService.getByFlowId(flowId);
        Node node = JsonUtil.parseObject(process.getProcess(), Node.class);

        Node parentNode = cc.flyflow.common.utils.NodeUtil.getParentNode(node, nodeId, false);
        if (parentNode == null) {
            return null;
        }
        return parentNode.getId();

    }

    /**
     * 获取所有的上级节点
     *
     * @param node
     * @param parentNode
     * @param lastNodeMap 存放数据的
     */
    public static void getLastNodeList(Node node, Node parentNode, Map<String, List<Node>> lastNodeMap) {

        if (!cc.flyflow.common.utils.NodeUtil.isNode(node)) {
            return;
        }

        if (cc.flyflow.common.utils.NodeUtil.isNode(parentNode)) {
            List<Node> nodeList = lastNodeMap.get(parentNode.getId());
            List<Node> clone = ObjectUtil.clone(nodeList);
            clone.add(parentNode);
            lastNodeMap.put(node.getId(), clone);
        }


        Integer type = node.getType();


        if (NodeTypeEnum.getByValue(type).getBranch()) {
            GatewayNode gatewayNode= (GatewayNode) node;

            //分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                branch.setParentId(node.getId());
                Node children = branch.getChildNode();
                getLastNodeList(children, node, lastNodeMap);
            }

        }

        getLastNodeList(node.getChildNode(), node, lastNodeMap);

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
        List<ProcessInstanceNodeRecord> list = processInstanceNodeRecordService.lambdaQuery()
                .eq(ProcessInstanceNodeRecord::getProcessInstanceId, processInstanceId)
                .in(
                        ProcessInstanceNodeRecord::getParentNodeId,
                        getFinalNodeIdList(nodeId)
                )
                .ge(ProcessInstanceNodeRecord::getStartTime, startTime)
                .list();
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
