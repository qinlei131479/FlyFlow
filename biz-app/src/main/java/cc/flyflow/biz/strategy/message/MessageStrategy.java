package cc.flyflow.biz.strategy.message;

import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.common.dto.third.UserDto;

/**
 * 节点策略
 */
public interface MessageStrategy {

    /**
     * 策略注册方法
     *
     * @param key
     */
    default void afterPropertiesSet(String key) {
        MessageStrategyFactory.register(key, this);
    }

    /**
     * 构建消息标题
     *
     * @param processInstanceRecord
     * @param receiverUser
     * @param startUser
     * @param remark
     * @return
     */
    String buildTitle(ProcessInstanceRecord processInstanceRecord, UserDto receiverUser, UserDto startUser,String remark);

    /**
     * 构建消息内容
     *
     * @param processInstanceRecord
     * @param receiverUser
     * @param startUser
     * @param remark
     * @return
     */
    String buildContent(ProcessInstanceRecord processInstanceRecord, UserDto receiverUser, UserDto startUser,
                        String remark);

}
