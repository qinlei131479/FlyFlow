package cc.flyflow.biz.middle;

import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.service.IMessageService;
import cc.flyflow.biz.service.IMessageTemplateService;
import cc.flyflow.biz.service.IProcessInstanceRecordService;
import cc.flyflow.biz.vo.message_template.MessageTemplateResultVO;
import cc.flyflow.inner.api.api.mq.MqProducerApi;
import cc.flyflow.inner.api.dto.mq.SendDto;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.dto.third.MessageDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.text.CharSequenceUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.expression.*;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.Map;

import static cc.flyflow.biz.entity.table.ProcessInstanceRecordTableDef.PROCESS_INSTANCE_RECORD;

/**
 * @author: xiaoge
 * @version 1.0
 * @date 2024/7/6 8:57
 */
@Component
@Slf4j
public class MessageAsyncHandler {


    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;
    @Resource
    private IMessageService messageService;

    @Resource
    private IMessageTemplateService messageTemplateService;

    @Autowired(required = false)
    private MqProducerApi mqProducerApi;


    public void handleMessageToSend(MessageDto messageDto) {
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    //事务提交了
                    if (mqProducerApi != null) {
                        SendDto<Object> sendDto = new SendDto<>();
                        sendDto.setData(messageDto);
                        sendDto.setTopic(MqProducerApi.MESSAGE_TOPIC);
                        mqProducerApi.send(sendDto);
                    }

                }
            });
        } else {
            if (mqProducerApi != null) {
                SendDto<Object> sendDto = new SendDto<>();
                sendDto.setData(messageDto);
                sendDto.setTopic(MqProducerApi.MESSAGE_TOPIC);
                sendDto.setDelayLevel(3);
                mqProducerApi.send(sendDto);
            }
        }

    }

    /**
     * 异步发送消息
     *
     * @param messageDto
     */
    public void sendMessage(MessageDto messageDto) {

        try {
            log.info("------------发送消息 --{}", messageDto.getType());

            String tenantId = messageDto.getTenantId();
            String processTenantId = CharSequenceUtil.blankToDefault(messageDto.getProcessTenantId(), tenantId);

            TenantUtil.put(tenantId);
            ProcessInstanceRecord processInstanceRecord = TenantManager.withoutTenantCondition(() -> processInstanceRecordService.getOne(QueryWrapper.create().select(PROCESS_INSTANCE_RECORD.DEFAULT_COLUMNS)
                    .eq(ProcessInstanceRecord::getProcessInstanceId, messageDto.getProcessInstanceId())
                    .eq(ProcessInstanceRecord::getTenantId, processTenantId)));


            if (processInstanceRecord == null) {
                log.info("未查询到流程实例");
                return;
            }


            //发起人
            String startUserId = processInstanceRecord.getUserId();
            UserDto startUserDto = ApiStrategyFactory.getStrategy().getUser(startUserId, processTenantId);

            //收件人
            String userId = messageDto.getUserId();
            if (CharSequenceUtil.isBlank(userId)) {
                return;
            }

            List<MessageTemplateResultVO> messageTemplateResultVOList =
                    messageTemplateService.queryCurrentList(messageDto.getType()).getData();

            if (messageTemplateResultVOList.isEmpty()) {
                log.info("未找到消息模板:{}", messageDto);
                return;
            }
            //当前用户
            String currentUserId = messageDto.getCurrentUserId();
            String currentUserTenantId = messageDto.getCurrentUserTenantId();
            UserDto currentUser = null;
            if (CharSequenceUtil.isNotBlank(currentUserId)) {
                currentUser = ApiStrategyFactory.getStrategy().getUser(currentUserId, currentUserTenantId);

            }

            UserDto receiverUserDto = ApiStrategyFactory.getStrategy().getUser(userId, tenantId);

            ExpressionParser parser = new SpelExpressionParser();
            ParserContext parserContext = new ParserContext() {
                @Override
                public boolean isTemplate() {
                    return true;
                }

                @Override
                public String getExpressionPrefix() {
                    return "${";
                }

                @Override
                public String getExpressionSuffix() {
                    return "}";
                }
            };


            MessageTemplateResultVO messageTemplateResultVO = messageTemplateResultVOList.get(0);
            Dict params = Dict.create()
                    .set("startUser", startUserDto)
                    .set("receiverUser", receiverUserDto)
                    .set("currentUser", currentUser)
                    .set("remark", messageDto.getRemark())
                    .set("processInstanceRecord",
                            processInstanceRecord);

            StandardEvaluationContext context = new StandardEvaluationContext(params);
            context.addPropertyAccessor(new PropertyAccessor() {
                @Override
                public boolean canRead(EvaluationContext context, Object target, String name) throws AccessException {
                    return true;
                }

                @Override
                public TypedValue read(EvaluationContext context, Object target, String name) throws AccessException {
                    Map<?, ?> map = (Map<?, ?>) target;
                    Object value = map.get(name);
                    return new TypedValue(value);
                }

                @Override
                public boolean canWrite(EvaluationContext context, Object target, String name) throws AccessException {
                    return false;
                }

                @Override
                public void write(EvaluationContext context, Object target, String name, Object newValue) throws AccessException {

                }

                @Override
                public Class<?>[] getSpecificTargetClasses() {
                    return new Class[]{Map.class};
                }
            });

            String title =
                    (String) parser.parseExpression(messageTemplateResultVO.getTitle(), parserContext).getValue(context);
            String content =
                    (String) parser.parseExpression(messageTemplateResultVO.getContent(), parserContext).getValue(context);

            messageDto.setTitle(title);
            messageDto.setContent(content);
            messageDto.setStartUserId(startUserId);
            messageDto.setStartUserName(startUserDto.getName());
            messageDto.setFlowName(processInstanceRecord.getName());
            messageDto.setGroupName(processInstanceRecord.getGroupName());
            messageService.saveMessage(messageDto);


            ApiStrategyFactory.getStrategy().sendMsg(messageDto);
            if (mqProducerApi != null) {
                {
                    SendDto<Object> sendDto = new SendDto<>();
                    sendDto.setData(messageDto);
                    sendDto.setTopic(MqProducerApi.EMAIL_MESSAGE_TOPIC);
                    mqProducerApi.send(sendDto);
                }

                {
                    SendDto<Object> sendDto = new SendDto<>();
                    sendDto.setData(messageDto);
                    sendDto.setTopic(MqProducerApi.THIRD_MESSAGE_TOPIC);
                    mqProducerApi.send(sendDto);
                }

            }


        }finally {
            TenantUtil.clear();
        }


    }

}
