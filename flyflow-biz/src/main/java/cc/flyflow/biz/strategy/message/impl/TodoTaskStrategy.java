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
public class TodoTaskStrategy implements MessageStrategy, InitializingBean {


    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(MessageTypeEnum.TODO_TASK.getValue());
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
        String format = StrUtil.format("{} 提交的 “{}” 待您处理", startUser.getName(), processInstanceRecord.getName());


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
        String format = StrUtil.format("{} 提交的任务 “{}” 需要您来处理，请及时查看", startUser.getName(),
                processInstanceRecord.getName());

        return format;
    }
}
