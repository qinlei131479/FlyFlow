package cc.flyflow.common.utils;

import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.NodeTypeEnum;
import cc.flyflow.common.dto.ProcessInstanceNodeRecordParamDto;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.node.*;
import cc.flyflow.common.dto.node.SelectUserNodeConfigDto;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class NodeUtil {


    /**
     * 处理排他网关为线性
     *
     * @param node
     * @param gatewayId
     * @param nodeId
     */
    public static void handleExclusiveGatewayAsLine(Node node, String gatewayId, String nodeId) {

        if (!isNode(node)) {
            return;
        }
        Node childNode = node.getChildNode();


        if (StrUtil.equals(node.getId(), gatewayId)) {

            if (NodeTypeEnum.getByValue(node.getType()).getBranch()) {
                GatewayNode gatewayNode = (GatewayNode) node;
                List<Node> branchs = gatewayNode.getConditionNodes();
                //找到排他分支了
                if (CollUtil.isNotEmpty(branchs)) {

                    //node.setConditionNodes(null);
                    for (Node branch : branchs) {
                        Node children = branch.getChildNode();

                        if (children != null && StrUtil.equals(children.getId(), nodeId)) {
                            gatewayNode.setConditionNodes(CollUtil.newArrayList(branch));
                            break;
                        }

                    }

                }
                if (StrUtil.isBlank(nodeId) && branchs.size() >= 2) {
                    //说明走的默认分支 并且分支上没有节点
                    //干掉网关
                    gatewayNode.setConditionNodes(new ArrayList<>());
                }
            }


        } else {
            Integer type = node.getType();
            if (NodeTypeEnum.getByValue(type).getBranch()) {
                GatewayNode gatewayNode = (GatewayNode) node;
                List<Node> branchs = gatewayNode.getConditionNodes();

                if (CollUtil.isNotEmpty(branchs)) {
                    //条件分支
                    for (Node branch : branchs) {
                        Node children = branch.getChildNode();
                        handleExclusiveGatewayAsLine(children, gatewayId, nodeId);
                    }
                }

            }
        }


        handleExclusiveGatewayAsLine(childNode, gatewayId, nodeId);

    }

    /**
     * 处理包容网关 删除没用执行的节点
     *
     * @param node
     * @param gatewayNodeId
     */
    public static void handleInclusiveGatewayAsLine(Node node, String gatewayNodeId, String executionId,
                                                    List<ProcessInstanceNodeRecordParamDto> processInstanceNodeRecordParamDtoList) {

        if (!isNode(node)) {
            return;
        }
        Node childNode = node.getChildNode();
        Boolean isBranch = NodeTypeEnum.getByValue(node.getType()).getBranch();

        List<Node> branchList = new ArrayList<>();
        List<Node> branchs = new ArrayList<>();
        if (isBranch) {
            GatewayNode gatewayNode = (GatewayNode) node;
            List<Node> temp = gatewayNode.getConditionNodes();
            if (temp != null) {
                branchs.addAll(temp);
            }
        }

        if (StrUtil.equals(node.getId(), gatewayNodeId) && StrUtil.equals(node.getExecutionId(), executionId)) {

            if (isBranch) {


                //找到分支了
                if (CollUtil.isNotEmpty(branchs)) {

                    for (Node branch : branchs) {

                        Node children = branch.getChildNode();
                        if (children == null) {
                            //iterator.remove();
                        } else {
                            String id = children.getId();
                            String executionId1 = children.getExecutionId();


                            long count = processInstanceNodeRecordParamDtoList.stream()
                                    .filter(w -> StrUtil.equals(w.getNodeId(), id))
                                    .filter(w -> StrUtil.equals(w.getExecutionId(), executionId1)).count();
                            if (count == 0) {
                                //  iterator.remove();
                            } else {
                                branchList.add(branch);
                            }


                        }

                    }


                }
            }


        } else if (branchs != null) {
            branchList.addAll(branchs);
        }

        if (isBranch) {
            GatewayNode gatewayNode = (GatewayNode) node;
            gatewayNode.setConditionNodes(branchList);

        }


        Integer type = node.getType();

        if (NodeTypeEnum.getByValue(type).getBranch() && CollUtil.isNotEmpty(branchList)) {

            //条件分支
            for (Node branch : branchList) {
                Node children = branch.getChildNode();

                handleInclusiveGatewayAsLine(children, gatewayNodeId, executionId, processInstanceNodeRecordParamDtoList);


            }
        }

        handleInclusiveGatewayAsLine(childNode, gatewayNodeId, executionId, processInstanceNodeRecordParamDtoList);

    }

    /**
     * 标记所有的子级节点 显示
     *
     * @param node
     */
    public static void setChildNodeRemarkdNodeShow(Node node) {
        if (!isNode(node)) {
            return;
        }
        node.setRemarkedAtNodeShow(true);
        Integer type = node.getType();

        if (NodeTypeEnum.getByValue(type).getBranch()) {

            GatewayNode gatewayNode = (GatewayNode) node;

            //条件分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                setChildNodeRemarkdNodeShow(branch);


            }
        }
        Node childNode = node.getChildNode();
        setChildNodeRemarkdNodeShow(childNode);

    }


    /**
     * 获取所有的节点
     *
     * @param node
     * @return
     */
    public static List<Node> getAllNodeList(Node node) {
        List<Node> nodeList = new ArrayList<>();
        if (!isNode(node)) {
            return nodeList;
        }

        nodeList.add(node);


        Integer type = node.getType();

        if (NodeTypeEnum.getByValue(type).getBranch()) {

            GatewayNode gatewayNode = (GatewayNode) node;


            //条件分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                List<Node> c = getAllNodeList(branch);
                nodeList.addAll(c);


            }
        }
        Node childNode = node.getChildNode();
        List<Node> childrenNodeList = getAllNodeList(childNode);
        nodeList.addAll(childrenNodeList);
        return nodeList;
    }


    /**
     * 获取分支子级节点列表(不包括匹配的节点的分支的childnode)
     *
     * @param node        节点
     * @param nodeId      当前节点
     * @param executionId 执行id
     * @param match
     * @return
     */
    public static List<Node> getBranchChildrenNodeList(Node node, String nodeId, String executionId, boolean match) {
        List<Node> nodeList = new ArrayList<>();
        if (!isNode(node)) {
            return nodeList;
        }

        Integer type = node.getType();
        //判断节点id 如果有执行id 判断执行id
        if (((StrUtil.equals(node.getId(), nodeId) && (StrUtil.isNotBlank(executionId) ?
                StrUtil.equals(node.getExecutionId(), executionId) : true)) || match) && NodeTypeEnum.getByValue(type).getBranch()) {


            GatewayNode gatewayNode = (GatewayNode) node;

            match = true;


            //条件分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                Node children = branch.getChildNode();

                List<Node> c = getBranchChildrenNodeList(children, nodeId, executionId, match);
                nodeList.addAll(c);


            }
            return nodeList;
        }
        if (match) {
            nodeList.add(node);
        }


        if (NodeTypeEnum.getByValue(type).getBranch()) {

            GatewayNode gatewayNode = (GatewayNode) node;

            //条件分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                Node children = branch.getChildNode();

                List<Node> c = getBranchChildrenNodeList(children, nodeId, executionId, match);
                nodeList.addAll(c);


            }
        }
        Node childNode = node.getChildNode();


        List<Node> childrenNodeList = getBranchChildrenNodeList(childNode, nodeId, executionId, match);
        nodeList.addAll(childrenNodeList);
        return nodeList;
    }

    /**
     * 获取最后一个节点
     *
     * @param n
     * @return
     */
    private static Node getFinalChildrenNode(Node n) {
        List<Node> nodeList = getChildrenNodeListSameBranch(n);
        return nodeList.get(nodeList.size() - 1);
    }

    /**
     * 获取最后一个节点
     *
     * @param n
     * @return
     */
    public static List<Node> getChildrenNodeListSameBranch(Node n) {

        List<Node> nodeList = new ArrayList<>();
        nodeList.add(n);


        while (true) {
            Node node = nodeList.get(nodeList.size() - 1);
            Node c = node.getChildNode();

            if (isNode(c)) {
                nodeList.add(c);
            } else {
                break;
            }
        }
        return nodeList;
    }

    /**
     * 查询所有的上级节点列表
     * @param node 对应的节点
     * @param nodeId 要查询的节点id
     * @param resultNodeList 承载结果的节点列表
     * @param parentIsGatewayNode 上级节点是否是网关节点
     * @return 是否找到匹配的
     */
    public static boolean getParentNodeUntilRoot(final Node node, final String nodeId,List<Node> resultNodeList,
                                              boolean parentIsGatewayNode) {
        if (!isNode(node)) {
            return false;
        }
        if (StrUtil.equals(node.getId(), nodeId)) {
            return true;
        }

        if(NodeTypeEnum.getByValue(node.getType()).getBranch()){
            GatewayNode gatewayNode = (GatewayNode) node;
            //条件分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            if(CollUtil.isNotEmpty(branchs)){
                for (Node branch : branchs) {
                    boolean b = getParentNodeUntilRoot(branch, nodeId, resultNodeList, true);
                    if(b){
                        node.setMarkIsBranchNode(parentIsGatewayNode);
                        //找到匹配的了
                        gatewayNode.setMarkIsBranchNode(true);
                        resultNodeList.add(node);
                        return true;
                    }
                }
            }
        }
        boolean b = getParentNodeUntilRoot(node.getChildNode(), nodeId, resultNodeList, parentIsGatewayNode);
        if(b){
            node.setMarkIsBranchNode(parentIsGatewayNode);
            resultNodeList.add(node);
        }
        return b;

    }


    /**
     * 获取父级节点
     *
     * @param node
     * @param nodeId
     * @param containEmptyNode
     * @return
     */
    public static Node getParentNode(Node node, String nodeId, boolean containEmptyNode) {

        if (!isNode(node)) {
            return null;
        }


        Node childNode = node.getChildNode();

        if (isNode(childNode) && StrUtil.equals(childNode.getId(), nodeId)) {
            childNode.setMarkIsBranchNode(false);
            return node;
        }

        Integer type = node.getType();

        if (NodeTypeEnum.getByValue(type).getBranch()) {

            GatewayNode gatewayNode = (GatewayNode) node;

            //条件分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {

                if (containEmptyNode) {
                    if (isNode(branch) && StrUtil.equals(branch.getId(), nodeId)) {
                        node.setMarkIsBranchNode(true);

                        return node;
                    }
                    Node parentNode = getParentNode(branch, nodeId, containEmptyNode);
                    if (parentNode != null) {
                        parentNode.setMarkIsBranchNode(true);
                        return parentNode;
                    }
                    continue;
                }

                Node children = branch.getChildNode();

                if (isNode(children) && StrUtil.equals(children.getId(), nodeId)) {
                    node.setMarkIsBranchNode(true);

                    return node;
                }
                Node parentNode = getParentNode(children, nodeId, containEmptyNode);
                if (parentNode != null) {
                    parentNode.setMarkIsBranchNode(true);

                    return parentNode;
                }

            }
        }

        return getParentNode(childNode, nodeId, containEmptyNode);
    }

    public static Node getNode(Node node, String nodeId, boolean containEmptyNode) {

        if (!isNode(node)) {
            return null;
        }


        if (StrUtil.equals(node.getId(), nodeId)) {
            return node;
        }
        Node childNode = node.getChildNode();

        Integer type = node.getType();

        if (NodeTypeEnum.getByValue(type).getBranch()) {

            GatewayNode gatewayNode = (GatewayNode) node;

            //条件分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {

                if (containEmptyNode) {

                    Node parentNode = getNode(branch, nodeId, containEmptyNode);
                    if (parentNode != null) {
                        return parentNode;
                    }
                    continue;
                }

                Node children = branch.getChildNode();

                Node parentNode = getNode(children, nodeId, containEmptyNode);
                if (parentNode != null) {
                    return parentNode;
                }

            }
        }

        return getNode(childNode, nodeId, containEmptyNode);
    }

    /**
     * 初始化nodeId
     *
     * @param node
     */
    public static void initRandomNodeId(Node node) {

        if (!isNode(node)) {
            return;
        }

        node.setTempId(IdUtil.fastSimpleUUID());

        Integer type = node.getType();

        Node childNode = node.getChildNode();


        if (NodeTypeEnum.getByValue(type).getBranch()) {

            GatewayNode gatewayNode = (GatewayNode) node;

            //条件分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                Node children = branch.getChildNode();

                initRandomNodeId(children);

            }
        }

        initRandomNodeId(childNode);

    }


    /**
     * 获取指定节点的下一个节点
     *
     * @param node
     * @param currentNodeId
     * @param parentBranchNextNode
     * @return
     */
    public static Node getNextNodeById(Node node, String currentNodeId, Node parentBranchNextNode) {
        if (!isNode(node)) {
            return null;
        }
        Node childNode = node.getChildNode();
        if (StrUtil.equals(currentNodeId, node.getId())) {

            if (isNode(childNode)) {
                return childNode;
            }
            return parentBranchNextNode;
        }

        if (NodeTypeEnum.getByValue(node.getType()).getBranch()) {
            GatewayNode gatewayNode = (GatewayNode) node;

            //条件分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                Node children = branch.getChildNode();

                return getNextNodeById(children, currentNodeId, isNode(childNode) ? childNode : parentBranchNextNode);

            }
        }


        return getNextNodeById(childNode, currentNodeId, parentBranchNextNode);
    }

    /**
     * 添加结束节点
     *
     * @param node
     */
    public static void addEndNode(Node node) {
        Node children = node.getChildNode();
        if (isNode(children)) {
            addEndNode(children);
        } else {
            Node end = new EndNode();
            end.setId(FlyFlowConstant.VariableKey.END_NODE_ID);
            end.setType(NodeTypeEnum.END.getValue());
            end.setNodeName("结束节点");
            end.setParentId(node.getId());
            node.setChildNode(end);
        }

    }


    public static boolean isNode(Node childNode) {
        if (childNode != null && StrUtil.isNotBlank(childNode.getId())) {
            return true;
        }
        return false;
    }


    /**
     * 处理父级id
     *
     * @param node
     */
    public static void handleParentId(Node node, String parentId) {
        if (!isNode(node)) {
            return;
        }
        node.setParentId(parentId);
        node.setTempId(StrUtil.format("{}|{}", node.getId(), IdUtil.fastSimpleUUID()));
        Integer type = node.getType();


        if (NodeTypeEnum.getByValue(type).getBranch()) {
            GatewayNode gatewayNode = (GatewayNode) node;

            //分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                branch.setParentId(node.getId());
                Node children = branch.getChildNode();
                handleParentId(children, branch.getId());
            }

        }

        handleParentId(node.getChildNode(), node.getId());

    }

    /**
     * 判断是否是同一个节点 主要是针对发起人节点
     *
     * @param nodeId1
     * @param nodeId2
     * @return
     */
    public static boolean isSameNode(String nodeId1, String nodeId2) {
        if (StrUtil.equals(nodeId1, nodeId2)) {
            return true;
        }
        if (StrUtil.startWith(nodeId1, FlyFlowConstant.VariableKey.START_NODE) && StrUtil.startWith(nodeId2,
                FlyFlowConstant.VariableKey.START_NODE)) {
            return true;
        }
        return false;
    }

    private static boolean checkMatch(Node rootNode,String parentNodeId,String parentExecutionId){
        log.info("-------------------------------BEGIN--------------------------------");

        log.info("rootNodeId:{} rootNodeName:{} parentNodeId:{} parentExecutionId:{}",rootNode.getId(),rootNode.getNodeName(),
                parentNodeId,
                parentExecutionId);

        try {
            boolean b = !(Convert.toBool(rootNode.isRemarkedAtNodeShow(), false));
            log.info("rootNode.isRemarkedAtNodeShow:{}",rootNode.isRemarkedAtNodeShow());
            if(!b){
                return false;
            }
            boolean sameNode = isSameNode(parentNodeId, rootNode.getId());
            log.info("sameNode:{}",sameNode);
            if(!sameNode){
                return false;
            }
            boolean sameExecution = StrUtil.equals(rootNode.getExecutionId(), parentExecutionId);
            log.info("sameExecution:{}  {}",sameExecution,rootNode.getExecutionId());

            if(!sameExecution){
                return false;
            }
            Node childNode = rootNode.getChildNode();
            boolean childNodeEmpty = !isNode(childNode) || StrUtil.isBlank(childNode.getExecutionId());

            log.info("childNodeEmptye:{}  isNode(childNode) {}  childNodeExecutionId:{}" ,childNodeEmpty,
                    isNode(childNode),childNode.getExecutionId());

            return childNodeEmpty;
        } finally {
            log.info("-------------------------------END--------------------------------");
        }
    }

    /**
     * 节点跳转之后处理子级
     *
     * @param rootNode           根节点  被驳回节点
     * @param parentNodeId           上级节点id
     * @param parentExecutionId
     * @param currentNode        当前节点  要驳回的节点
     * @param revoked            是否撤回
     * @param gatewayExecutionId 要设置下级节点的网关节点 主要是针对跨网关驳回的情况 比如 条件分支
     */
    public static void handleChildrenAfterJump(Node rootNode, String parentNodeId, String parentExecutionId,
                                               Node currentNode, boolean revoked,
                                               final String gatewayExecutionId) {
        if (!isNode(rootNode)) {
            return;
        }
        Node childNode = rootNode.getChildNode();


        //不是被标记的 （是root节点 或者节点id完全一致）
        if (checkMatch(rootNode, parentNodeId, parentExecutionId)) {
            if (revoked) {
                //如果是撤回 则需要将c下面的所有节点标记getChildrenNodeList()
                setChildNodeRemarkdNodeShow(rootNode);

            }


            if (StrUtil.isNotBlank(gatewayExecutionId)) {
                rootNode.setChildNode(null);

            } else {
                //未经过网关节点--在同一个分支
                rootNode.setChildNode(currentNode);
            }

            return;
        }

        Integer type = rootNode.getType();


        if (NodeTypeEnum.getByValue(type).getBranch()) {

            GatewayNode gatewayNode = (GatewayNode) rootNode;
            List<Node> branchs = gatewayNode.getConditionNodes();

            if (CollUtil.isNotEmpty(branchs)) {

                //分支
                for (Node branch : branchs) {

                    Node children = branch.getChildNode();
                    handleChildrenAfterJump(children, parentNodeId, parentExecutionId, currentNode, revoked, gatewayExecutionId);

                }
            }

            log.info("网关节点的节点id：{} 名称：{} 执行id： {} 参数传递的执行id ：{}", gatewayNode.getId(),gatewayNode.getNodeName(),
                    gatewayNode.getExecutionId(),
                    gatewayExecutionId);
            //找到网关节点 并且网关节点没有执行过
            if (StrUtil.isNotBlank(gatewayExecutionId) && StrUtil.equals(gatewayExecutionId, gatewayNode.getExecutionId())) {
                gatewayNode.setChildNode(currentNode);
            }
        }

        handleChildrenAfterJump(childNode, parentNodeId, parentExecutionId, currentNode, revoked, gatewayExecutionId);

    }

    /**
     * 查找指定类型节点id
     *
     * @param node
     * @return
     */
    public static List<String> selectId(Node node, int tp) {

        List<String> list = new ArrayList();

        if (!isNode(node)) {
            return list;
        }

        Integer type = node.getType();


        if (type == tp) {

            SubProcessNode subProcessNode = (SubProcessNode) node;

            list.add(subProcessNode.getSubFlowId());
        }

        if (NodeTypeEnum.getByValue(type).getBranch()) {

            GatewayNode gatewayNode = (GatewayNode) node;

            //条件分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                Node children = branch.getChildNode();
                List<String> strings = selectSubProcessId(children);
                list.addAll(strings);
            }
        }

        List<String> next = selectSubProcessId(node.getChildNode());
        list.addAll(next);
        return list;
    }


    /**
     * 查找子流程id
     *
     * @param node
     * @return
     */
    public static List<String> selectSubProcessId(Node node) {
        return selectId(node, NodeTypeEnum.SUB_PROCESS.getValue().intValue());
    }

    /**
     * 需要发起人选择用户的节点
     *
     * @param node
     * @return map key:其他节点 value：可以指定人员的节点
     */
    public static Map<String, List<SelectUserNodeConfigDto>> selectUserNodeId(Node node) {
        Map<String, List<SelectUserNodeConfigDto>> map = new HashMap<>();

        if (!isNode(node)) {
            return map;
        }

        Integer type = node.getType();


        if (type == NodeTypeEnum.APPROVAL.getValue().intValue() || type == NodeTypeEnum.HANDLE.getValue().intValue() || type == NodeTypeEnum.CLAIM.getValue().intValue()) {
            List<Node> fromOtherNodeList = null;
            Integer assignedType = null;
             FromOtherNodeScope fromOtherNodeScope =null;
            if (node instanceof HandleNode) {
                HandleNode handleNode = (HandleNode) node;

                fromOtherNodeList = handleNode.getFromOtherNodeList();
                assignedType = handleNode.getAssignedType();
                  fromOtherNodeScope = handleNode.getFromOtherNodeScope();
            }

            if (node instanceof ClaimNode) {
                ClaimNode claimNode = (ClaimNode) node;

                fromOtherNodeList = claimNode.getFromOtherNodeList();
                assignedType = claimNode.getAssignedType();
                  fromOtherNodeScope = claimNode.getFromOtherNodeScope();

            }


            boolean selfSelect =
                    assignedType == FlyFlowConstant.AssignedTypeClass.OTHER_NODE_SELECT;
            if (selfSelect) {
                for (Node s : fromOtherNodeList) {
                    List<SelectUserNodeConfigDto> list = map.get(s.getId());
                    if (list == null) {
                        list = new ArrayList<>();
                    }
                    SelectUserNodeConfigDto selectUserNodeConfigDto=new SelectUserNodeConfigDto();
                    selectUserNodeConfigDto.setNodeId(node.getId());
                    selectUserNodeConfigDto.setScopeConfig(fromOtherNodeScope);
                    list.add(selectUserNodeConfigDto );
                    map.put(s.getId(), list);
                }
            }
        }


        if (NodeTypeEnum.getByValue(type).getBranch()) {

            GatewayNode gatewayNode = (GatewayNode) node;

            //条件分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                Node children = branch.getChildNode();
                Map<String, List<SelectUserNodeConfigDto>> cMap = selectUserNodeId(children);

                for (Map.Entry<String, List<SelectUserNodeConfigDto>> entry : cMap.entrySet()) {
                    String key = entry.getKey();
                    List<SelectUserNodeConfigDto> value = entry.getValue();
                    if (CollUtil.isEmpty(value)) {
                        continue;
                    }
                    List<SelectUserNodeConfigDto> list = map.get(key);
                    if (list == null) {
                        map.put(key, value);
                    } else {
                        list.addAll(value);
                        map.put(key, list);

                    }
                }

            }
        }

        Map<String, List<SelectUserNodeConfigDto>> cMap = selectUserNodeId(node.getChildNode());
        for (Map.Entry<String, List<SelectUserNodeConfigDto>> entry : cMap.entrySet()) {
            String key = entry.getKey();
            List<SelectUserNodeConfigDto> value = entry.getValue();
            if (CollUtil.isEmpty(value)) {
                continue;
            }
            List<SelectUserNodeConfigDto> list = map.get(key);
            if (list == null) {
                map.put(key, value);
            } else {
                list.addAll(value);
                map.put(key, list);

            }
        }
        return map;
    }

}
