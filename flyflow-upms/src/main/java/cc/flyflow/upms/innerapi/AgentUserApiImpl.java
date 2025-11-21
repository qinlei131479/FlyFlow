package cc.flyflow.upms.innerapi;

import cc.flyflow.inner.api.api.upms.AgentUserApi;
import cc.flyflow.outer.api.constants.StatusEnum;
import cc.flyflow.outer.api.utils.TenantUtil;
import cc.flyflow.upms.entity.AgentUser;
import cc.flyflow.upms.service.ILocalAgentUserService;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
        ILocalAgentUserService localAgentUserService = SpringUtil.getBean(ILocalAgentUserService.class);
        return TenantUtil.setAndReverse(CharSequenceUtil.blankToDefault(tenantId, TenantUtil.get()), () -> {
            List<AgentUser> list = localAgentUserService.queryChain()
                    .in(AgentUser::getUserId, userIdSet)
                    .eq(AgentUser::getStatus, StatusEnum.ENABLE.getValue())
                    .lt(AgentUser::getStartDate, new Date())
                    .ge(AgentUser::getEndDate, new Date())
                    .list();

            return list.stream().collect(Collectors.toMap(AgentUser::getUserId, AgentUser::getTargetUserId));
        });
    }
}
