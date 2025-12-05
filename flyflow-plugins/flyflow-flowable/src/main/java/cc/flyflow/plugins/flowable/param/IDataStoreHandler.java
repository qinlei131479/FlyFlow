package cc.flyflow.plugins.flowable.param;

import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.outer.api.utils.JsonUtil;

/**
 * 数据处理接口
 */
public interface IDataStoreHandler {
    /**
     * 节点数据存储
     *
     * @param flowId   流程id
     * @param mainNodeId   节点id
     * @param data     数据
     * @param tenantId
     */
    void saveAll(String flowId, String mainNodeId, Object data, String tenantId);

    /**
     * 节点数据存储
     *
     * @param flowId
     * @param mainNodeId
     * @param tenantId
     * @param data
     */
    void saveNode(String flowId, String mainNodeId, String tenantId, Node data);

    /**
     * 获取节点数据
     *
     * @param flowId   流程id
     * @param mainNodeId   节点id
     * @param tenantId
     * @return
     */
    String get(String flowId, String mainNodeId, String tenantId);


    default Node getNode(String flowId, String mainNodeId, String tenantId) {

        String text = this.get(flowId, mainNodeId, tenantId);
        return JsonUtil.parseObject(text, Node.class);

    }


}
