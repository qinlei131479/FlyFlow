package cc.flyflow.biz.utils;

import cc.flyflow.biz.constants.ProcessInstanceNodeRecordStatusEnum;
import cc.flyflow.biz.entity.ProcessInstanceNodeRecord;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.service.IParamDataService;
import cc.flyflow.biz.service.IProcessInstanceRecordService;
import cc.flyflow.biz.strategy.node.NodeStrategy;
import cc.flyflow.biz.strategy.node.NodeStrategyFactory;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.inner.api.api.core.BaseApi;
import cc.flyflow.inner.api.convert.MatchConditionConvert;
import cc.flyflow.inner.api.dto.CheckConditionMatchDto;
import cc.flyflow.inner.api.dto.node.*;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.inner.api.utils.NodeUtil;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cc.flyflow.outer.api.dto.ProcessInstanceNodeRecordParamDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.utils.DateUtil;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static cc.flyflow.biz.entity.table.ProcessInstanceRecordTableDef.PROCESS_INSTANCE_RECORD;

/**
 * 节点格式化显示工具
 *
 * @author xiaoge
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class NodeFormatUtil {
    /**
     * 标记是否是当前分支
     *
     * @param nodeShowVoList
     * @param branchNumAtSameLevel
     * @param tenantId
     * @param parentIsBranch
     * @param parentIsCurrent
     * @param flowId
     * @param paramMap
     * @param needCheck
     */
    public static void markIsCurrentBranch(List<NodeShowVo> nodeShowVoList, Integer branchNumAtSameLevel, String tenantId,
                                           boolean parentIsBranch, Boolean parentIsCurrent, String flowId, Map<String
                    , Object> paramMap, boolean needCheck) {

        boolean hasOk = false;
        int index = 0;
        for (NodeShowVo nodeShowVo : nodeShowVoList) {
            index++;

            Boolean markBranchIsOk = parentIsCurrent;

            if (parentIsCurrent == null || (parentIsCurrent != null && parentIsCurrent)) {
                if (parentIsBranch && !hasOk) {
                    if (branchNumAtSameLevel <= 1) {
                        nodeShowVo.setCurrentBranch(true);
                        markBranchIsOk = true;
                    } else if (index < branchNumAtSameLevel) {
                        IParamDataService paramDataService = SpringUtil.getBean(IParamDataService.class);
                        Node node = paramDataService.getNode(flowId, nodeShowVo.getId()).getData();
                        if (node instanceof EmptyNode emptyNode && needCheck) {
                            BaseApi baseService = SpringUtil.getBean(BaseApi.class);

                            cc.flyflow.inner.api.dto.CheckConditionMatchDto conditionMatchDto = new CheckConditionMatchDto();
                            conditionMatchDto.setNode(SpringUtil.getBean(MatchConditionConvert.class).toFromEmptyNode(emptyNode));

                            conditionMatchDto.setParamMap(paramMap);
                            Boolean data = baseService.checkConditionMatch(conditionMatchDto, tenantId).getData();
                            nodeShowVo.setCurrentBranch(data);
                            markBranchIsOk = data;
                        }

                    } else if (!hasOk) {
                        nodeShowVo.setCurrentBranch(true);
                    }
                }
            }

            if (markBranchIsOk != null && markBranchIsOk) {
                hasOk = true;
            }

            if (!parentIsBranch && parentIsCurrent != null) {
                //不是分支

                nodeShowVo.setCurrentBranch(parentIsCurrent);

            }

            List<NodeShowVo> branch = nodeShowVo.getBranch();
            if (CollUtil.isNotEmpty(branch)) {

                IParamDataService paramDataService = SpringUtil.getBean(IParamDataService.class);
                Node node = paramDataService.getNode(flowId, nodeShowVo.getId()).getData();
                if (node instanceof ExclusiveGatewayNode || node instanceof InclusiveGatewayNode) {
                    markIsCurrentBranch(branch, branch.size(), tenantId, true, markBranchIsOk, flowId, paramMap, true);

                } else {
                    markIsCurrentBranch(branch, branch.size(), tenantId, true, markBranchIsOk, flowId, paramMap, false);

                }

            }
            List<NodeShowVo> children = nodeShowVo.getChildren();
            if (CollUtil.isNotEmpty(children)) {
                markIsCurrentBranch(children, null, tenantId, false, markBranchIsOk, flowId, paramMap, false);
            }
        }
    }

    public static void markIsCurrentBranchOfAfterByTaskNodeExecutionId(List<NodeShowVo> nodeShowVoList,
                                                                       String flowId,
                                                                       Map<String, Object> paramMap,
                                                                       String tenantId,
                                                                       Set<String> mainNodeUniqueIdList) {
        boolean find = false;
        for (NodeShowVo nodeShowVo : nodeShowVoList) {
            if (!find && CollUtil.contains(mainNodeUniqueIdList, nodeShowVo.getMainNodeUniqueId())) {
                find = true;
            }
            if (!find) {
                continue;
            }
            List<NodeShowVo> branch = nodeShowVo.getBranch();
            List<NodeShowVo> children = nodeShowVo.getChildren();
            if (CollUtil.isNotEmpty(branch)) {
                //是分支
                markIsCurrentBranch(branch, branch.size(), tenantId, true, null, flowId, paramMap, true);

            }
            if (CollUtil.isNotEmpty(children)) {
                markIsCurrentBranch(children, null, tenantId, false, null, flowId, paramMap, false);

            }

        }
    }

    /**
     * 根据执行的任务标记是否是默认分支
     * 从指定的执行id向上查找的 标记的
     *
     * @param nodeShowVoList
     */
    public static boolean markIsCurrentBranchOfBeforeByTaskNodeExecutionId(List<NodeShowVo> nodeShowVoList,
                                                                           String currentMainNodeUniqueId,
                                                                           Set<String> mainNodeUniqueIdSet) {
        for (NodeShowVo nodeShowVo : nodeShowVoList) {
            if (CharSequenceUtil.equals(nodeShowVo.getMainNodeUniqueId(), currentMainNodeUniqueId)) {
                nodeShowVo.setCurrentBranch(true);
                if (CharSequenceUtil.isNotBlank(nodeShowVo.getMainNodeUniqueId())) {
                    mainNodeUniqueIdSet.add(nodeShowVo.getMainNodeUniqueId());
                }
                return true;
            }

            List<NodeShowVo> branch = nodeShowVo.getBranch();
            if (CollUtil.isNotEmpty(branch)) {
                boolean b = markIsCurrentBranchOfBeforeByTaskNodeExecutionId(branch, currentMainNodeUniqueId,
                        mainNodeUniqueIdSet);
                nodeShowVo.setCurrentBranch(b);
                if (b) {
                    if (CharSequenceUtil.isNotBlank(nodeShowVo.getMainNodeUniqueId())) {
                        mainNodeUniqueIdSet.add(nodeShowVo.getMainNodeUniqueId());
                    }

                    return b;
                }
            }
            List<NodeShowVo> children = nodeShowVo.getChildren();
            if (CollUtil.isNotEmpty(children)) {
                boolean b = markIsCurrentBranchOfBeforeByTaskNodeExecutionId(children, currentMainNodeUniqueId,
                        mainNodeUniqueIdSet);
                nodeShowVo.setCurrentBranch(b);
                if (b) {
                    if (CharSequenceUtil.isNotBlank(nodeShowVo.getMainNodeUniqueId())) {
                        mainNodeUniqueIdSet.add(nodeShowVo.getMainNodeUniqueId());
                    }
                    return b;
                }
            }

        }
        return false;
    }

    /**
     * 格式化流程节点显示
     * <p>
     * 根据节点挨个处理：
     * 1、人员处理：显示相关人员--如果节点已经执行了 则从数据库获取显示；没有执行实时计算显示
     * 2、节点处理：显示节点信息状态和处理时间
     * 3、显示人员的评论信息
     *
     * @param node                                  当前要处理的节点
     * @param processInstanceId                     流程实例id
     * @param paramMap                              参数集合
     * @param processInstanceNodeRecordParamDtoList 所有节点数据
     * @param selectUserNodeIdList                  要选择执行人的节点id集合
     * @param flowId                                流程id
     * @param tenantId                              租户id
     * @param processTenantId
     * @param currentTaskId
     * @param currentMainNodeIdOfTask
     * @param currentNodeUniqueIdOfTask
     * @param currentNodeIdOfTask
     * @param currentMainNodeUniqueIdOfTask
     */
    public static List<NodeShowVo> formatProcessNodeShow(Node node,
                                                         String processInstanceId,
                                                         Map<String, Object> paramMap,
                                                         List<ProcessInstanceNodeRecordParamDto> processInstanceNodeRecordParamDtoList,
                                                         List<String> selectUserNodeIdList,
                                                         String flowId, String tenantId,
                                                         String processTenantId, String currentTaskId, String currentMainNodeIdOfTask, String currentNodeUniqueIdOfTask, String currentNodeIdOfTask, String currentMainNodeUniqueIdOfTask) {
        List<NodeShowVo> list = new ArrayList<>();

        if (!NodeUtil.isNode(node)) {
            return list;
        }

        String name = node.getNodeName();
        Integer type = node.getType();


        //构造对象显示
        NodeShowVo nodeShowVo = new NodeShowVo();
        nodeShowVo.setId(node.getId());
        nodeShowVo.setName(name);
        nodeShowVo.setType(type);
        nodeShowVo.setPlaceholder(node.getPlaceHolder());

        //默认未开始
        nodeShowVo.setStatus(ProcessInstanceNodeRecordStatusEnum.WKS.getValue());
        if (CharSequenceUtil.isBlank(node.getMainNodeUniqueId()) && node.isRemarkedAtNodeShow()) {
            //这是针对的撤回的 主要是从分支里撤回的
            nodeShowVo.setStatus(ProcessInstanceNodeRecordStatusEnum.YCX.getValue());
        }

        {
            //节点唯一id
            String mainNodeUniqueId = node.getMainNodeUniqueId();
            ProcessInstanceNodeRecord processNodeRecord = null;
            if (CharSequenceUtil.isAllNotBlank(mainNodeUniqueId, processInstanceId)) {
                //节点执行了

                List<ProcessInstanceNodeRecord> processInstanceNodeRecordList = ThreadLocalBizUtil.getProcessInstanceNodeRecordList();

                assert processInstanceNodeRecordList != null;
                List<ProcessInstanceNodeRecord> processNodeRecordList = processInstanceNodeRecordList.stream()
                        .filter(w -> CharSequenceUtil.equals(w.getMainNodeUniqueId(), mainNodeUniqueId))
                        .filter(w -> BizNodeUtil.getFinalNodeIdList(node.getId()).contains(w.getMainNodeId()))
                        .toList();

                if (CollUtil.isNotEmpty(processNodeRecordList)) {
                    processNodeRecord = processNodeRecordList.get(0);
                    nodeShowVo.setStatus(processNodeRecord.getStatus());
//                    nodeShowVo.setNodeUniqueId(processNodeRecord.getNodeUniqueId());

                }

                nodeShowVo.setMainNodeUniqueId(mainNodeUniqueId);
                nodeShowVo.setProcessInstanceId(processInstanceId);

            }

            if (CharSequenceUtil.isAllNotBlank(processInstanceId, node.getMainNodeUniqueId()) && processNodeRecord != null) {

                //处理时间显示

                nodeShowVo.setShowTimeStr(DateUtil.dateShow(processNodeRecord.getStartTime()));
                if (processNodeRecord.getEndTime() != null) {
                    nodeShowVo.setShowTimeStr(DateUtil.dateShow(processNodeRecord.getEndTime()));
                }


            }
        }


        NodeStrategy strategy = NodeStrategyFactory.getStrategy(type);
        if (strategy != null) {


            TenantUtil.setAndReverse(processTenantId, () -> {

                //单独处理 主要还是 分组审批的节点显示
                strategy.handleNodeBaseInfo(nodeShowVo, node, processInstanceId);

                //此处是通过策略处理 审批人 抄送人和 合同签署人相关的用户数据的
                strategy.handleNodeShow(paramMap, node.getId(), processInstanceId,
                        node, nodeShowVo, selectUserNodeIdList, flowId, tenantId, processTenantId, currentTaskId, currentMainNodeIdOfTask, currentNodeUniqueIdOfTask, currentNodeIdOfTask, currentMainNodeUniqueIdOfTask);

            });


        }


        //处理子流程
        if (node.getType().intValue() == NodeTypeEnum.SUB_PROCESS.getValue()) {
            //子流程
            ArrayList<NodeShowVo.SubProcessShowVo> subProcessShowVoList = new ArrayList<>();

            if (CharSequenceUtil.isAllNotBlank(processInstanceId, node.getMainNodeUniqueId())) {
                IProcessInstanceRecordService processInstanceRecordService = SpringUtil.getBean(IProcessInstanceRecordService.class);
                //查询当前节点的子流程
                List<ProcessInstanceRecord> subProcessList = processInstanceRecordService
                        .list(QueryWrapper.create().select(PROCESS_INSTANCE_RECORD.DEFAULT_COLUMNS).eq(ProcessInstanceRecord::getParentProcessNodeUniqueId,
                                node.getMainNodeUniqueId()));

                for (ProcessInstanceRecord processInstanceRecord : subProcessList) {

                    UserDto user = ApiStrategyFactory.getStrategy().getUser(processInstanceRecord.getUserId(), null);

                    NodeShowVo.SubProcessShowVo v = new NodeShowVo.SubProcessShowVo();
                    v.setProcessInstanceId(processInstanceRecord.getProcessInstanceId());
                    v.setStartUserId(processInstanceRecord.getUserId());
                    v.setStartUserName(user.getName());
                    v.setProcessName(processInstanceRecord.getName());
                    v.setProcessStatus(processInstanceRecord.getStatus());
                    subProcessShowVoList.add(v);
                }
            }
            nodeShowVo.setSubProcessShowVoList(subProcessShowVoList);

        }


        List<NodeShowVo> branchShowList = new ArrayList<>();


        //分支了
        if (NodeTypeEnum.getByValue(type).getBranch()) {

            GatewayNode gatewayNode = (GatewayNode) node;
            List<Node> branchList = gatewayNode.getConditionNodes();

            if (CollUtil.isNotEmpty(branchList)) {


                //条件分支

                //判断当前分支是否执行了
                boolean executed = processInstanceNodeRecordParamDtoList.stream()
                        .filter(w -> CharSequenceUtil.equals(w.getNodeId(), node.getId()))
                        .anyMatch(w -> CharSequenceUtil.equals(w.getNodeUniqueId(), node.getMainNodeUniqueId()));


                for (Node branch : branchList) {
                    Node children = branch.getChildNode();
                    if (children == null && !executed) {
                        //空分支
                        NodeShowVo p = new NodeShowVo();
                        p.setChildren(null);
                        p.setId(branch.getId());
                        p.setPlaceholder(branch.getPlaceHolder());
                        branchShowList.add(p);
                        continue;
                    }
                    if (children == null) {
                        continue;
                    }


                    //子级的数量
                    long childrenCount = processInstanceNodeRecordParamDtoList.stream()
                            .filter(w -> CharSequenceUtil.equals(w.getNodeId(), children.getId()))
                            .filter(w -> CharSequenceUtil.equals(w.getNodeUniqueId(), children.getMainNodeUniqueId()))
                            .count();

                    if (!executed || (childrenCount > 0)) {

                        List<NodeShowVo> processNodeShowDtos = formatProcessNodeShow(children, processInstanceId, paramMap,
                                processInstanceNodeRecordParamDtoList, selectUserNodeIdList, flowId, tenantId, processTenantId, currentTaskId, currentMainNodeIdOfTask, currentNodeUniqueIdOfTask, currentNodeIdOfTask, currentMainNodeUniqueIdOfTask);

                        NodeShowVo p = new NodeShowVo();
                        p.setChildren(processNodeShowDtos);
                        p.setId(branch.getId());
                        p.setPlaceholder(branch.getPlaceHolder());
                        branchShowList.add(p);
                    }

                }
            }
        }
        nodeShowVo.setBranch(branchShowList);


        list.add(nodeShowVo);

        List<NodeShowVo> next = formatProcessNodeShow(node.getChildNode(), processInstanceId, paramMap,
                processInstanceNodeRecordParamDtoList, selectUserNodeIdList, flowId, tenantId, processTenantId, currentTaskId, currentMainNodeIdOfTask, currentNodeUniqueIdOfTask, currentNodeIdOfTask, currentMainNodeUniqueIdOfTask);
        list.addAll(next);


        return list;
    }


}
