package cc.flyflow.biz.strategy.node.impl;

import cc.flyflow.biz.entity.ProcessInstanceAssignUserRecord;
import cc.flyflow.biz.strategy.node.NodeStrategy;
import cc.flyflow.biz.utils.ThreadLocalBizUtil;
import cc.flyflow.biz.vo.node.NodeFormatUserVo;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.common.constants.NodeTypeEnum;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.constants.SealMethodEnum;
import cc.flyflow.common.constants.SealTypeEnum;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.SignContractNode;
import cc.flyflow.common.service.biz.IRemoteService;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
public class SignContractNodeStrategy implements NodeStrategy, InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(NodeTypeEnum.SIGN_CONTRACT.getValue());
    }

    @Override
    public void handleNodeShow(Map<String, Object> paramMap, String nodeId, List<NodeFormatUserVo> nodeFormatUserVoList,
                               String processInstanceId, Node node, NodeShowVo nodeVo, List<String> selectUserNodeIdList, String flowId, String tenantId, String processTenantId, String currentTaskId, String currentNodeIdOfTask) {
        if (StrUtil.isAllNotBlank(node.getNodeUniqueId())){
            //执行到这个节点了

            List<ProcessInstanceAssignUserRecord> templist = ThreadLocalBizUtil.getProcessInstanceAssignUserRecordList();
            List<ProcessInstanceAssignUserRecord> processInstanceAssignUserRecordList = templist.stream()
                    .filter(w -> StrUtil.equals(w.getNodeUniqueId(), node.getNodeUniqueId())).collect(Collectors.toList());

            buildNodeExecutionSignContractNodeInfo(node,paramMap,processInstanceId,nodeFormatUserVoList,flowId,tenantId,processTenantId);
            //处理状态
            Set<String> idSet=new HashSet<>();
            for (NodeFormatUserVo nodeFormatUserVo : nodeFormatUserVoList) {

                ProcessInstanceAssignUserRecord processInstanceAssignUserRecord = processInstanceAssignUserRecordList.stream()
                        .filter(w -> StrUtil.equals(w.getUserId(), nodeFormatUserVo.getId()))
                        .filter(a->!idSet.contains(a.getId()))
                        .findFirst().orElse(null);
                if (processInstanceAssignUserRecord != null) {
                    idSet.add(processInstanceAssignUserRecord.getId());
                    nodeFormatUserVo.setStatus(processInstanceAssignUserRecord.getStatus());

                }
            }
            //处理任务描述啥的
            Set<String> taskIdList = processInstanceAssignUserRecordList.stream().map(ProcessInstanceAssignUserRecord::getTaskId).collect(Collectors.toSet());
            buildUserDesc(nodeVo, taskIdList);


        }else{
            buildNodeExecutionSignContractNodeInfo(node,paramMap,processInstanceId,nodeFormatUserVoList,flowId,tenantId,processTenantId);
        }

    }
    /**
     * 合同节点 未执行  签署人信息
     * @param node
     * @param paramMap
     * @param processInstanceId
     * @param nodeFormatUserVoList
     * @param flowId
     * @param tenantId
     * @param processTenantId
     */
    public void buildNodeExecutionSignContractNodeInfo(Node node, Map<String, Object> paramMap, String processInstanceId,
                                                        List<NodeFormatUserVo> nodeFormatUserVoList, String flowId, String tenantId, String processTenantId){

        SignContractNode signContractNode= (SignContractNode) node;


        Integer sealMethod = signContractNode.getSealMethod();


        List<SignContractNode.FreeConfig> configList=new ArrayList<>();
        if (sealMethod == SealMethodEnum.KEYWORDS.getValue().intValue()) {
            //关键字
            List<SignContractNode.KeywordsConfig> keywordsConfigList = signContractNode.getKeywordsConfigList();
            configList.addAll(keywordsConfigList);


        }
        if (sealMethod == SealMethodEnum.COORDINATES.getValue().intValue()) {
            //坐标
            List<SignContractNode.CoordinatesConfig> coordinatesConfigList = signContractNode.getCoordinatesConfigList();
            configList.addAll(coordinatesConfigList);


        }
        if (sealMethod == SealMethodEnum.FREE.getValue().intValue()) {
            //自由
            List<SignContractNode.FreeConfig> freeConfigList = signContractNode.getFreeConfigList();
            configList.addAll(freeConfigList);


        }

        List<NodeUser> nodeUserList=new ArrayList<>();
        for (SignContractNode.FreeConfig freeConfig : configList) {

            Integer sealType = freeConfig.getSealType();
            if (sealType != SealTypeEnum.PERSONAL_SEAL.getValue().intValue()) {
                IRemoteService bean = SpringUtil.getBean(IRemoteService.class);
                //根据公章类型查询管理人
                String userId = bean.querySealAdministrator(sealType).getData();

                if(StrUtil.isNotBlank(userId)) {
                    NodeUser nodeUser = NodeUser.builder().id(userId).type(NodeUserTypeEnum.USER.getValue()).build();
                    nodeUserList.add(nodeUser);
                }
            } else {
                String userId = freeConfig.getUserId();
                NodeUser nodeUser = NodeUser.builder().id(userId).type(NodeUserTypeEnum.USER.getValue()).build();

                nodeUserList.add(nodeUser);

            }
        }
        List<NodeFormatUserVo> nodeFormatUserVos = buildBatchUser(nodeUserList,
                false, processTenantId, false);


        nodeFormatUserVoList.addAll(nodeFormatUserVos);
    }


}
