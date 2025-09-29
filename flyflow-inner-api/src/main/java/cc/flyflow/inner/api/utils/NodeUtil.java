package cc.flyflow.inner.api.utils;

import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cc.flyflow.outer.api.dto.flow.node.EndNode;
import cc.flyflow.outer.api.dto.flow.node.GatewayNode;
import cc.flyflow.outer.api.dto.flow.node.Node;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
public class NodeUtil {

    /**
     * 查询所有的上级节点列表
     *
     * @param node                对应的节点
     * @param nodeId              要查询的节点id
     * @param resultNodeList      承载结果的节点列表
     * @param parentIsGatewayNode 上级节点是否是网关节点
     * @return 是否找到匹配的
     */
    public static boolean getParentNodeUntilRoot(final Node node, final String nodeId, List<Node> resultNodeList,
                                                 boolean parentIsGatewayNode) {
        if (!isNode(node)) {
            return false;
        }
        if (CharSequenceUtil.equals(node.getId(), nodeId)) {
            return true;
        }

        if (NodeTypeEnum.getByValue(node.getType()).getBranch().booleanValue()) {
            GatewayNode gatewayNode = (GatewayNode) node;
            //条件分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            if (CollUtil.isNotEmpty(branchs)) {
                for (Node branch : branchs) {
                    boolean b = getParentNodeUntilRoot(branch, nodeId, resultNodeList, true);
                    if (b) {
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
        if (b) {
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

        if (isNode(childNode) && CharSequenceUtil.equals(childNode.getId(), nodeId)) {
            childNode.setMarkIsBranchNode(false);
            return node;
        }

        Integer type = node.getType();

        if (NodeTypeEnum.getByValue(type).getBranch().booleanValue()) {

            GatewayNode gatewayNode = (GatewayNode) node;

            //条件分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {

                if (containEmptyNode) {
                    if (isNode(branch) && CharSequenceUtil.equals(branch.getId(), nodeId)) {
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

                if (isNode(children) && CharSequenceUtil.equals(children.getId(), nodeId)) {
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
            end.setNodeName(NodeTypeEnum.END.getLabel());
            end.setParentId(node.getId());
            node.setChildNode(end);
        }

    }


    public static boolean isNode(Node childNode) {
        return (childNode != null && CharSequenceUtil.isNotBlank(childNode.getId()));

    }


}
