package cc.flyflow.biz.strategy.node.impl;

import cc.flyflow.biz.constants.ProcessInstanceNodeRecordStatusEnum;
import cc.flyflow.biz.entity.ProcessInstanceNodeRecord;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.service.IProcessInstanceRecordService;
import cc.flyflow.biz.strategy.node.NodeStrategy;
import cc.flyflow.biz.utils.ThreadLocalBizUtil;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cc.flyflow.outer.api.dto.third.UserDto;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static cc.flyflow.biz.entity.table.ProcessInstanceRecordTableDef.PROCESS_INSTANCE_RECORD;

/**
 * @author xiaoge
 */
@Component
@Slf4j
public class SubProcessNodeStrategy implements NodeStrategy, InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(NodeTypeEnum.SUB_PROCESS.getValue());
    }

    /**
     * 处理节点基础信息
     *
     * @param nodeShowVo        显示的节点对象
     * @param node              业务节点
     * @param processInstanceId 流程实例id
     */
    @Override
    public void handleNodeBaseInfo(NodeShowVo nodeShowVo, Node node, String processInstanceId) {
        //节点唯一id
        String mainNodeUniqueId = node.getMainNodeUniqueId();
        ProcessInstanceNodeRecord processNodeRecord = null;
        if (CharSequenceUtil.isAllNotBlank(mainNodeUniqueId, processInstanceId)) {
            //节点执行了

            List<ProcessInstanceNodeRecord> processInstanceNodeRecordList = ThreadLocalBizUtil.getProcessInstanceNodeRecordList();

            List<ProcessInstanceNodeRecord> processNodeRecordList = processInstanceNodeRecordList.stream()
                    .filter(w -> CharSequenceUtil.equals(w.getMainNodeUniqueId(), mainNodeUniqueId))
                    .filter(w ->node.getId().equals(w.getMainNodeId()))
                    .toList();

            ProcessInstanceNodeRecord processInstanceNodeRecordOfEnd = processNodeRecordList.stream()
                    .filter(w -> ObjectUtil.equals(w.getStartEndMainNodeType(), FlyFlowConstant.ProcessMainNodeStartEndType.END))
                    .findFirst().orElse(null);

            processNodeRecord = processNodeRecordList.get(0);

            //默认进行中
            nodeShowVo.setStatus(ProcessInstanceNodeRecordStatusEnum.JXZ.getValue());
            if (processInstanceNodeRecordOfEnd != null) {
                nodeShowVo.setStatus(ProcessInstanceNodeRecordStatusEnum.YJS.getValue());
                processNodeRecord = processInstanceNodeRecordOfEnd;

            }else{
                //判断是否有撤销的
                ProcessInstanceNodeRecord processInstanceNodeRecordYcx = processNodeRecordList.stream()
                        .filter(w -> ObjectUtil.equals(w.getStatus(), ProcessInstanceNodeRecordStatusEnum.YCX.getValue()))
                        .findFirst().orElse(null);
                if (processInstanceNodeRecordYcx != null) {
                    nodeShowVo.setStatus(ProcessInstanceNodeRecordStatusEnum.YCX.getValue());
                }
            }


            nodeShowVo.setMainNodeUniqueId(mainNodeUniqueId);
            nodeShowVo.setProcessInstanceId(processInstanceId);

        }

        if (CharSequenceUtil.isAllNotBlank(processInstanceId, node.getMainNodeUniqueId()) && processNodeRecord != null) {

            //处理时间显示

            nodeShowVo.setShowTimeStr(cc.flyflow.outer.api.utils.DateUtil.dateShow(processNodeRecord.getStartTime()));
            if (processNodeRecord.getEndTime() != null) {
                nodeShowVo.setShowTimeStr(cc.flyflow.outer.api.utils.DateUtil.dateShow(processNodeRecord.getEndTime()));
            }


        }



        //子流程
        ArrayList<NodeShowVo.SubProcessShowVo> subProcessShowVoList = new ArrayList<>();

        if (CharSequenceUtil.isAllNotBlank(processInstanceId, node.getMainNodeUniqueId())) {

            List<ProcessInstanceNodeRecord> processInstanceNodeRecordList = ThreadLocalBizUtil.getProcessInstanceNodeRecordList();

            List<ProcessInstanceNodeRecord> processNodeRecordList = processInstanceNodeRecordList.stream()
                    .filter(w -> CharSequenceUtil.equals(w.getMainNodeUniqueId(), mainNodeUniqueId))
                    .filter(w -> node.getId().equals(w.getMainNodeId()))
                    .toList();

            Set<String> nodeUniqueIdSet = processNodeRecordList.stream().map(ProcessInstanceNodeRecord::getNodeUniqueId).collect(Collectors.toSet());

            IProcessInstanceRecordService processInstanceRecordService = SpringUtil.getBean(IProcessInstanceRecordService.class);
            //查询当前节点的子流程
            List<ProcessInstanceRecord> subProcessList = processInstanceRecordService
                    .list(QueryWrapper.create().select(PROCESS_INSTANCE_RECORD.DEFAULT_COLUMNS)
                            .in(ProcessInstanceRecord::getParentProcessNodeUniqueId,  nodeUniqueIdSet));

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

    @Override
    public void handleNodeShow(Map<String, Object> paramMap,
                               String mainNodeId,
                               String processInstanceId,
                               Node node,
                               NodeShowVo nodeVo,
                               List<String> selectUserNodeIdList,
                               String flowId,
                               String tenantId,
                               String processTenantId,
                               String currentTaskId,
                               String currentMainNodeIdOfTask, String currentNodeUniqueIdOfTask, String currentNodeIdOfTask, String currentMainNodeUniqueIdOfTask) {





    }
}
