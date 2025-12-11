package cc.flyflow.upms.innerapi;

import cc.flyflow.inner.api.api.upms.AgentUserApi;
import cc.flyflow.outer.api.constants.StatusEnum;
import cc.flyflow.outer.api.utils.TenantUtil;
import cc.flyflow.upms.entity.AgentUser;
import cc.flyflow.upms.service.ILocalAgentUserService;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @className: AgentUserApiImpl
 * @author: xiaoge
 * @date: 2025/9/28 16:48
 * @Version: 1.0
 * @description:
 */
@Component
public class AgentUserApiImpl implements AgentUserApi {
    /**
     * 获取代理人数据
     *
     * @param userIdSet
     * @param tenantId
     * @return key是被代理人  value是代理人
     */
    @Override
    public Map<String, String> queryAgentUserMap(Set<String> userIdSet, String tenantId) {
        return queryAgentUserMapOfInner(userIdSet, tenantId, 0);
    }

    private Map<String, String> queryAgentUserMapOfInner(Set<String> userIdSet, String tenantId, int level) {
        if (level > 10) {
            //防止死循环
            return new HashMap<>();
        }
        ILocalAgentUserService localAgentUserService = SpringUtil.getBean(ILocalAgentUserService.class);
        return TenantUtil.setAndReverse(CharSequenceUtil.blankToDefault(tenantId, TenantUtil.get()), () -> {
            List<AgentUser> list = localAgentUserService.queryChain()
                    .in(AgentUser::getUserId, userIdSet)
                    .eq(AgentUser::getStatus, StatusEnum.ENABLE.getValue())
                    .lt(AgentUser::getStartDate, new Date())
                    .ge(AgentUser::getEndDate, new Date())
                    .list();
            if (list.isEmpty()) {
                return new HashMap<>();
            }

            Map<String, String> agentMap = list.stream().collect(Collectors.toMap(AgentUser::getUserId, AgentUser::getTargetUserId));
            Collection<String> values = agentMap.values();
            //递归找到最终的代理人
            Map<String, String> childAgentUser = queryAgentUserMapOfInner(CollUtil.newHashSet(values), tenantId, level + 1);

            for (Map.Entry<String, String> entry : agentMap.entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue();
                String s = childAgentUser.get(value);
                if (StrUtil.isNotBlank(s)) {
                    agentMap.put(key, s);
                }
            }
            return agentMap;
        });
    }


}
