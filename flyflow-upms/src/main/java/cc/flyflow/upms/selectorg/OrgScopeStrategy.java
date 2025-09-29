package cc.flyflow.upms.selectorg;

import cc.flyflow.outer.api.dto.flow.node.FromOtherNodeScope;
import cc.flyflow.upms.dto.response.OrgSelectShowVo;

/**
 * 节点策略
 */
public interface OrgScopeStrategy {

    /**
     * 策略注册方法
     *
     * @param key
     */
    default void afterPropertiesSet(int key) {
        OrgStrategyFactory.registerScope(key, this);
    }

    /**
     * 构建显示对象
     *
     * @param deptId
     * @return
     */
    OrgSelectShowVo build(FromOtherNodeScope fromOtherNodeScope, String deptId);

}
