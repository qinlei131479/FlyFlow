package com.cxygzl.biz.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxygzl.biz.constants.ProcessInstanceNodeRecordStatusEnum;
import com.cxygzl.biz.entity.Process;
import com.cxygzl.biz.entity.ProcessInstanceNodeRecord;
import com.cxygzl.biz.entity.ProcessInstanceRecord;
import com.cxygzl.biz.mapper.ProcessInstanceNodeRecordMapper;
import com.cxygzl.biz.service.*;
import com.cxygzl.common.constants.NodeTypeEnum;
import com.cxygzl.common.dto.ProcessInstanceNodeRecordParamDto;
import com.cxygzl.common.dto.R;
import com.cxygzl.common.dto.flow.Node;
import com.cxygzl.common.utils.JsonUtil;
import com.cxygzl.common.utils.NodeUtil;
import com.cxygzl.common.utils.TenantUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

import static com.cxygzl.common.constants.ProcessInstanceConstant.MERGE_GATEWAY_FLAG;

/**
 * <p>
 * 流程节点记录 服务实现类
 * </p>
 *
 * @author cxygzl
 * @since 2023-05-10
 */
@Slf4j
@Service
public class ProcessInstanceNodeRecordServiceImpl extends ServiceImpl<ProcessInstanceNodeRecordMapper, ProcessInstanceNodeRecord>
        implements IProcessInstanceNodeRecordService , IClearService {

    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;
    @Resource
    private IProcessNodeDataService processNodeDataService;
    @Resource
    private IProcessService processService;

    @Resource
    private RedisTemplate redisTemplate;

    /**
     * 节点开始
     *
     * @param processInstanceNodeRecordParamDto
     * @return
     */
    @Override
    public R start(ProcessInstanceNodeRecordParamDto processInstanceNodeRecordParamDto) {
        String flowId = processInstanceNodeRecordParamDto.getFlowId();

        String nodeId = processInstanceNodeRecordParamDto.getNodeId();
        String parentNodeId = processInstanceNodeRecordParamDto.getParentNodeId();

        log.info("开始节点：{} - {} - {} -{}", processInstanceNodeRecordParamDto.getNodeId(), processInstanceNodeRecordParamDto.getNodeName(), processInstanceNodeRecordParamDto.getExecutionId(), processInstanceNodeRecordParamDto.getFlowUniqueId());

        {
            //判断是否存在同一个节点 执行中了
            Long count = this.lambdaQuery()
                    .eq(ProcessInstanceNodeRecord::getProcessInstanceId,
                            processInstanceNodeRecordParamDto.getProcessInstanceId())
                    .eq(ProcessInstanceNodeRecord::getNodeId,
                            processInstanceNodeRecordParamDto.getNodeId())
                    .eq(StrUtil.isNotBlank(processInstanceNodeRecordParamDto.getTenantId()),
                            ProcessInstanceNodeRecord::getTenantId,
                            processInstanceNodeRecordParamDto.getTenantId())
//                    .eq(ProcessInstanceNodeRecord::getFlowUniqueId,
//                            processInstanceNodeRecordParamDto.getFlowUniqueId())
                    .eq(ProcessInstanceNodeRecord::getExecutionId,
                            processInstanceNodeRecordParamDto.getExecutionId())
                    .eq(ProcessInstanceNodeRecord::getStatus, ProcessInstanceNodeRecordStatusEnum.JXZ.getCode()).count();
            if (count > 0) {
                log.info("有进行中的 不处理了 直接返回");
                return R.success();
            }

        }
        ProcessInstanceNodeRecord processNodeRecord = BeanUtil.copyProperties(processInstanceNodeRecordParamDto, ProcessInstanceNodeRecord.class);
        processNodeRecord.setStartTime(new Date());
        processNodeRecord.setStatus(ProcessInstanceNodeRecordStatusEnum.JXZ.getCode());
        if (processInstanceNodeRecordParamDto.getNodeType() != null && processInstanceNodeRecordParamDto.getNodeType() == NodeTypeEnum.END.getValue().intValue()) {
            processNodeRecord.setStatus(ProcessInstanceNodeRecordStatusEnum.YJS.getCode());

        }

        //设置来源的上级id
        String lastNodeId = com.cxygzl.biz.utils.NodeUtil.getLastNodeId(flowId, nodeId, parentNodeId);
        processNodeRecord.setParentNodeId(lastNodeId);

        this.save(processNodeRecord);


        //查询父级
        Process process = processService.getByFlowId(flowId);
        final Node rootNode = JsonUtil.parseObject(process.getProcess(), Node.class);
        Node parentNode = NodeUtil.getParentNode(rootNode, nodeId, false);

        //当前流程
        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.lambdaQuery()
                .eq(ProcessInstanceRecord::getProcessInstanceId, processInstanceNodeRecordParamDto.getProcessInstanceId())
                .one();
        Node currentProcessRootNode = JsonUtil.parseObject(processInstanceRecord.getProcess(), Node.class);


        if (parentNode != null) {
            if (parentNode.getType().intValue() == NodeTypeEnum.EXCLUSIVE_GATEWAY.getValue()) {

                //处理排他分支为线性
                NodeUtil.handleExclusiveGatewayAsLine(currentProcessRootNode, parentNode.getId(), nodeId, null);
                processInstanceRecord.setProcess(JsonUtil.toJSONString(currentProcessRootNode));
            }
        }

        log.info("{}-{}上级跳转过来的id:{}", nodeId, processInstanceNodeRecordParamDto.getNodeName(), parentNodeId);


        if (StrUtil.startWith(parentNodeId, "REVOKE_") && StrUtil.endWith(parentNodeId, "_merge_gateway")) {
            //撤回过来的
            String redisKey = StrUtil.format("revoke_process_temp_{}_{}",
                    processInstanceNodeRecordParamDto.getProcessInstanceId(),
                    nodeId
            );
            Object o = redisTemplate.opsForValue().get(redisKey);
            redisTemplate.delete(redisKey);
            processInstanceRecord.setProcess(Convert.toStr(o));
            currentProcessRootNode = JsonUtil.parseObject(processInstanceRecord.getProcess(), Node.class);


        } else if (StrUtil.isNotBlank(parentNodeId)) {
            //说明是跳转过来的 要重新构建流程树

            Node currentNode = processNodeDataService.getNode(flowId, nodeId).getData();
            // currentNode.setExecutionId(processNodeRecordParamDto.getExecutionId());

            NodeUtil.handleChildrenAfterJump(currentProcessRootNode, parentNodeId, currentNode);
            processInstanceRecord.setProcess(JsonUtil.toJSONString(currentProcessRootNode));

        }

        //设置executionId
        NodeUtil.handleNodeAddExecutionIdFlowUniqueId(currentProcessRootNode,
                nodeId,
                processInstanceNodeRecordParamDto.getExecutionId(),
                processInstanceNodeRecordParamDto.getFlowUniqueId());
        processInstanceRecord.setProcess(JsonUtil.toJSONString(currentProcessRootNode));

        //判断是聚合网关--处理条件分支和包容分支 删除没用执行的
        if (StrUtil.endWith(processInstanceNodeRecordParamDto.getNodeId(), MERGE_GATEWAY_FLAG)) {
            Node node = processNodeDataService.getNode(processInstanceNodeRecordParamDto.getFlowId(),
                    StrUtil.replace(processInstanceNodeRecordParamDto.getNodeId(), MERGE_GATEWAY_FLAG, "")).getData();
            if (node != null) {


                if (node.getType().intValue() == NodeTypeEnum.EXCLUSIVE_GATEWAY.getValue()) {
                    //排他
                    NodeUtil.handleExclusiveGatewayAsLine(currentProcessRootNode, node.getId(), null, null);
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

                    NodeUtil.handleInclusiveGatewayAsLine(currentProcessRootNode, node.getId(), p.getExecutionId(), p.getFlowUniqueId(),
                            processInstanceNodeRecordParamDtos, null);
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
                .set(ProcessInstanceNodeRecord::getStatus, ProcessInstanceNodeRecordStatusEnum.YJS.getCode())
                .set(ProcessInstanceNodeRecord::getEndTime, new Date())
                .set(ProcessInstanceNodeRecord::getData, processInstanceNodeRecordParamDto.getData())
                .eq(ProcessInstanceNodeRecord::getProcessInstanceId, processInstanceId)
                .eq(ProcessInstanceNodeRecord::getStatus, ProcessInstanceNodeRecordStatusEnum.JXZ.getCode())
                .eq(ProcessInstanceNodeRecord::getNodeId, processInstanceNodeRecordParamDto.getNodeId())
                .eq(ProcessInstanceNodeRecord::getTenantId, TenantUtil.get())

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
        this.lambdaUpdate().set(ProcessInstanceNodeRecord::getStatus, ProcessInstanceNodeRecordStatusEnum.YCX.getCode())
                .eq(ProcessInstanceNodeRecord::getProcessInstanceId, processInstanceId)
                .eq(ProcessInstanceNodeRecord::getTenantId, TenantUtil.get())
                .eq(ProcessInstanceNodeRecord::getNodeId, nodeId)
                .eq(ProcessInstanceNodeRecord::getStatus, ProcessInstanceNodeRecordStatusEnum.JXZ.getCode())
                .update(new ProcessInstanceNodeRecord());
        return R.success();
    }

    /**
     * 清理数据
     *
     * @param uniqueId      流程唯一id
     * @param flowIdList    process表 流程id集合
     * @param processIdList process表的注解id集合
     * @param tenantId      租户id
     */
    @Override
    public void clearProcess(String uniqueId, List<String> flowIdList, List<Long> processIdList, String tenantId) {

        this.lambdaUpdate()
                .in(ProcessInstanceNodeRecord::getFlowId, flowIdList)
                .eq(ProcessInstanceNodeRecord::getTenantId, tenantId)
                .remove();
    }
}
