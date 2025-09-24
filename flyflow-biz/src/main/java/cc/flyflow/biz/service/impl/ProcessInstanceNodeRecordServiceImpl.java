package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.constants.ProcessInstanceNodeRecordStatusEnum;
import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.entity.ProcessInstanceNodeRecord;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.entity.ProcessInstanceSignContractNodeFileRecord;
import cc.flyflow.biz.mapper.ProcessInstanceNodeRecordMapper;
import cc.flyflow.biz.service.*;
import cc.flyflow.biz.utils.WordUtil;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.NodeTypeEnum;
import cc.flyflow.common.dto.ProcessInstanceNodeRecordParamDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.FormItemVO;
import cc.flyflow.common.dto.flow.HttpSettingData;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.UploadValue;
import cc.flyflow.common.dto.flow.node.SignContractNode;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.inner.api.utils.NodeUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Opt;
import cn.hutool.core.util.StrUtil;
import com.baomidou.lock.annotation.Lock4j;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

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

    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private IProcessInstanceSignContractNodeFileRecordService processInstanceSignContractNodeFileRecordService;

    /**
     * 节点开始
     *
     * @param processInstanceNodeRecordParamDto
     * @return
     */
    @Lock4j(keys = {"#p0.processInstanceId"}, expire = 60000, acquireTimeout = 60000,name = "startNodeEvent")
    @Override
    public R startNodeEvent(ProcessInstanceNodeRecordParamDto processInstanceNodeRecordParamDto) {
        log.info("节点开始事件开始了：{}",processInstanceNodeRecordParamDto.getProcessInstanceId());

        try {
            String flowId = processInstanceNodeRecordParamDto.getFlowId();

            String nodeId = processInstanceNodeRecordParamDto.getNodeId();
            String parentNodeId = processInstanceNodeRecordParamDto.getParentNodeId();
            String executionId = processInstanceNodeRecordParamDto.getExecutionId();


            String processInstanceId = processInstanceNodeRecordParamDto.getProcessInstanceId();
            {
                //判断是否存在同一个节点 执行中了
                Long count = this
                 .count(QueryWrapper.create()       .eq(ProcessInstanceNodeRecord::getProcessInstanceId,
                                 processInstanceId)
                         .eq(ProcessInstanceNodeRecord::getNodeId,
                                 processInstanceNodeRecordParamDto.getNodeId())
                         .eq(
                                 ProcessInstanceNodeRecord::getTenantId,
                                 processInstanceNodeRecordParamDto.getTenantId(),StrUtil.isNotBlank(processInstanceNodeRecordParamDto.getTenantId()))
                         .eq(ProcessInstanceNodeRecord::getExecutionId,
                                 executionId)
                         .eq(ProcessInstanceNodeRecord::getStatus, ProcessInstanceNodeRecordStatusEnum.JXZ.getValue()));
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


            Node currentNode = processNodeDataService.getNode(flowId, nodeId).getData();
            if (StrUtil.isNotBlank(parentNodeId)) {

                //说明是跳转过来的 要重新构建流程树





                //驳回前的执行id
                String parentExecutionId = null;
                {
                    List<ProcessInstanceNodeRecord> instanceNodeRecordList = this

                            .list(QueryWrapper.create()  .eq(ProcessInstanceNodeRecord::getProcessInstanceId, processInstanceId)
                                    .eq(ProcessInstanceNodeRecord::getNodeId, parentNodeId)
                                    .orderBy(ProcessInstanceNodeRecord::getCreateTime,false));
                    ProcessInstanceNodeRecord processInstanceNodeRecord = instanceNodeRecordList.get(0);
                    parentExecutionId = processInstanceNodeRecord.getExecutionId();
                }

                //跳转过来的节点
                Node jumpNode = processNodeDataService.getNode(flowId, parentNodeId).getData();

                //找出来跳转路径的网关执行id
                ProcessInstanceNodeRecord jumpNodeRelatedGateWayNodeInfo = cc.flyflow.biz.utils.NodeUtil.getJumpNodeRelatedGateWayNodeInfo(rootNode, parentNodeId, nodeId,
                        processInstanceId, executionId);
                String jumpNodeRelatedGatewayExectionId = Opt.ofNullable(jumpNodeRelatedGateWayNodeInfo).map(ProcessInstanceNodeRecord::getExecutionId).get();
                String jumpNodeRelatedGatewayNodeId = Opt.ofNullable(jumpNodeRelatedGateWayNodeInfo).map(ProcessInstanceNodeRecord::getNodeId).get();

                if (jumpNode != null && NodeTypeEnum.getByValue(jumpNode.getType()).getBranch()) {
                    NodeUtil.handleChildrenAfterJump(currentProcessRootNode, parentNodeId, parentExecutionId, currentNode, true,
                            jumpNodeRelatedGatewayExectionId, jumpNodeRelatedGatewayNodeId);
                } else {
                    NodeUtil.handleChildrenAfterJump(currentProcessRootNode, parentNodeId, parentExecutionId, currentNode, false,
                            jumpNodeRelatedGatewayExectionId,jumpNodeRelatedGatewayNodeId);
                }


                processInstanceRecord.setProcess(JsonUtil.toJSONString(currentProcessRootNode));

            }

            //设置executionId
            if(!FlyFlowConstant.VariableKey.START_NODE.equals(nodeId)) {
                //不是发起节点  即不是root节点 才设置执行id
                cc.flyflow.biz.utils.NodeUtil.handleNodeAddExecutionId(currentProcessRootNode,
                        nodeId,
                        executionId,processInstanceNodeRecordParamDto.getNodeUniqueId()
                );
            }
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
                        List<ProcessInstanceNodeRecord> processNodeRecordList = this.list(QueryWrapper.create().eq(ProcessInstanceNodeRecord::getProcessInstanceId,
                                processInstanceRecord.getProcessInstanceId()).orderBy(ProcessInstanceNodeRecord::getCreateTime,false));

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



            //判断若是签署合同节点 需要生成合同模板
            if (currentNode!=null&&currentNode.getType() == NodeTypeEnum.SIGN_CONTRACT.getValue().intValue()) {
                SignContractNode signContractNode= (SignContractNode) currentNode;
                String pdfUrl = signContractNode.getPdfUrl();
                UploadValue template = signContractNode.getTemplate();
                if(StrUtil.isBlank(pdfUrl)){
                    //没有生成pdf url
                    List<HttpSettingData> paramList = signContractNode.getParamList();

                    //生成填充的word然后转成pdfurl
                    String formItems = process.getFormItems();
                    List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItems, FormItemVO.class);

                    pdfUrl = WordUtil.replaceWordVariables(processInstanceNodeRecordParamDto.getProcessVariables(), paramList, template.getUrl(), formItemVOList);
                }

                //保存到节点下的合同签署列表
                ProcessInstanceSignContractNodeFileRecord entity = new ProcessInstanceSignContractNodeFileRecord();
                entity.setFlowId(processInstanceNodeRecordParamDto.getFlowId());
                entity.setProcessInstanceId(processInstanceNodeRecordParamDto.getProcessInstanceId());
                entity.setNodeId(processInstanceNodeRecordParamDto.getNodeId());
                entity.setNodeUniqueId(processInstanceNodeRecordParamDto.getNodeUniqueId());
                entity.setFileUrl(pdfUrl);
                entity.setFileName(template.getName());
                processInstanceSignContractNodeFileRecordService.save(entity);

            }

            return R.success();
        } finally {
            log.info("节点开始事件结束了：{}",processInstanceNodeRecordParamDto.getProcessInstanceId());
        }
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


        this.updateChain()
                .set(ProcessInstanceNodeRecord::getStatus, ProcessInstanceNodeRecordStatusEnum.YJS.getValue())
                .set(ProcessInstanceNodeRecord::getEndTime, new Date())
                .set(ProcessInstanceNodeRecord::getData, processInstanceNodeRecordParamDto.getData())
                .eq(ProcessInstanceNodeRecord::getProcessInstanceId, processInstanceId)
                .eq(ProcessInstanceNodeRecord::getStatus, ProcessInstanceNodeRecordStatusEnum.JXZ.getValue())
                .eq(ProcessInstanceNodeRecord::getNodeId, processInstanceNodeRecordParamDto.getNodeId())
                .eq(ProcessInstanceNodeRecord::getTenantId, processInstanceNodeRecordParamDto.getTenantId())

                .update();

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
        this.updateChain().set(ProcessInstanceNodeRecord::getStatus, ProcessInstanceNodeRecordStatusEnum.YCX.getValue())
                .eq(ProcessInstanceNodeRecord::getProcessInstanceId, processInstanceId)
                .eq(ProcessInstanceNodeRecord::getTenantId, processInstanceNodeRecordParamDto.getTenantId())
                .eq(ProcessInstanceNodeRecord::getNodeId, nodeId)
                .eq(ProcessInstanceNodeRecord::getStatus, ProcessInstanceNodeRecordStatusEnum.JXZ.getValue())
                .update();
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


        this

                .remove(QueryWrapper.create() .in(ProcessInstanceNodeRecord::getFlowId, flowIdList,CollUtil.isNotEmpty(flowIdList))
                        .in(ProcessInstanceNodeRecord::getProcessInstanceId,
                                processInstanceIdList,CollUtil.isNotEmpty(processInstanceIdList))
                        .eq(ProcessInstanceNodeRecord::getTenantId, tenantId));
    }
}
