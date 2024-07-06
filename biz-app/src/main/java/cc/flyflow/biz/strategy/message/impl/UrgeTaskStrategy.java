package cc.flyflow.biz.strategy.message.impl;

import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.strategy.message.MessageStrategy;
import cc.flyflow.common.constants.MessageTypeEnum;
import cc.flyflow.common.dto.third.UserDto;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class UrgeTaskStrategy implements MessageStrategy, InitializingBean {


    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(MessageTypeEnum.URGE_TASK.getValue());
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
    @Override
    public String buildTitle(ProcessInstanceRecord processInstanceRecord, UserDto receiverUser, UserDto startUser, String remark) {
        String format = StrUtil.format("催办任务");


        return format;
    }

    /**
     * 构建消息内容
     *
     * @param processInstanceRecord
     * @param receiverUser
     * @param startUser
     * @param remark
     * @return
     */
    @Override
    public String buildContent(ProcessInstanceRecord processInstanceRecord, UserDto receiverUser, UserDto startUser, String remark) {
        String format = StrUtil.format("[{}]提醒您审批他的[{}]:{}", startUser.getName(),
                processInstanceRecord.getName(), remark);

        return format;
    }
}
