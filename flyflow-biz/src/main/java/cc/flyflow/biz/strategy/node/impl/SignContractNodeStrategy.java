package cc.flyflow.biz.strategy.node.impl;

import cc.flyflow.biz.entity.ProcessInstanceAssignUserRecord;
import cc.flyflow.biz.strategy.node.NodeStrategy;
import cc.flyflow.biz.utils.ThreadLocalBizUtil;
import cc.flyflow.biz.vo.ProcessFormatNodeApproveDescVo;
import cc.flyflow.biz.vo.node.NodeFormatUserCombineVo;
import cc.flyflow.biz.vo.node.NodeFormatUserVo;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.inner.api.api.cert.CorpCertApi;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cc.flyflow.outer.api.constants.NodeUserTypeEnum;
import cc.flyflow.outer.api.constants.SealMethodEnum;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.SignContractNode;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cn.hutool.core.text.CharSequenceUtil;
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
    public void handleNodeShow(Map<String, Object> paramMap, String mainNodeId,
                               String processInstanceId, Node node, NodeShowVo nodeVo, List<String> selectUserNodeIdList, String flowId, String tenantId, String processTenantId, String currentTaskId, String currentMainNodeIdOfTask, String currentNodeUniqueIdOfTask, String currentNodeIdOfTask, String currentMainNodeUniqueIdOfTask) {
        if (CharSequenceUtil.isAllNotBlank(node.getMainNodeUniqueId())) {
            //执行到这个节点了

            List<ProcessInstanceAssignUserRecord> templist = ThreadLocalBizUtil.getProcessInstanceAssignUserRecordList();
            List<ProcessInstanceAssignUserRecord> processInstanceAssignUserRecordList = templist.stream()
                    .filter(w -> CharSequenceUtil.equals(w.getMainNodeUniqueId(), node.getMainNodeUniqueId())).toList();

            List<NodeFormatUserVo> nodeFormatUserVoList = buildNodeExecutionSignContractNodeInfo(node, processTenantId);
            //处理状态
            Set<String> idSet = new HashSet<>();
            for (NodeFormatUserVo nodeFormatUserVo : nodeFormatUserVoList) {

                ProcessInstanceAssignUserRecord processInstanceAssignUserRecord = processInstanceAssignUserRecordList.stream()
                        .filter(w -> CharSequenceUtil.equals(w.getUserId(), nodeFormatUserVo.getId()))
                        .filter(a -> !idSet.contains(a.getId()))
                        .findFirst().orElse(null);
                if (processInstanceAssignUserRecord != null) {
                    idSet.add(processInstanceAssignUserRecord.getId());
                    nodeFormatUserVo.setStatus(processInstanceAssignUserRecord.getStatus());

                }
            }
            //处理任务描述啥的
            Set<String> taskIdList = processInstanceAssignUserRecordList.stream().map(ProcessInstanceAssignUserRecord::getTaskId).collect(Collectors.toSet());
            List<ProcessFormatNodeApproveDescVo> processFormatNodeApproveDescVos = buildUserDesc(taskIdList);

            nodeVo.setNodeFormatUserCombineVo(new NodeFormatUserCombineVo(nodeFormatUserVoList,processFormatNodeApproveDescVos));

        } else {
            List<NodeFormatUserVo> formatUserVoList = buildNodeExecutionSignContractNodeInfo(node, processTenantId);
            nodeVo.setNodeFormatUserCombineVo(new NodeFormatUserCombineVo(formatUserVoList,new ArrayList<>()));

        }

    }

    /**
     * 合同节点 未执行  签署人信息
     *
     * @param node
     * @param processTenantId
     */
    public     List<NodeFormatUserVo> buildNodeExecutionSignContractNodeInfo(Node node,
                                                                             String processTenantId) {


        SignContractNode signContractNode = (SignContractNode) node;


        Integer sealMethod = signContractNode.getSealMethod();


        List<SignContractNode.FreeConfig> configList = new ArrayList<>();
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

        List<NodeUser> nodeUserList = new ArrayList<>();
        for (SignContractNode.FreeConfig freeConfig : configList) {

            String sealType = freeConfig.getSealType();
            if (!FlyFlowConstant.SIGN_CONTRACT_PERSONAL_SEAL_KEY.equals(sealType)) {
                CorpCertApi bean = SpringUtil.getBean(CorpCertApi.class);
                //根据公章类型查询管理人
                String userId = bean.queryAdminIdBySealType(sealType).getData();

                if (CharSequenceUtil.isNotBlank(userId)) {
                    NodeUser nodeUser = NodeUser.builder().id(userId).type(NodeUserTypeEnum.USER.getValue()).build();
                    nodeUserList.add(nodeUser);
                }
            } else {
                List<NodeUser> nodeUser = freeConfig.getUser();


                nodeUserList.addAll(nodeUser);

            }
        }
      return  buildBatchUser(nodeUserList,
                false, processTenantId, false);

    }


}
