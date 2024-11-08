package cc.flyflow.biz.utils;

import cc.flyflow.biz.constants.ProcessInstanceNodeRecordStatusEnum;
import cc.flyflow.biz.entity.ProcessInstanceNodeRecord;
import cc.flyflow.biz.service.IProcessInstanceNodeRecordService;
import cc.flyflow.biz.vo.NodeLinkDto;
import cc.flyflow.biz.vo.node.NodeImageVO;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.NodeTypeEnum;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.Refuse;
import cc.flyflow.common.dto.flow.node.ApproveNode;
import cc.flyflow.common.dto.flow.node.EmptyNode;
import cc.flyflow.common.dto.flow.node.GatewayNode;
import cc.flyflow.common.dto.flow.node.RouteNode;
import cc.flyflow.common.utils.NodeUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class NodeImageUtil {

    public static final int POSITION_WIDTH = 150;
    public static final int POSITION_HEIGHT = 150;


    /**
     * 添加聚合网关节点
     *
     * @param node
     */
    public static void addMergeGatewayNode(Node node) {
        if (!NodeUtil.isNode(node)) {
            return;
        }

        addMergeGatewayNode(node.getChildNode());

        Integer type = node.getType();
        if (NodeTypeEnum.getByValue(type).getBranch()) {
            GatewayNode gatewayNode = (GatewayNode) node;
            List<Node> conditionNodes = gatewayNode.getConditionNodes();
            for (Node conditionNode : conditionNodes) {
                addMergeGatewayNode(conditionNode.getChildNode());
            }
            Node childNode = node.getChildNode();
            {
                Node end = new Node();
                end.setId(IdUtil.fastSimpleUUID());
                end.setType(NodeTypeEnum.MERGE_GATEWAY.getValue());
                end.setNodeName("聚合网关节点");
                end.setParentId(node.getId());
                end.setChildNode(childNode);
                node.setChildNode(end);
            }
        }


    }


    /**
     * 初始化坐标位置
     *
     * @param node
     * @param processInstanceId
     * @return
     */
    public static NodeImageVO initPosition(Node node, String processInstanceId) {
        addMergeGatewayNode(node);
        //初始化各个分支下的各个子级最大数量
        initNum(node);
        //初始化X坐标
        initXPosition(node, 0);
        //初始化Y坐标
        initYPosition(node, 200);


        IProcessInstanceNodeRecordService processNodeRecordService = SpringUtil.getBean(IProcessInstanceNodeRecordService.class);
        //获取所有执行的节点
        List<ProcessInstanceNodeRecord> processNodeRecordList = processNodeRecordService

                .list(QueryWrapper.create()  .eq(ProcessInstanceNodeRecord::getProcessInstanceId, processInstanceId)
                        .in(ProcessInstanceNodeRecord::getStatus,
                                CollUtil.newArrayList(ProcessInstanceNodeRecordStatusEnum.JXZ.getValue(),
                                        ProcessInstanceNodeRecordStatusEnum.YJS.getValue(),
                                        ProcessInstanceNodeRecordStatusEnum.YCX.getValue()
                                )));


        List<NodeImageVO.Node> nodeShowList = getNodeShowList(node, processNodeRecordList);

        List<NodeLinkDto> nodeLinkDtoList = buildLinkList(node, null, true);
        List<NodeImageVO.Edge> edges = new ArrayList<>();
        for (NodeLinkDto nodeLinkDto : nodeLinkDtoList) {
            NodeImageVO.Edge edge =
                    NodeImageVO.Edge.builder().sourceNodeId(nodeLinkDto.getPrevNodeId())
                            .targetNodeId(nodeLinkDto.getNextNodeId())
                            .text(nodeLinkDto.getText())
                            .properties(nodeLinkDto.getProperties())
                            .type("process").build();
            String sourceNodeId = edge.getSourceNodeId();
            String targetNodeId = edge.getTargetNodeId();
            NodeImageVO.Node sourceNode = nodeShowList.stream().filter(w -> w.getId().equals(sourceNodeId)).findFirst().get();
            NodeImageVO.Node targetNode =
                    nodeShowList.stream().filter(w -> w.getId().equals(targetNodeId)).findFirst().get();

            {
                buildLinkPoint(sourceNode, targetNode, edge, nodeShowList);


            }

            edges.add(edge);
        }


        return NodeImageVO.builder().nodes(nodeShowList).edges(edges).build();
    }

    private static void buildLinkPoint(NodeImageVO.Node sourceNode, NodeImageVO.Node targetNode,
                                       NodeImageVO.Edge edge, List<NodeImageVO.Node> nodeList) {
        if (sourceNode.getY() != targetNode.getY().intValue()) {


            List<NodeImageVO.EdgePoint> pointsList = new ArrayList<>();

            if (sourceNode.getY() < targetNode.getY()) {
                //左上--右下


                NodeImageVO.EdgePoint sourceEdgePoint = new NodeImageVO.EdgePoint();
                NodeImageVO.EdgePoint targetEdgePoint = new NodeImageVO.EdgePoint();
                NodeImageVO.EdgePoint centerEdgePoint = new NodeImageVO.EdgePoint();

                {
                    sourceEdgePoint.setX(sourceNode.getX() + 50);

                    //开始节点
                    if (sourceNode.getId().equals(FlyFlowConstant.VariableKey.START_NODE)) {
                        sourceEdgePoint.setX(sourceNode.getX() + 35);
                    }
                    //网关
                    if (StrUtil.equals("flyflowDiamond", sourceNode.getType())) {
                        sourceEdgePoint.setX(sourceNode.getX() + 30);
                    }

                    sourceEdgePoint.setY(sourceNode.getY());
                }

                {
                    targetEdgePoint.setX(targetNode.getX() + 10);


                    targetEdgePoint.setY(targetNode.getY() - 25);

                    //网关
                    if (StrUtil.equals("flyflowDiamond", targetNode.getType())) {

                        targetEdgePoint.setY(targetNode.getY() - 50);
                    }
                }

                {
                    centerEdgePoint.setX(targetEdgePoint.getX());


                    centerEdgePoint.setY(sourceEdgePoint.getY());

                }

                //判断是否有交集
                boolean crossNode1 = isCrossNode(nodeList, sourceEdgePoint.getX() + 1, sourceEdgePoint.getY() + 1,
                        centerEdgePoint.getX() - 1,
                        centerEdgePoint.getY() - 1);
                log.info("是否有交集1：{}  {} {}", sourceNode.getText(), targetNode.getText(), crossNode1);

                boolean crossNode2 = isCrossNode(nodeList, centerEdgePoint.getX() + 1, centerEdgePoint.getY() + 1,
                        targetEdgePoint.getX() - 1,
                        targetEdgePoint.getY() - 1);
                log.info("是否有交集2：{}  {} {}", sourceNode.getText(), targetNode.getText(), crossNode2);

                if (crossNode1 || crossNode2) {

                    {
                        sourceEdgePoint.setX(sourceNode.getX());
                        sourceEdgePoint.setY(sourceNode.getY() + 25);

                        //开始节点
                        if (sourceNode.getId().equals(FlyFlowConstant.VariableKey.START_NODE)) {
                            sourceEdgePoint.setY(sourceNode.getY() + 25);
                        }
                        //网关
                        if (StrUtil.equals("flyflowDiamond", sourceNode.getType())) {

                            sourceEdgePoint.setY(sourceNode.getY() + 50);
                        }

                    }

                    {
                        targetEdgePoint.setX(targetNode.getX() - 40);


                        targetEdgePoint.setY(targetNode.getY());

                        //网关
                        if (StrUtil.equals("flyflowDiamond", targetNode.getType())) {

                            targetEdgePoint.setX(targetNode.getX() - 25);
                        }
                    }

                    {
                        centerEdgePoint.setX(sourceEdgePoint.getX());


                        centerEdgePoint.setY(targetEdgePoint.getY());

                    }

                }
                pointsList.add(sourceEdgePoint);
                pointsList.add(centerEdgePoint);
                pointsList.add(targetEdgePoint);
            }
            if (sourceNode.getY() > targetNode.getY()) {
                //左下--右上


                NodeImageVO.EdgePoint sourceEdgePoint = new NodeImageVO.EdgePoint();
                NodeImageVO.EdgePoint targetEdgePoint = new NodeImageVO.EdgePoint();
                NodeImageVO.EdgePoint centerEdgePoint = new NodeImageVO.EdgePoint();

                {
                    sourceEdgePoint.setX(sourceNode.getX() + 50);

                    //开始节点
                    if (sourceNode.getId().equals(FlyFlowConstant.VariableKey.START_NODE)) {
                        sourceEdgePoint.setX(sourceNode.getX() + 35);
                    }
                    //网关
                    if (StrUtil.equals("flyflowDiamond", sourceNode.getType())) {

                        sourceEdgePoint.setX(sourceNode.getX() + 30);
                    }

                    sourceEdgePoint.setY(sourceNode.getY());
                }

                {
                    targetEdgePoint.setX(targetNode.getX() + 10);


                    targetEdgePoint.setY(targetNode.getY() + 25);

                    //网关
                    if (StrUtil.equals("flyflowDiamond", targetNode.getType())) {

                        targetEdgePoint.setY(targetNode.getY() + 50);
                    }
                }

                {
                    centerEdgePoint.setX(targetEdgePoint.getX());


                    centerEdgePoint.setY(sourceEdgePoint.getY());
                }


                //判断是否有交集
                boolean crossNode3 = isCrossNode(nodeList, sourceEdgePoint.getX() + 1, sourceEdgePoint.getY(),
                        centerEdgePoint.getX() - 1,
                        centerEdgePoint.getY());
                log.info("是否有交集3：{}  {} {}", sourceNode.getText(), targetNode.getText(), crossNode3);

                boolean crossNode4 = isCrossNode(nodeList, centerEdgePoint.getX(), centerEdgePoint.getY() - 1,
                        targetEdgePoint.getX(),
                        targetEdgePoint.getY() + 1);
                log.info("是否有交集4：{}  {} {}", sourceNode.getText(), targetNode.getText(), crossNode4);

                if (crossNode3 || crossNode4) {

                    {
                        sourceEdgePoint.setX(sourceNode.getX());
                        sourceEdgePoint.setY(sourceNode.getY() - 25);

                        //开始节点
                        if (sourceNode.getId().equals(FlyFlowConstant.VariableKey.START_NODE)) {
                            sourceEdgePoint.setY(sourceNode.getY() - 25);
                        }
                        //网关
                        if (StrUtil.equals("flyflowDiamond", sourceNode.getType())) {

                            sourceEdgePoint.setY(sourceNode.getY() - 50);
                        }

                    }

                    {
                        targetEdgePoint.setX(targetNode.getX() - 40);


                        targetEdgePoint.setY(targetNode.getY());

                        //网关
                        if (StrUtil.equals("flyflowDiamond", targetNode.getType())) {

                            targetEdgePoint.setX(targetNode.getX() - 25);
                        }
                    }

                    {
                        centerEdgePoint.setX(sourceEdgePoint.getX());


                        centerEdgePoint.setY(targetEdgePoint.getY());

                    }
                }

                pointsList.add(sourceEdgePoint);

                pointsList.add(centerEdgePoint);
                pointsList.add(targetEdgePoint);
            }
//            edge.setPointsList(pointsList);


        }
    }

    /**
     * 判断线段是否和索引节点有相交的
     *
     * @param nodeList
     * @param x1
     * @param y1
     * @param x2
     * @param y2
     * @return
     */
    private static boolean isCrossNode(List<NodeImageVO.Node> nodeList, double x1, double y1, double x2, double y2) {
        //判断是否相交
        for (NodeImageVO.Node node : nodeList) {
            boolean lineIntersectRectangle = DataUtil.isLineIntersectRectangle(x1, y1, x2, y2,
                    node.getX() - node.getWidth() / 2,
                    node.getY() - node.getHeight() / 2,

                    node.getX() + node.getWidth() / 2,
                    node.getY() + node.getHeight() / 2

            );
            if (lineIntersectRectangle) {
                return true;
            }

        }
        return false;
    }

    public static List<NodeImageVO.Node> getNodeShowList(Node node, List<ProcessInstanceNodeRecord> processNodeRecordList) {
        List<NodeImageVO.Node> list = new ArrayList<>();
        if (!NodeUtil.isNode(node)) {
            return list;
        }

        //找到执行的节点
        List<ProcessInstanceNodeRecord> runNodeList = processNodeRecordList.stream()
                .filter(w ->
                        StrUtil.equals(w.getNodeId(), node.getId())
                                ||
                                (StrUtil.startWith(node.getId(), FlyFlowConstant.VariableKey.START_NODE)
                                        && w.getNodeId().startsWith(FlyFlowConstant.VariableKey.START_NODE)
                                )
                ).sorted(new Comparator<ProcessInstanceNodeRecord>() {
                    @Override
                    public int compare(ProcessInstanceNodeRecord o1, ProcessInstanceNodeRecord o2) {
                        long l1 = o1.getCreateTime().getTime();
                        long l2 = o2.getCreateTime().getTime();
                        return l1 > l2 ? 1 : -1;
                    }
                }).collect(Collectors.toList());
        int status = ProcessInstanceNodeRecordStatusEnum.WKS.getValue();
        if (!runNodeList.isEmpty()) {
            status = runNodeList.get(0).getStatus();
        }


        NodeImageVO.Node imageVO = NodeImageVO.Node.builder()
                .text(node instanceof EmptyNode ? node.getPlaceHolder() : node.getNodeName())
                .id(node.getId())
                .type("cxygzlRect")
                .x(node.getXPosition())
                .y(node.getYPosition())
                .width(100)
                .height(50)
                .properties(Dict.create()
                        .set("status", status))
                .build();
        if (NodeTypeEnum.getByValue(node.getType()).getBranch() || node.getType() == NodeTypeEnum.MERGE_GATEWAY.getValue().intValue()) {
            imageVO.setType("flyflowDiamond");
            imageVO.setWidth(60);
            imageVO.setHeight(100);
        }
        if (node.getType() == NodeTypeEnum.ROOT.getValue().intValue() || node.getType() == NodeTypeEnum.END.getValue().intValue()) {
            imageVO.setType("cxygzlCircle");
            imageVO.setWidth(50);
            imageVO.setHeight(50);
        }
        list.add(imageVO);


        Integer type = node.getType();


        if (NodeTypeEnum.getByValue(type).getBranch()) {

            GatewayNode gatewayNode = (GatewayNode) node;

            List<Node> conditionNodes = gatewayNode.getConditionNodes();
            for (Node conditionNode : conditionNodes) {
                List<NodeImageVO.Node> nodeShowList = getNodeShowList(conditionNode, processNodeRecordList);
                list.addAll(nodeShowList);
            }


        }
        List<NodeImageVO.Node> nodeShowList = getNodeShowList(node.getChildNode(), processNodeRecordList);
        list.addAll(nodeShowList);
        return list;
    }

    public static void initYPosition(Node node, int p) {
        if (!NodeUtil.isNode(node)) {
            return;
        }

        node.setYPosition(p);


        Integer type = node.getType();


        if (NodeTypeEnum.getByValue(type).getBranch()) {
            GatewayNode gatewayNode = (GatewayNode) node;

            List<Node> conditionNodes = gatewayNode.getConditionNodes();

            int max = 1;

            for (Node conditionNode : conditionNodes) {

                // initYPosition(conditionNode, p + 1);

                List<Node> childrenNodeList = NodeUtil.getChildrenNodeListSameBranch(conditionNode);
                int sum = childrenNodeList.stream().filter(w -> w.getContainBranchNum() != null).mapToInt(w -> w.getContainBranchNum()).sum();
                max = Math.max(max, sum);
            }

            int h = max * POSITION_HEIGHT;

            int size = conditionNodes.size();
            if (size % 2 == 0) {
                //偶数
                int index = 0;
                for (Node conditionNode : conditionNodes) {

                    if (size / 2 <= index) {
                        int p1 = p + h / 2 + (h * ((size - index - 1)));
                        log.info(" 1  index={} p={}", index, p1);
                        initYPosition(conditionNode, p1);

                    } else {
                        int p1 = p - h / 2 - (h * ((size / 2 - index - 1)));
                        log.info("2  index={} p={}", index, p1);

                        initYPosition(conditionNode, p1);

                    }


                    index++;

                }
            } else {
                //奇数
                int index = 1;
                for (Node conditionNode : conditionNodes) {

                    int p1 = p - (h * ((size + 1) / 2 - index));
                    log.info("分支：{} Y坐标：{} 索引:{}", conditionNode.getNodeName(), p1, index);

                    initYPosition(conditionNode, p1);


                    index++;

                }
            }


        }
        initYPosition(node.getChildNode(), p);
    }


    public static void initXPosition(Node node, int p) {

        if (!NodeUtil.isNode(node)) {
            return;
        }

        node.setXPosition((p + 1) * POSITION_WIDTH);


        Integer type = node.getType();


        if (NodeTypeEnum.getByValue(type).getBranch()) {

            GatewayNode gatewayNode = (GatewayNode) node;

            List<Node> conditionNodes = gatewayNode.getConditionNodes();

            for (Node conditionNode : conditionNodes) {

                initXPosition(conditionNode, p + 1);

            }


        }
        initXPosition(node.getChildNode(), p + (node.getContainNodeNum() == null ? 1 : node.getContainNodeNum()));

    }

    public static void initNum(Node node) {
        if (!NodeUtil.isNode(node)) {
            return;
        }

        Integer type = node.getType();


        if (NodeTypeEnum.getByValue(type).getBranch()) {
            int maxNum = 0;
            int maxBranchNum = 0;

            GatewayNode gatewayNode = (GatewayNode) node;


            List<Node> conditionNodes = gatewayNode.getConditionNodes();
            for (Node conditionNode : conditionNodes) {


                initNum(conditionNode.getChildNode());

                {
                    List<Node> childrenNodeList = NodeUtil.getChildrenNodeListSameBranch(conditionNode);

                    int sum = childrenNodeList.stream().mapToInt(w ->
                            w.getContainNodeNum() == null ? 1 : (w.getContainNodeNum())
                    ).sum() + 1;
                    maxNum = Math.max(maxNum, sum);
                }
                {
                    List<Node> childrenNodeList = NodeUtil.getChildrenNodeListSameBranch(conditionNode);
                    int sum = childrenNodeList.stream().filter(w -> w.getContainBranchNum() != null).mapToInt(w -> w.getContainBranchNum()).sum();

                    maxBranchNum = Math.max(maxBranchNum, sum);
                }
            }
            node.setContainNodeNum(maxNum);
            node.setContainBranchNum(maxBranchNum + conditionNodes.size());
            log.info("分支:{} 最大子级数量:{} 最大分支数量:{}", node.getNodeName(), maxNum, node.getContainBranchNum());

        }
        initNum(node.getChildNode());

    }


    /**
     * 创建节点连线集合
     *
     * @param node
     * @param parentBranchNextNode
     * @param effect
     * @return
     */
    public static List<NodeLinkDto> buildLinkList(Node node, Node parentBranchNextNode, boolean effect) {
        List<NodeLinkDto> list = new ArrayList();

        if (!cc.flyflow.common.utils.NodeUtil.isNode(node)) {
            return list;
        }


        Integer type = node.getType();

        if (type.intValue() == NodeTypeEnum.ROUTE.getValue()) {
            //路由分支

            RouteNode routeNode = (RouteNode) node;

            List<EmptyNode> routeList = routeNode.getList();
//            for (Node n : routeList) {
//                NodeLinkDto build = NodeLinkDto.builder()
//                        .prevId(node.getTempId())
//                        .prevNodeId(node.getId())
//                        .prevName(node.getNodeName())
//                        .nextId("")
//                        .nextNodeId(n.getNodeId())
//                        .nextName("").build();
//                list.add(build);
//            }

        }

        Node childNode = node.getChildNode();

        if (!NodeTypeEnum.getByValue(type).getBranch()) {

            if (cc.flyflow.common.utils.NodeUtil.isNode(childNode) && !StrUtil.equals(node.getId(), childNode.getId())) {
                NodeLinkDto build = NodeLinkDto.builder()
                        .prevId(node.getTempId())
                        .prevNodeId(node.getId())
                        .prevName(node.getNodeName())
                        .nextId(childNode.getTempId())
                        .nextNodeId(childNode.getId())
                        .nextName(childNode.getNodeName()).build();
                list.add(build);
            } else if (parentBranchNextNode != null && !StrUtil.equals(node.getId(), parentBranchNextNode.getId())) {
                NodeLinkDto build = NodeLinkDto.builder()
                        .prevId(node.getTempId())
                        .prevNodeId(node.getId())
                        .prevName(node.getNodeName())
                        .nextId(parentBranchNextNode.getTempId())
                        .nextNodeId(parentBranchNextNode.getId())
                        .nextName(parentBranchNextNode.getNodeName())
                        .build();
                list.add(build);
            }
            if (node instanceof ApproveNode) {
                //添加拒绝之后的驳回连线
                ApproveNode approveNode = (ApproveNode) node;
                Refuse refuse = approveNode.getRefuse();
                if (refuse != null) {
                    String handler = refuse.getHandler();
                    if (StrUtil.equals(handler, FlyFlowConstant.UserTaskRefuseHandler.TO_NODE)) {
                        String targetKey = refuse.getNodeId();
                        if (StrUtil.startWith(targetKey, FlyFlowConstant.VariableKey.START_NODE)) {
                            targetKey = FlyFlowConstant.VariableKey.START_NODE;
                        }
                        NodeLinkDto build = NodeLinkDto.builder()
                                .prevId(node.getTempId())
                                .prevNodeId(node.getId())
                                .prevName(node.getNodeName())
                                .nextId(targetKey)
                                .nextNodeId(targetKey)
                                .text("拒绝")
                                .properties(Dict.create().set("refuse", true))
                                .build();
                        list.add(build);
                    }
                }
            }
        } else {

            GatewayNode gatewayNode = (GatewayNode) node;

            //条件分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                // Node children = branch.getChildNode();

                //记录节点和分支下的节点数据
                NodeLinkDto build = NodeLinkDto.builder()
                        .prevId(node.getTempId())
                        .prevNodeId(node.getId())
                        .prevName(node.getNodeName())
                        .nextId(branch.getTempId())
                        .nextNodeId(branch.getId())
                        .nextName(branch.getNodeName())
                        .text(branch.getPlaceHolder())
                        .build();
                list.add(build);


                List<NodeLinkDto> dtoList = buildLinkList(branch, NodeUtil.isNode(childNode) ? childNode : parentBranchNextNode, true);
                list.addAll(dtoList);
            }
        }

        List<NodeLinkDto> dtoList = buildLinkList(childNode, parentBranchNextNode, !NodeTypeEnum.getByValue(type).getBranch());
        list.addAll(dtoList);
        return list;
    }


}
