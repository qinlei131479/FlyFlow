package cc.flyflow.biz.middle;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.service.IMessageService;
import cc.flyflow.biz.service.IProcessInstanceRecordService;
import cc.flyflow.biz.strategy.message.MessageStrategy;
import cc.flyflow.biz.strategy.message.MessageStrategyFactory;
import cc.flyflow.biz.strategy.message.ThirdMessageStrategy;
import cc.flyflow.common.dto.third.MessageDto;
import cc.flyflow.common.dto.third.UserDto;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.annotation.Resource;
import java.util.Map;
import java.util.concurrent.Executor;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/7/6 8:57
 */
@Component
@Slf4j
public class AsyncHanler {

    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;

    @Resource
    private IMessageService messageService;

    @Resource
    private Executor flyflowThreadPoolConfig;


    public void handleMessageToSend(MessageDto messageDto) {
        AsyncHanler asyncHanler=this;
        if(TransactionSynchronizationManager.isActualTransactionActive()){
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    //事务提交了
                    asyncHanler.sendMessage(messageDto);
                }
            });
        }else {
            this.sendMessage(messageDto);
        }

    }

    /**
     * 异步发送消息
     * //TODO  建议改成mq等第三方中间件来处理
     * @param messageDto
     */
    public void sendMessage(MessageDto messageDto){

        flyflowThreadPoolConfig.execute(()->{
            try {
                log.info("------------发送消息");
                String tenantId = messageDto.getTenantId();
                ProcessInstanceRecord processInstanceRecord =
                        processInstanceRecordService.getOne(QueryWrapper.create() .eq(ProcessInstanceRecord::getProcessInstanceId, messageDto.getProcessInstanceId())
                                .eq(ProcessInstanceRecord::getTenantId, tenantId));


                //发起人
                String startUserId = processInstanceRecord.getUserId();
                UserDto startUserDto = ApiStrategyFactory.getStrategy().getUser(startUserId, tenantId);

                //收件人
                String userId = messageDto.getUserId();
                if(StrUtil.isBlank(userId)){
                    return;
                }
                UserDto receiverUserDto = ApiStrategyFactory.getStrategy().getUser(userId, tenantId);
                MessageStrategy messageStrategy = MessageStrategyFactory.getStrategy(messageDto.getType());
                messageDto.setTitle(messageStrategy.buildTitle(processInstanceRecord,receiverUserDto,startUserDto, messageDto.getRemark()));
                messageDto.setContent(messageStrategy.buildContent(processInstanceRecord,receiverUserDto,startUserDto, messageDto.getRemark()));
                messageDto.setStartUserId(startUserId);
                messageDto.setStartUserName(startUserDto.getName());
                messageDto.setFlowName(processInstanceRecord.getName());
                messageDto.setGroupName(processInstanceRecord.getGroupName());
                messageService.saveMessage(messageDto);


                ApiStrategyFactory.getStrategy().sendMsg(messageDto);

                //对接第三方发送消息
                Map<String, ThirdMessageStrategy> thirdMessageStrategyMap = SpringUtil.getBeansOfType(ThirdMessageStrategy.class);
                for (Map.Entry<String, ThirdMessageStrategy> thirdMessageStrategyEntry : thirdMessageStrategyMap.entrySet()) {
                    thirdMessageStrategyEntry.getValue().sendMessage(messageDto);
                }
            } catch (Exception e) {
                log.error("Error:",e);
            }
        });


    }

}
