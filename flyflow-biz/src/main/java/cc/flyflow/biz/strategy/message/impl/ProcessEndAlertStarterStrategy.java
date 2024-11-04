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
public class ProcessEndAlertStarterStrategy implements MessageStrategy, InitializingBean {


    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(MessageTypeEnum.PROCESS_END_ALERT_STARTER.getValue());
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
        String format = StrUtil.format("您提交的流程\"{}\"已结束",processInstanceRecord.getName());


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
        String format = StrUtil.format("您发起的流程已结束，请查看", startUser.getName(),
                processInstanceRecord.getName());

        return format;
    }
}
