package cc.flyflow.biz.utils;

import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.entity.ProcessInstanceNodeRecord;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.biz.service.IProcessInstanceNodeRecordService;
import cc.flyflow.biz.service.IProcessService;
import cc.flyflow.biz.vo.NextNodeQueryVO;
import cc.flyflow.inner.api.api.core.BaseApi;
import cc.flyflow.inner.api.convert.MatchConditionConvert;
import cc.flyflow.inner.api.dto.CheckConditionMatchDto;
import cc.flyflow.inner.api.dto.node.*;
import cc.flyflow.inner.api.dto.node.config.Nobody;
import cc.flyflow.inner.api.utils.NodeUtil;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cc.flyflow.outer.api.dto.ProcessInstanceNodeRecordParamDto;
import cc.flyflow.outer.api.dto.flow.HttpSettingData;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.dto.form.UploadValue;
import cc.flyflow.outer.api.dto.node.SelectUserNodeConfigDto;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.UserTaskNobodyStrategyClass.USER_TASK_NOBODY_HANDLER_TO_PASS;
import static cc.flyflow.outer.api.constants.FlyFlowConstant.UserTaskNobodyStrategyClass.USER_TASK_NOBODY_HANDLER_TO_REFUSE;

/**
 * 节点格式化显示工具
 *
 * @author xiaoge
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class BizNodeUtil {
    private static boolean checkMatch(Node rootNode, String parentMainNodeId, String parentMainNodeUniqueId) {


        boolean b = !(Convert.toBool(rootNode.isRemarkedAtNodeShow(), false));
        if (!b) {
            return false;
        }
        boolean sameNode = isSameNode(parentMainNodeId, rootNode.getId());
        if (!sameNode) {
            return false;
        }
        boolean sameExecution = CharSequenceUtil.equals(rootNode.getMainNodeUniqueId(), parentMainNodeUniqueId);

        if (!sameExecution) {
            return false;
        }
        Node childNode = rootNode.getChildNode();
        return !NodeUtil.isNode(childNode) || CharSequenceUtil.isBlank(childNode.getMainNodeUniqueId());


    }


    /**
     * 节点跳转之后处理子级
     *
     * @param rootNode              根节点  被驳回节点
     * @param parentMainNodeId      上级节点id
     * @param parentExecutionId
     * @param currentNode           当前节点  要驳回的节点
     * @param revoked               是否撤回
     * @param outGatewayExecutionId 要设置下级节点的网关节点 主要是针对跨网关驳回的情况 比如 条件分支
     */
    public static void handleChildrenAfterJump(Node rootNode, String parentMainNodeId, String parentMainNodeUniqueId,
                                               Node currentNode, boolean revoked,
                                               final String outGatewayMainNodeUniqueId,
                                               final String outGatewayMainNodeId
    ) {
        if (!NodeUtil.isNode(rootNode)) {
            return;
        }
        Node childNode = rootNode.getChildNode();


        //不是被标记的 （是root节点 或者节点id完全一致）
        if (checkMatch(rootNode, parentMainNodeId, parentMainNodeUniqueId)) {
            if (revoked) {
                //如果是撤回 则需要将c下面的所有节点标记getChildrenNodeList()
                setChildNodeRemarkedNodeShow(rootNode);

            }


            if (CharSequenceUtil.isNotBlank(outGatewayMainNodeUniqueId)) {
                rootNode.setChildNode(null);

            } else {
                //未经过网关节点--在同一个分支
                rootNode.setChildNode(currentNode);
            }

            return;
        }

        Integer type = rootNode.getType();


        if (NodeTypeEnum.getByValue(type).getBranch().booleanValue()) {

            GatewayNode gatewayNode = (GatewayNode) rootNode;
            List<Node> branchs = gatewayNode.getConditionNodes();

            if (CollUtil.isNotEmpty(branchs)) {

                //分支
                for (Node branch : branchs) {

                    Node children = branch.getChildNode();
                    handleChildrenAfterJump(children, parentMainNodeId, parentMainNodeUniqueId, currentNode, revoked, outGatewayMainNodeUniqueId, outGatewayMainNodeId);

                }
            }

            //找到网关节点 并且网关节点没有执行过
            if (CharSequenceUtil.isNotBlank(outGatewayMainNodeUniqueId) && CharSequenceUtil.equals(outGatewayMainNodeUniqueId, gatewayNode.getMainNodeUniqueId()) && CharSequenceUtil.equals(outGatewayMainNodeId, gatewayNode.getId())) {

                //将网关下面的所有节点标注下 不能使用了  因为网关下面的节点驳回了
                setChildNodeRemarkedNodeShow(gatewayNode);

                gatewayNode.setChildNode(currentNode);
            }
        }

        handleChildrenAfterJump(childNode, parentMainNodeId, parentMainNodeUniqueId, currentNode, revoked, outGatewayMainNodeUniqueId, outGatewayMainNodeId);

    }

    /**
     * 处理父级id
     *
     * @param node
     */
    public static void handleParentId(Node node, String parentId) {
        if (!NodeUtil.isNode(node)) {
            return;
        }
        node.setParentId(parentId);
        node.setTempId(CharSequenceUtil.format("{}|{}", node.getId(), IdUtil.fastSimpleUUID()));
        Integer type = node.getType();


        if (NodeTypeEnum.getByValue(type).getBranch().booleanValue()) {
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
     * 处理排他网关为线性
     *
     * @param node
     * @param gatewayId
     * @param mainNodeId
     */
    public static void handleExclusiveGatewayAsLine(Node node, String gatewayId, String mainNodeId) {

        if (!NodeUtil.isNode(node)) {
            return;
        }
        Node childNode = node.getChildNode();


        if (CharSequenceUtil.equals(node.getId(), gatewayId)) {

            if (NodeTypeEnum.getByValue(node.getType()).getBranch()) {
                GatewayNode gatewayNode = (GatewayNode) node;
                List<Node> branchs = gatewayNode.getConditionNodes();
                //找到排他分支了
                if (CollUtil.isNotEmpty(branchs)) {

                    for (Node branch : branchs) {
                        Node children = branch.getChildNode();

                        if (children != null && CharSequenceUtil.equals(children.getId(), mainNodeId)) {
                            gatewayNode.setConditionNodes(CollUtil.newArrayList(branch));
                            break;
                        }

                    }

                }
                if (CharSequenceUtil.isBlank(mainNodeId) && branchs.size() >= 2) {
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
                        handleExclusiveGatewayAsLine(children, gatewayId, mainNodeId);
                    }
                }

            }
        }


        handleExclusiveGatewayAsLine(childNode, gatewayId, mainNodeId);

    }

    /**
     * 处理包容网关 删除没用执行的节点
     *
     * @param node
     * @param gatewayMainNodeId
     */
    public static void handleInclusiveGatewayAsLine(Node node, String gatewayMainNodeId, String mainNodeUniqueId,
                                                    List<ProcessInstanceNodeRecordParamDto> processInstanceNodeRecordParamDtoList) {

        if (!NodeUtil.isNode(node)) {
            return;
        }
        Node childNode = node.getChildNode();
        boolean isBranch = NodeTypeEnum.getByValue(node.getType()).getBranch().booleanValue();

        List<Node> branchList = new ArrayList<>();
        List<Node> branchs = new ArrayList<>();
        if (isBranch) {
            GatewayNode gatewayNode = (GatewayNode) node;
            List<Node> temp = gatewayNode.getConditionNodes();
            if (temp != null) {
                branchs.addAll(temp);
            }
        }

        if (CharSequenceUtil.equals(node.getId(), gatewayMainNodeId) && CharSequenceUtil.equals(node.getMainNodeUniqueId(), mainNodeUniqueId)) {


            //找到分支了
            if (isBranch && CollUtil.isNotEmpty(branchs)) {

                for (Node branch : branchs) {

                    Node children = branch.getChildNode();
                    if (children != null) {

                        String childrenMainNodeId = children.getId();
                        String childrenMainNodeUniqueId = children.getMainNodeUniqueId();


                        long count = processInstanceNodeRecordParamDtoList.stream()
                                .filter(w -> CharSequenceUtil.equals(w.getMainNodeId(), childrenMainNodeId))
                                .filter(w -> CharSequenceUtil.equals(w.getMainNodeUniqueId(), childrenMainNodeUniqueId)).count();
                        if (count > 0) {

                            branchList.add(branch);
                        }


                    }

                }


            }


        } else {
            branchList.addAll(branchs);
        }

        if (isBranch) {
            GatewayNode gatewayNode = (GatewayNode) node;
            gatewayNode.setConditionNodes(branchList);

        }


        Integer type = node.getType();

        if (NodeTypeEnum.getByValue(type).getBranch().booleanValue() && CollUtil.isNotEmpty(branchList)) {

            //条件分支
            for (Node branch : branchList) {
                Node children = branch.getChildNode();

                handleInclusiveGatewayAsLine(children, gatewayMainNodeId, mainNodeUniqueId, processInstanceNodeRecordParamDtoList);


            }
        }

        handleInclusiveGatewayAsLine(childNode, gatewayMainNodeId, mainNodeUniqueId, processInstanceNodeRecordParamDtoList);

    }


    /**
     * 标记所有的子级节点 显示
     *
     * @param node
     */
    private static void setChildNodeRemarkedNodeShow(Node node) {
        if (!NodeUtil.isNode(node)) {
            return;
        }
        node.setRemarkedAtNodeShow(true);
        Integer type = node.getType();

        if (NodeTypeEnum.getByValue(type).getBranch().booleanValue()) {

            GatewayNode gatewayNode = (GatewayNode) node;

            //条件分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                setChildNodeRemarkedNodeShow(branch);


            }
        }
        Node childNode = node.getChildNode();
        setChildNodeRemarkedNodeShow(childNode);

    }


    /**
     * 查找指定类型节点id
     *
     * @param node
     * @return
     */
    private static List<SubProcessNode> selectSubprocessSubFlowIdByType(Node node, int tp) {

        List<SubProcessNode> list = new ArrayList<>();

        if (!NodeUtil.isNode(node)) {
            return list;
        }

        Integer type = node.getType();


        if (type == tp) {

            SubProcessNode subProcessNode = (SubProcessNode) node;

            list.add(subProcessNode);
        }

        if (NodeTypeEnum.getByValue(type).getBranch()) {

            assert node instanceof GatewayNode;
            GatewayNode gatewayNode = (GatewayNode) node;

            //条件分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                Node children = branch.getChildNode();
                List<SubProcessNode> strings = selectSubProcessId(children);
                list.addAll(strings);
            }
        }

        List<SubProcessNode> next = selectSubProcessId(node.getChildNode());
        list.addAll(next);
        return list;
    }

    /**
     * 判断是否是同一个节点 主要是针对发起人节点
     *
     * @param nodeId1
     * @param nodeId2
     * @return
     */
    public static boolean isSameNode(String nodeId1, String nodeId2) {
        if (CharSequenceUtil.equals(nodeId1, nodeId2)) {
            return true;
        }
        return (CharSequenceUtil.startWith(nodeId1, FlyFlowConstant.VariableKey.START_NODE) && CharSequenceUtil.startWith(nodeId2,
                FlyFlowConstant.VariableKey.START_NODE));
    }

    /**
     * 查找子流程id
     *
     * @param node
     * @return
     */
    public static List<SubProcessNode> selectSubProcessId(Node node) {
        return selectSubprocessSubFlowIdByType(node, NodeTypeEnum.SUB_PROCESS.getValue());
    }

    /**
     * 需要发起人选择用户的节点
     *
     * @param node
     * @return map key:其他节点 value：可以指定人员的节点
     */
    public static Map<String, List<SelectUserNodeConfigDto>> selectUserNodeId(Node node) {
        Map<String, List<SelectUserNodeConfigDto>> map = new HashMap<>();

        if (!cc.flyflow.inner.api.utils.NodeUtil.isNode(node)) {
            return map;
        }

        Integer type = node.getType();


        if (type == NodeTypeEnum.APPROVAL.getValue().intValue() || type == NodeTypeEnum.HANDLE.getValue().intValue() || type == NodeTypeEnum.CLAIM.getValue().intValue()) {
            List<Node> fromOtherNodeList = null;
            Integer assignedType = null;
            FromOtherNodeScope fromOtherNodeScope = null;
            if (node instanceof HandleNode handleNode) {

                fromOtherNodeList = handleNode.getFromOtherNodeList();
                assignedType = handleNode.getAssignedType();
                fromOtherNodeScope = handleNode.getFromOtherNodeScope();
            }

            if (node instanceof ClaimNode claimNode) {

                fromOtherNodeList = claimNode.getFromOtherNodeList();
                assignedType = claimNode.getAssignedType();
                fromOtherNodeScope = claimNode.getFromOtherNodeScope();

            }


            boolean selfSelect =
                    assignedType == FlyFlowConstant.AssignedTypeClass.OTHER_NODE_SELECT;
            if (selfSelect) {
                assert fromOtherNodeList != null;
                for (Node s : fromOtherNodeList) {
                    List<SelectUserNodeConfigDto> list = map.get(s.getId());
                    if (list == null) {
                        list = new ArrayList<>();
                    }
                    SelectUserNodeConfigDto selectUserNodeConfigDto = new SelectUserNodeConfigDto();
                    selectUserNodeConfigDto.setNodeId(node.getId());
                    selectUserNodeConfigDto.setScopeConfig(fromOtherNodeScope);
                    list.add(selectUserNodeConfigDto);
                    map.put(s.getId(), list);
                }
            }
        }


        if (NodeTypeEnum.getByValue(type).getBranch().booleanValue()) {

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
        if (NodeTypeEnum.getByValue(node.getType()).getBranch().booleanValue()) {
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
        log.info("名称：{} 顺序：{}", node.getNodeName(), maxOrder);
        Node childNode = node.getChildNode();
        return markNodeOrder(childNode, maxOrder);
    }

    /**
     * 标记节点的前缀
     *
     * @param node         节点
     * @param parentPrefix 上级节点的前缀
     */
    public static void markNodePrefix(Node node, final String parentPrefix) {

        if (!cc.flyflow.inner.api.utils.NodeUtil.isNode(node)) {
            return;
        }
        node.setNodePrefix(parentPrefix);

        if (NodeTypeEnum.getByValue(node.getType()).getBranch().booleanValue()) {
            //分支
            GatewayNode gatewayNode = (GatewayNode) node;
            List<Node> conditionNodes = gatewayNode.getConditionNodes();
            int index = 0;
            for (Node conditionNode : conditionNodes) {
                markNodePrefix(conditionNode, CharSequenceUtil.format("{}:{}", parentPrefix, index));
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
        if (NodeTypeEnum.getByValue(node.getType()).getBranch().booleanValue()) {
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
                    BaseApi baseService = SpringUtil.getBean(BaseApi.class);
                    CheckConditionMatchDto conditionMatchDto = new CheckConditionMatchDto();
                    conditionMatchDto.setNode(SpringUtil.getBean(MatchConditionConvert.class).toFromEmptyNode(emptyNode));
                    conditionMatchDto.setParamMap(paramMap);
                    Boolean match = baseService.checkConditionMatch(conditionMatchDto, tenantId).getData();
                    index++;
                    if (match.booleanValue()) {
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
                    BaseApi baseService = SpringUtil.getBean(BaseApi.class);
                    CheckConditionMatchDto conditionMatchDto = new CheckConditionMatchDto();
                    conditionMatchDto.setNode(SpringUtil.getBean(MatchConditionConvert.class).toFromEmptyNode(emptyNode));
                    conditionMatchDto.setParamMap(paramMap);
                    Boolean match = baseService.checkConditionMatch(conditionMatchDto, tenantId).getData();
                    if (match.booleanValue()) {
                        findMatch = true;
                        findCurrentMatchNodeId(conditionNode, matchNodeIdList, true, tenantId, paramMap);
                    }
                    index++;
                }
                if (!findMatch && !conditionNodes.isEmpty()) {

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
     * @param rootNode         原始root节点
     * @param mainNodeId       跳转前的节点id
     * @param targetMainNodeId 跳转后的节点id
     * @return 网关的执行id
     */
    public static ProcessInstanceNodeRecord getJumpNodeRelatedGateWayNodeInfo(Node rootNode, String mainNodeId, String targetMainNodeId,
                                                                              String processInstanceId, String targetMainNodeUniqueId
    ) {

        //从当前节点向上查找所有的节点直到根节点

        List<Node> parentNodeUntilRoot = new ArrayList<>();
        cc.flyflow.inner.api.utils.NodeUtil.getParentNodeUntilRoot(rootNode, mainNodeId, parentNodeUntilRoot, false);


        String gatewayNodeId = null;
        boolean match = false;

        //是否已经经过分支节点了
        for (Node node : parentNodeUntilRoot) {
            //找到驳回的节点了
            if (CharSequenceUtil.equals(node.getId(), targetMainNodeId) || isSameNode(node.getId()
                    , targetMainNodeId)) {
                match = true;
                if (NodeTypeEnum.getByValue(node.getType()).getBranch().booleanValue() && Convert.toBool(node.getMarkIsBranchNode(), false).booleanValue()) {
                    //是分支
                    gatewayNodeId = node.getId();
                }
                break;
            }

            if (NodeTypeEnum.getByValue(node.getType()).getBranch().booleanValue() && Convert.toBool(node.getMarkIsBranchNode(), false).booleanValue()) {
                //有一个是 那就是分支下的节点了
                gatewayNodeId = node.getId();
            }
        }
        if (!match) {
            //未找到
            gatewayNodeId = null;
        }


        //没有经过网关 则可以直接set值
        if (CharSequenceUtil.isBlank(gatewayNodeId)) {
            return null;

        }

        //如果节点id存在 找最近的执行id
        IProcessInstanceNodeRecordService processInstanceNodeRecordService = SpringUtil.getBean(IProcessInstanceNodeRecordService.class);

        List<ProcessInstanceNodeRecord> instanceNodeRecordList = processInstanceNodeRecordService

                .list(QueryWrapper.create().eq(ProcessInstanceNodeRecord::getProcessInstanceId, processInstanceId)
                        .eq(ProcessInstanceNodeRecord::getMainNodeId, gatewayNodeId)
                        .ne(ProcessInstanceNodeRecord::getMainNodeUniqueId, targetMainNodeUniqueId)
                        .orderBy(ProcessInstanceNodeRecord::getCreateTime, false));
        return instanceNodeRecordList.get(0);

    }


    /**
     * 处理节点添加执行id和流程唯一id
     *
     * @param node
     * @param mainNodeId
     * @param mainNodeUniqueId
     */
    public static void handleNodeAddExecutionId(Node node, String mainNodeId,
                                                String mainNodeUniqueId) {

        if (!cc.flyflow.inner.api.utils.NodeUtil.isNode(node)) {
            return;
        }

        if ((!Convert.toBool(node.isRemarkedAtNodeShow(), false)) &&
                (CharSequenceUtil.equals(mainNodeId, node.getId())) && CharSequenceUtil.isBlank(node.getMainNodeUniqueId())) {
            node.setMainNodeUniqueId(mainNodeUniqueId);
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
                    handleNodeAddExecutionId(children, mainNodeId, mainNodeUniqueId);
                }
            }
        }

        handleNodeAddExecutionId(node.getChildNode(), mainNodeId, mainNodeUniqueId);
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


        if (NodeTypeEnum.getByValue(type).getBranch().booleanValue()) {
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

        if (childNode.getType() != NodeTypeEnum.END.getValue().intValue() && (NodeTypeEnum.COMMENT.getValue().intValue() == childNode.getType() || CharSequenceUtil.isNotBlank(childNode.getMainNodeUniqueId()))) {
            addCommentNode(childNode, userId, value);
            return;
        }


        if (CharSequenceUtil.isNotBlank(node.getMainNodeUniqueId()) || NodeTypeEnum.COMMENT.getValue().intValue() == node.getType() || childNode.getType() == NodeTypeEnum.END.getValue().intValue()) {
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


        if (NodeTypeEnum.getByValue(type).getBranch().booleanValue()) {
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


        if (NodeTypeEnum.getByValue(type).getBranch().booleanValue()) {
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
     * 处理路由节点
     *
     * @param node
     */
    public static void handleRouteNode(Node node, final Node rootNode) {

        if (!cc.flyflow.inner.api.utils.NodeUtil.isNode(node)) {
            return;
        }

        Integer type = node.getType();
        if (type.intValue() == NodeTypeEnum.ROUTE.getValue()) {

            RouteNode routeNode = (RouteNode) node;

            List<EmptyNode> list = routeNode.getList();
            for (EmptyNode emptyNode : list) {
                String nodeId = emptyNode.getNodeId();
                //检查下节点id是否存在
                Node nodeById = NodeUtil.getNodeById(rootNode, nodeId);
                Assert.notNull(nodeById, "路由节点[{}]配置的节点[{}]不存在",routeNode.getNodeName(),nodeId);
            }
        }


        if (NodeTypeEnum.getByValue(type).getBranch()) {
            GatewayNode gatewayNode = (GatewayNode) node;

            //分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                branch.setParentId(node.getId());
                Node children = branch.getChildNode();
                handleRouteNode(children, rootNode);
            }

        }

        handleRouteNode(node.getChildNode(), rootNode);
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


        if (NodeTypeEnum.getByValue(type).getBranch().booleanValue()) {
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
     * 处理分组审批任务节点
     *
     * @param node
     * @param formItemVOList
     */
    public static void handleGroupApproveNode(Node node, List<FormItemVO> formItemVOList) {
        if (!cc.flyflow.inner.api.utils.NodeUtil.isNode(node)) {
            return;
        }

        Integer type = node.getType();
        if (type.intValue() == NodeTypeEnum.GROUP_APPROVAL.getValue()) {

            GroupApproveNode groupApproveNode = (GroupApproveNode) node;

            Map<String, String> formPerms = groupApproveNode.getFormPerms();

            //处理权限
            handlerPerm(formItemVOList, formPerms, FlyFlowConstant.FormPermClass.READ);
            groupApproveNode.setFormPerms(formPerms);

        }


        if (NodeTypeEnum.getByValue(type).getBranch()) {
            GatewayNode gatewayNode = (GatewayNode) node;

            //分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                branch.setParentId(node.getId());
                Node children = branch.getChildNode();
                handleGroupApproveNode(children, formItemVOList);
            }

        }

        handleGroupApproveNode(node.getChildNode(), formItemVOList);

    }

    /**
     * 处理签署合同节点
     *
     * @param node
     * @param formItemVOList
     */
    public static void handleSignContractNode(Node node, List<FormItemVO> formItemVOList) {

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
            if (CollUtil.isEmpty(paramList) && CharSequenceUtil.equalsAnyIgnoreCase(FileUtil.getSuffix(template.getUrl()), "docx")) {
                signContractNode.setPdfUrl(WordUtil.convertToPdf(template.getUrl()));
            } else if (CharSequenceUtil.equalsAnyIgnoreCase(FileUtil.getSuffix(template.getUrl()), "pdf")) {
                signContractNode.setPdfUrl(template.getUrl());
            }
        }


        if (NodeTypeEnum.getByValue(type).getBranch().booleanValue()) {
            GatewayNode gatewayNode = (GatewayNode) node;

            //分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                branch.setParentId(node.getId());
                Node children = branch.getChildNode();
                handleSignContractNode(children, formItemVOList);
            }

        }

        handleSignContractNode(node.getChildNode(), formItemVOList);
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


        if (NodeTypeEnum.getByValue(type).getBranch().booleanValue()) {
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

    /**
     * 查询上一个节点id
     *
     * @param flowId        流程id
     * @param currentNodeId 当前节点id
     * @param parentNodeId  跳转过来的节点id
     * @return
     */
    public static String getLastNodeId(String flowId, String currentNodeId, String parentNodeId) {

        if (CharSequenceUtil.isNotBlank(parentNodeId)) {
            return parentNodeId;
        }

        IProcessService processService = SpringUtil.getBean(IProcessService.class);
        Process process = processService.getByFlowId(flowId);
        Node node = process.getContent();

        Node parentNode = cc.flyflow.inner.api.utils.NodeUtil.getParentNode(node, currentNodeId, false);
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
    public static NextNodeQueryVO queryNextNode(String processInstanceId, String mainNodeId, Date startTime) {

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
                                mainNodeId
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
                nodeQueryVO.setGatewayId(list.get(0).getMainNodeId());
                nodeQueryVO.setGatewayType(nodeType);

                NextNodeQueryVO nodeQueryVO1 = queryNextNode(instanceNodeRecord.getProcessInstanceId(),
                        instanceNodeRecord.getMainNodeId(), instanceNodeRecord.getStartTime());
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
