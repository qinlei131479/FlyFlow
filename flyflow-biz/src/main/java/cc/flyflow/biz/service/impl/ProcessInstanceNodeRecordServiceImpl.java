package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.constants.ProcessInstanceNodeRecordStatusEnum;
import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.entity.ProcessInstanceNodeRecord;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.mapper.ProcessInstanceNodeRecordMapper;
import cc.flyflow.biz.service.*;
import cc.flyflow.common.constants.NodeTypeEnum;
import cc.flyflow.common.dto.ProcessInstanceNodeRecordParamDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.NodeUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import com.baomidou.lock.annotation.Lock4j;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static cc.flyflow.common.constants.FlyFlowConstant.MERGE_GATEWAY_FLAG;

/**
 * <p>
 * 流程节点记录 服务实现类
 * </p>
 *
 * @author xiaoge
 * @since 2023-05-10
 */
@Slf4j
@Service
public class ProcessInstanceNodeRecordServiceImpl extends ServiceImpl<ProcessInstanceNodeRecordMapper, ProcessInstanceNodeRecord>
        implements IProcessInstanceNodeRecordService, IProcessClearService {

    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;
    @Resource
    private IParamDataService processNodeDataService;
    @Resource
    private IProcessService processService;


    /**
     * 节点开始
     *
     * @param processInstanceNodeRecordParamDto
     * @return
     */
    @Lock4j(keys = {"#processInstanceNodeRecordParamDto.processInstanceId"}, expire = 60000, acquireTimeout = 60000)
    @Override
    public R startNodeEvent(ProcessInstanceNodeRecordParamDto processInstanceNodeRecordParamDto) {
        String flowId = processInstanceNodeRecordParamDto.getFlowId();

        String nodeId = processInstanceNodeRecordParamDto.getNodeId();
        String parentNodeId = processInstanceNodeRecordParamDto.getParentNodeId();
        String executionId = processInstanceNodeRecordParamDto.getExecutionId();


        String processInstanceId = processInstanceNodeRecordParamDto.getProcessInstanceId();
        {
            //判断是否存在同一个节点 执行中了
            Long count = this.lambdaQuery()
                    .eq(ProcessInstanceNodeRecord::getProcessInstanceId,
                            processInstanceId)
                    .eq(ProcessInstanceNodeRecord::getNodeId,
                            processInstanceNodeRecordParamDto.getNodeId())
                    .eq(StrUtil.isNotBlank(processInstanceNodeRecordParamDto.getTenantId()),
                            ProcessInstanceNodeRecord::getTenantId,
                            processInstanceNodeRecordParamDto.getTenantId())
                    .eq(ProcessInstanceNodeRecord::getExecutionId,
                            executionId)
                    .eq(ProcessInstanceNodeRecord::getStatus, ProcessInstanceNodeRecordStatusEnum.JXZ.getValue()).count();
            if (count > 0) {
                log.info("有进行中的 不处理了 直接返回");
                return R.success();
            }

        }
        ProcessInstanceNodeRecord processNodeRecord = BeanUtil.copyProperties(processInstanceNodeRecordParamDto, ProcessInstanceNodeRecord.class);
        processNodeRecord.setStartTime(new Date());
        processNodeRecord.setStatus(ProcessInstanceNodeRecordStatusEnum.JXZ.getValue());
        if (processInstanceNodeRecordParamDto.getNodeType() != null && processInstanceNodeRecordParamDto.getNodeType() == NodeTypeEnum.END.getValue().intValue()) {
            processNodeRecord.setStatus(ProcessInstanceNodeRecordStatusEnum.YJS.getValue());

        }

        //设置来源的上级id
        String lastNodeId = cc.flyflow.biz.utils.NodeUtil.getLastNodeId(flowId, nodeId, parentNodeId);
        processNodeRecord.setParentNodeId(lastNodeId);

        this.save(processNodeRecord);


        //查询父级
        Process process = processService.getByFlowId(flowId);
        final Node rootNode = JsonUtil.parseObject(process.getProcess(), Node.class);
        //当前节点的上级节点
        Node currentNodeParentNode = NodeUtil.getParentNode(rootNode, nodeId, false);

        //当前流程


        ProcessInstanceRecord processInstanceRecord =
                processInstanceRecordService.getByProcessInstanceId(processInstanceId);


        Node currentProcessRootNode = JsonUtil.parseObject(processInstanceRecord.getProcess(), Node.class);


        if (currentNodeParentNode != null && currentNodeParentNode.getType().intValue() == NodeTypeEnum.EXCLUSIVE_GATEWAY.getValue() && Convert.toBool(currentNodeParentNode.getMarkIsBranchNode(), false)) {
            //处理排他分支为线性
            NodeUtil.handleExclusiveGatewayAsLine(currentProcessRootNode, currentNodeParentNode.getId(), nodeId);
            processInstanceRecord.setProcess(JsonUtil.toJSONString(currentProcessRootNode));

        }

        log.info("{}-{}上级跳转过来的id:{}", nodeId, processInstanceNodeRecordParamDto.getNodeName(), parentNodeId);


        if (StrUtil.isNotBlank(parentNodeId)) {

            //说明是跳转过来的 要重新构建流程树

            Node currentNode = processNodeDataService.getNode(flowId, nodeId).getData();


            //从被驳回的节点向上查找所有的父级节点
            //找到里驳回节点最近的网关节点

            List<Node> parentNodeUntilRoot=new ArrayList<>();
             NodeUtil.getParentNodeUntilRoot(rootNode, parentNodeId,parentNodeUntilRoot,false);
            String gatewayNodeId = null;
            boolean match = false;

            //是否已经经过分支节点了
            boolean containBranchNode=false;
            for (Node node : parentNodeUntilRoot) {
                //找到驳回的节点了
                if (StrUtil.equals(node.getId(), currentNode.getId())) {
                    match = true;
                    if(NodeTypeEnum.getByValue(node.getType()).getBranch()&&Convert.toBool(node.getMarkIsBranchNode(),false)){
                        //是分支
                        gatewayNodeId = node.getId();
                    }
                    break;
                }
                if(Convert.toBool(node.getMarkIsBranchNode(),false)){
                    containBranchNode=true;
                }
                if (NodeTypeEnum.getByValue(node.getType()).getBranch() && containBranchNode) {
                    //有一个是 那就是分支下的节点了
                    gatewayNodeId = node.getId();
                }
            }
            if (!match) {
                //未找到
                gatewayNodeId = null;
            }
            //如果节点id存在 找最近的执行id
            String gatewayExecutionId = null;
            if (StrUtil.isNotBlank(gatewayNodeId)) {
                List<ProcessInstanceNodeRecord> instanceNodeRecordList = this.lambdaQuery()
                        .eq(ProcessInstanceNodeRecord::getProcessInstanceId, processInstanceId)
                        .eq(ProcessInstanceNodeRecord::getNodeId, gatewayNodeId)
                        .ne(ProcessInstanceNodeRecord::getExecutionId, executionId)

                        .orderByDesc(ProcessInstanceNodeRecord::getCreateTime)
                        .list();
                ProcessInstanceNodeRecord processInstanceNodeRecord = instanceNodeRecordList.get(0);
                gatewayExecutionId = processInstanceNodeRecord.getExecutionId();
            }
            //驳回前的执行id
            String parentExecutionId = null;
            {
                List<ProcessInstanceNodeRecord> instanceNodeRecordList = this.lambdaQuery()
                        .eq(ProcessInstanceNodeRecord::getProcessInstanceId, processInstanceId)
                        .eq(ProcessInstanceNodeRecord::getNodeId, parentNodeId)
                        .orderByDesc(ProcessInstanceNodeRecord::getCreateTime)
                        .list();
                ProcessInstanceNodeRecord processInstanceNodeRecord = instanceNodeRecordList.get(0);
                parentExecutionId = processInstanceNodeRecord.getExecutionId();
            }

            //跳转过来的节点
            Node jumpNode = processNodeDataService.getNode(flowId, parentNodeId).getData();
            if (jumpNode != null && NodeTypeEnum.getByValue(jumpNode.getType()).getBranch()) {
                NodeUtil.handleChildrenAfterJump(currentProcessRootNode, parentNodeId, parentExecutionId, currentNode, true, gatewayExecutionId);
            } else {
                NodeUtil.handleChildrenAfterJump(currentProcessRootNode, parentNodeId, parentExecutionId, currentNode, false,
                        gatewayExecutionId);
            }


            processInstanceRecord.setProcess(JsonUtil.toJSONString(currentProcessRootNode));

        }

        //设置executionId
        cc.flyflow.biz.utils.NodeUtil.handleNodeAddExecutionId(currentProcessRootNode,
                nodeId,
                executionId
        );
        processInstanceRecord.setProcess(JsonUtil.toJSONString(currentProcessRootNode));

        //判断是聚合网关--处理条件分支和包容分支 删除没用执行的
        if (StrUtil.endWith(processInstanceNodeRecordParamDto.getNodeId(), MERGE_GATEWAY_FLAG)) {
            Node node = processNodeDataService.getNode(processInstanceNodeRecordParamDto.getFlowId(),
                    StrUtil.replace(processInstanceNodeRecordParamDto.getNodeId(), MERGE_GATEWAY_FLAG, "")).getData();
            if (node != null) {


                if (node.getType().intValue() == NodeTypeEnum.EXCLUSIVE_GATEWAY.getValue()) {
                    //排他
                    log.info("排他网关汇合网关：{}", processInstanceNodeRecordParamDto.getNodeId());
                    NodeUtil.handleExclusiveGatewayAsLine(currentProcessRootNode, node.getId(), null);
                    processInstanceRecord.setProcess(JsonUtil.toJSONString(currentProcessRootNode));
                }
                if (node.getType().intValue() == NodeTypeEnum.INCLUSIVE_GATEWAY.getValue()) {
                    //包容

                    //找到所有的执行节点
                    List<ProcessInstanceNodeRecord> processNodeRecordList = this.lambdaQuery().eq(ProcessInstanceNodeRecord::getProcessInstanceId,
                            processInstanceRecord.getProcessInstanceId()).orderByDesc(ProcessInstanceNodeRecord::getCreateTime).list();

                    List<ProcessInstanceNodeRecordParamDto> processInstanceNodeRecordParamDtos = BeanUtil.copyToList(processNodeRecordList, ProcessInstanceNodeRecordParamDto.class);

                    //找到当前这个节点
                    ProcessInstanceNodeRecord p = processNodeRecordList.stream().filter(w -> StrUtil.equals(w.getNodeId(), node.getId())).findFirst().get();

                    NodeUtil.handleInclusiveGatewayAsLine(currentProcessRootNode, node.getId(), p.getExecutionId(),
                            processInstanceNodeRecordParamDtos);
                    processInstanceRecord.setProcess(JsonUtil.toJSONString(currentProcessRootNode));

                }

            }
        }


        processInstanceRecordService.updateById(processInstanceRecord);

        return R.success();
    }

    /**
     * 节点结束
     *
     * @param processInstanceNodeRecordParamDto
     * @return
     */
    @Override
    public R endNodeEvent(ProcessInstanceNodeRecordParamDto processInstanceNodeRecordParamDto) {

        String processInstanceId = processInstanceNodeRecordParamDto.getProcessInstanceId();


        this.lambdaUpdate()
                .set(ProcessInstanceNodeRecord::getStatus, ProcessInstanceNodeRecordStatusEnum.YJS.getValue())
                .set(ProcessInstanceNodeRecord::getEndTime, new Date())
                .set(ProcessInstanceNodeRecord::getData, processInstanceNodeRecordParamDto.getData())
                .eq(ProcessInstanceNodeRecord::getProcessInstanceId, processInstanceId)
                .eq(ProcessInstanceNodeRecord::getStatus, ProcessInstanceNodeRecordStatusEnum.JXZ.getValue())
                .eq(ProcessInstanceNodeRecord::getNodeId, processInstanceNodeRecordParamDto.getNodeId())
                .eq(ProcessInstanceNodeRecord::getTenantId, processInstanceNodeRecordParamDto.getTenantId())

                .update(new ProcessInstanceNodeRecord());

        return R.success();
    }

    /**
     * 驳回
     *
     * @param processInstanceNodeRecordParamDto
     * @return
     */
    @Override
    public R cancelNodeEvent(ProcessInstanceNodeRecordParamDto processInstanceNodeRecordParamDto) {
        log.info("节点取消：{}-{}", processInstanceNodeRecordParamDto.getNodeId(), processInstanceNodeRecordParamDto.getNodeName());
        String processInstanceId = processInstanceNodeRecordParamDto.getProcessInstanceId();
        String nodeId = processInstanceNodeRecordParamDto.getNodeId();
        this.lambdaUpdate().set(ProcessInstanceNodeRecord::getStatus, ProcessInstanceNodeRecordStatusEnum.YCX.getValue())
                .eq(ProcessInstanceNodeRecord::getProcessInstanceId, processInstanceId)
                .eq(ProcessInstanceNodeRecord::getTenantId, processInstanceNodeRecordParamDto.getTenantId())
                .eq(ProcessInstanceNodeRecord::getNodeId, nodeId)
                .eq(ProcessInstanceNodeRecord::getStatus, ProcessInstanceNodeRecordStatusEnum.JXZ.getValue())
                .update(new ProcessInstanceNodeRecord());
        return R.success();
    }

    /**
     * 清理数据
     *
     * @param uniqueId              流程唯一id
     * @param flowIdList            process表 流程id集合
     * @param processIdList         process表的注解id集合
     * @param tenantId              租户id
     * @param processInstanceIdList
     */
    @Override
    public void clearProcess(String uniqueId, List<String> flowIdList, List<String> processIdList, String tenantId, List<String> processInstanceIdList) {

        this.lambdaUpdate()
                .in(CollUtil.isNotEmpty(flowIdList), ProcessInstanceNodeRecord::getFlowId, flowIdList)
                .in(CollUtil.isNotEmpty(processInstanceIdList), ProcessInstanceNodeRecord::getProcessInstanceId, processInstanceIdList)
                .eq(ProcessInstanceNodeRecord::getTenantId, tenantId)
                .remove();
    }
}
