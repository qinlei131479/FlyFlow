package cc.flyflow.biz.chain.node;

import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.dto.flow.node.Node;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2025/3/31 23:41
 */
@Data
@Slf4j
public class NodeChain {

    private List<NodeHandler> nodeHandlerList = new ArrayList<>();

    private int index = 0;

    public NodeChain addHandler(NodeHandler nodeHandler) {
        nodeHandlerList.add(nodeHandler);
        return this;
    }

    public void handle(Node node, NodeChain nodeChain, List<FormItemVO> formItemVOList) {
        if (index == nodeHandlerList.size()) {
            return;
        }
        NodeHandler nodeHandler = nodeHandlerList.get(index);
        index++;
        nodeHandler.initNode(node, nodeChain, formItemVOList);

    }

}
