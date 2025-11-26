package cc.flyflow.biz.chain.node;

import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.outer.api.dto.form.FormItemVO;

import java.util.List;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2025/3/31 23:42
 */
public interface NodeHandler {

    void initNode(Node node, NodeChain nodeChain, List<FormItemVO> formItemVOList);

}
