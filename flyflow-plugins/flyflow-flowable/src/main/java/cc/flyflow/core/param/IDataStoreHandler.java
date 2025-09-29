package cc.flyflow.core.param;

import cc.flyflow.outer.api.dto.ParamDataDto;
import cc.flyflow.outer.api.dto.flow.node.Node;
import cc.flyflow.outer.api.utils.JsonUtil;

import java.util.List;

/**
 * 数据处理接口
 */
public interface IDataStoreHandler {
    /**
     * 节点数据存储
     *
     * @param flowId   流程id
     * @param nodeId   节点id
     * @param data     数据
     * @param tenantId
     */
    void saveAll(String flowId, String nodeId, Object data, String tenantId);

    /**
     * 节点数据存储
     *
     * @param flowId
     * @param nodeId
     * @param tenantId
     * @param data
     */
    void saveNode(String flowId, String nodeId, String tenantId, Node data);

    /**
     * 获取节点数据
     *
     * @param flowId   流程id
     * @param nodeId   节点id
     * @param tenantId
     * @return
     */
    String get(String flowId, String nodeId, String tenantId);


    /**
     * 根据条件组key查询 所有内容
     *
     * @param paramGroupKey
     * @return
     */
    List<ParamDataDto> queryParamListByGroupKey(String paramGroupKey, String tenantId);

    default Node getNode(String flowId, String nodeId, String tenantId) {
        try {
            String text = this.get(flowId, nodeId, tenantId);
            return JsonUtil.parseObject(text, Node.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


}
