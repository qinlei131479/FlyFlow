package cc.flyflow.core.node.impl;

import cc.flyflow.common.dto.ParamDataDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.core.node.IDataStoreHandler;
import cc.flyflow.core.utils.BizHttpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/**
 * 远程存储数据处理器
 */
@Component("remoteDateStore")
@Slf4j
@Lazy
public class RemoteDataStoreHandler implements IDataStoreHandler {

    /**
     * 节点数据存储
     *
     * @param paramGroupKey   流程id
     * @param paramKey   节点id
     * @param data     数据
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
    public void save(String flowId, String nodeId, String tenantId, Node data) {
        log.debug("flowId={} nodeId={} data={}", flowId, nodeId, data);
        saveAll(flowId,nodeId,data, tenantId);

    }

    /**
     * 获取节点数据
     *
     * @param paramGroupKey   流程id
     * @param paramKey   节点id
     * @param tenantId
     * @return
     */
    @Override
    public String get(String paramGroupKey, String paramKey, String tenantId) {




            R<String> r = BizHttpUtil.queryParamValue(paramGroupKey, paramKey,tenantId );


            log.debug("flowId={} nodeId={} data={} tenantId={}", paramGroupKey, paramKey, JsonUtil.toJSONString(r),tenantId);


            String data = r.getData();


            return data;

    }
}
