package com.cxygzl.biz.strategy.node.impl;

import com.cxygzl.biz.strategy.node.NodeStrategy;
import com.cxygzl.biz.vo.node.NodeFormatUserVo;
import com.cxygzl.biz.vo.node.NodeShowVo;
import com.cxygzl.common.constants.NodeTypeEnum;
import com.cxygzl.common.dto.flow.Node;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class SignContractNodeStrategy implements NodeStrategy, InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(NodeTypeEnum.SIGN_CONTRACT.getValue());
    }

    @Override
    public void handleNodeShow(Map<String, Object> paramMap, String nodeId, List<NodeFormatUserVo> nodeFormatUserVoList,
                               String processInstanceId, Node node, NodeShowVo nodeVo, List<String> selectUserNodeIdList) {
                handleUserNode(node,nodeVo,selectUserNodeIdList,paramMap,processInstanceId,
                        NodeTypeEnum.SIGN_CONTRACT.getValue(),nodeFormatUserVoList);
    }
}
