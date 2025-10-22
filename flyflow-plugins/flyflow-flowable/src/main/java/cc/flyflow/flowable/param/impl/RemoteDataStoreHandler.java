package cc.flyflow.flowable.param.impl;

import cc.flyflow.flowable.param.IDataStoreHandler;
import cc.flyflow.flowable.utils.BizHttpUtil;
import cc.flyflow.outer.api.dto.ParamDataDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.outer.api.utils.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 远程存储数据处理器
 */
@Component
@Slf4j
@Lazy
public class RemoteDataStoreHandler implements IDataStoreHandler {

    /**
     * 节点数据存储
     *
     * @param paramGroupKey 流程id
     * @param paramKey      节点id
     * @param data          数据
     * @param tenantId
     */
    @Override
    public void saveAll(String paramGroupKey, String paramKey, Object data, String tenantId) {
        ParamDataDto paramDataDto = new ParamDataDto();
        paramDataDto.setParamGroupKey(paramGroupKey);
        paramDataDto.setParamKey(paramKey);
        paramDataDto.setTenantId(tenantId);
        paramDataDto.setData(JsonUtil.toJSONString(data));
        BizHttpUtil.saveParamData(paramDataDto, tenantId);
    }

    /**
     * 节点数据存储
     *
     * @param flowId   流程id
     * @param nodeId   节点id
     * @param tenantId
     * @param data     数据
     */
    @Override
    public void saveNode(String flowId, String nodeId, String tenantId, Node data) {
        log.debug("flowId={} nodeId={} data={}", flowId, nodeId, data);
        saveAll(flowId, nodeId, data, tenantId);

    }

    /**
     * 根据条件组key查询 所有内容
     *
     * @param paramGroupKey
     * @param tenantId
     * @return
     */
    @Override
    public List<ParamDataDto> queryParamListByGroupKey(String paramGroupKey, String tenantId) {
        return BizHttpUtil.queryParamListByGroupKey(paramGroupKey, tenantId);
    }

    /**
     * 获取节点数据
     *
     * @param paramGroupKey 流程id
     * @param paramKey      节点id
     * @param tenantId
     * @return
     */
    @Override
    public String get(String paramGroupKey, String paramKey, String tenantId) {
        R<String> r = BizHttpUtil.queryParamValue(paramGroupKey, paramKey, tenantId);
        log.debug("flowId={} nodeId={} data={} tenantId={}", paramGroupKey, paramKey, JsonUtil.toJSONString(r), tenantId);
        return r.getData();


    }
}
