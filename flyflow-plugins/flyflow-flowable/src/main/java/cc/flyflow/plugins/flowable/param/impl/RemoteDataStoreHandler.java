package cc.flyflow.plugins.flowable.param.impl;

import cc.flyflow.plugins.flowable.param.IDataStoreHandler;
import cc.flyflow.plugins.flowable.utils.BizHttpUtil;
import cc.flyflow.outer.api.dto.ParamDataDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.outer.api.utils.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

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
     * @param mainNodeId      节点id
     * @param data          数据
     * @param tenantId
     */
    @Override
    public void saveAll(String paramGroupKey, String mainNodeId, Object data, String tenantId) {
        ParamDataDto paramDataDto = new ParamDataDto();
        paramDataDto.setParamGroupKey(paramGroupKey);
        paramDataDto.setParamKey(mainNodeId);
        paramDataDto.setTenantId(tenantId);
        paramDataDto.setData(JsonUtil.toJSONString(data));
        BizHttpUtil.saveParamData(paramDataDto, tenantId);
    }

    /**
     * 节点数据存储
     *
     * @param flowId   流程id
     * @param mainNodeId   节点id
     * @param tenantId
     * @param data     数据
     */
    @Override
    public void saveNode(String flowId, String mainNodeId, String tenantId, Node data) {
        log.debug("flowId={} mainNodeId={} data={}", flowId, mainNodeId, data);
        saveAll(flowId, mainNodeId, data, tenantId);

    }



    /**
     * 获取节点数据
     *
     * @param paramGroupKey 流程id
     * @param mainNodeId      节点id
     * @param tenantId
     * @return
     */
    @Override
    public String get(String paramGroupKey, String mainNodeId, String tenantId) {
        R<String> r = BizHttpUtil.queryParamValue(paramGroupKey, mainNodeId, tenantId);
        log.debug("flowId={} mainNodeId={} data={} tenantId={}", paramGroupKey, mainNodeId, JsonUtil.toJSONString(r), tenantId);
        return r.getData();


    }
}
