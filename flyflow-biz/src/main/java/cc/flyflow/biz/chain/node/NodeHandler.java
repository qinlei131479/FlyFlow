package cc.flyflow.biz.chain.node;

import cc.flyflow.outer.api.dto.flow.node.Node;
import cc.flyflow.outer.api.dto.form.FormItemVO;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2025/3/31 23:42
 */
public interface NodeHandler {

    void initNode(Node node, NodeChain nodeChain, List<FormItemVO> formItemVOList);

}
