package cc.flyflow.inner.api.api.upms;

import java.util.Map;
import java.util.Set;

/**
 * @className: AgentUserApi
 * @author: xiaoge
 * @date: 2025/9/28 16:48
 * @Version: 1.0
 * @description:
 */
public interface AgentUserApi {

    /**
     * 获取代理人数据
     *
     * @param userIdSet
     * @param tenantId
     * @return key是被代理人  value是代理人
     */
    Map<String, String> queryAgentUserMap(Set<String> userIdSet, String tenantId);
}
