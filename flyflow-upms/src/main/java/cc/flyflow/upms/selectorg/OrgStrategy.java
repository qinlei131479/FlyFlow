package cc.flyflow.upms.selectorg;


import cc.flyflow.upms.dto.response.OrgSelectShowVo;

/**
 * 节点策略
 */
public interface OrgStrategy {

    /**
     * 策略注册方法
     *
     * @param key
     */
    default void afterPropertiesSet(String key) {
        OrgStrategyFactory.register(key, this);
    }

    /**
     * 构建显示对象
     *
     * @param deptId
     * @return
     */
    OrgSelectShowVo build(String deptId);

}
