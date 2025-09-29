package cc.flyflow.biz.chain.node.impl;

import cc.flyflow.biz.chain.node.NodeChain;
import cc.flyflow.biz.chain.node.NodeHandler;
import cc.flyflow.biz.utils.BizNodeUtil;
import cc.flyflow.outer.api.dto.flow.node.Node;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2025/3/31 23:46
 */
@Slf4j
public class NodeOrderHandler implements NodeHandler {
    @Override
    public void initNode(Node node, NodeChain nodeChain, List<FormItemVO> formItemVOList) {
        log.info("开始标记节点顺序");
        BizNodeUtil.markNodeOrder(node, 0);
        nodeChain.handle(node, nodeChain, formItemVOList);
    }
}
