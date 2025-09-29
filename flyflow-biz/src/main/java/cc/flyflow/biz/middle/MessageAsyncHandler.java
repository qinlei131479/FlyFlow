package cc.flyflow.biz.middle;

import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.service.IMessageService;
import cc.flyflow.biz.service.IMessageTemplateService;
import cc.flyflow.biz.service.IProcessInstanceRecordService;
import cc.flyflow.biz.strategy.message.ThirdMessageStrategy;
import cc.flyflow.biz.utils.EmailUtil;
import cc.flyflow.biz.vo.message_template.MessageTemplateResultVO;
import cc.flyflow.outer.api.dto.third.MessageDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.lang.Opt;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.expression.*;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;

import static cc.flyflow.biz.entity.table.ProcessInstanceRecordTableDef.PROCESS_INSTANCE_RECORD;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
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
    private Executor flyflowThreadPoolConfig;

    @Resource
    private IMessageTemplateService messageTemplateService;

    //TODO 发送mq队列  排队  为了第三方接口有qps 建议对接第三方接口时使用mq限流
    private static final LinkedBlockingQueue<MessageDto> THIRD_MSG_QUEUE = new LinkedBlockingQueue<>();
    //邮箱队列
    private static final LinkedBlockingQueue<MessageDto> EMAIL_QUEUE = new LinkedBlockingQueue<>();


    @PostConstruct
    public void init() {
        flyflowThreadPoolConfig.execute(() -> {
            while (true) {
                try {
                    MessageDto messageDto = THIRD_MSG_QUEUE.take();
                    //对接第三方发送消息
                    Map<String, ThirdMessageStrategy> thirdMessageStrategyMap = SpringUtil.getBeansOfType(ThirdMessageStrategy.class);
                    for (Map.Entry<String, ThirdMessageStrategy> thirdMessageStrategyEntry : thirdMessageStrategyMap.entrySet()) {
                        thirdMessageStrategyEntry.getValue().sendMessage(messageDto);
                    }
                } catch (Exception e) {
                    log.warn("发送第三方消息异常", e);
                }
            }
        });
        flyflowThreadPoolConfig.execute(() -> {
            while (true) {
                try {
                    MessageDto messageDto = EMAIL_QUEUE.take();
                    //对接邮箱  https://doc.hutool.cn/pages/MailUtil/#%E5%BC%95%E5%85%A5%E4%BE%9D%E8%B5%96
                    String userId = messageDto.getUserId();
                    UserDto userDto = ApiStrategyFactory.getStrategy().getUser(userId, messageDto.getCurrentUserTenantId());
                    String email = Opt.ofNullable(userDto).map(UserDto::getEmail).orElse(null);
                    if(StrUtil.isNotBlank(email)) {
                        EmailUtil.sendEmail(email, messageDto.getTitle(), messageDto.getContent());
                    }
                } catch (Exception e) {
                    log.warn("发送邮件异常", e);
                }
            }
        });

    }


    public void handleMessageToSend(MessageDto messageDto) {
        MessageAsyncHandler messageAsyncHandler = this;
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    //事务提交了
                    messageAsyncHandler.sendMessage(messageDto);
                }
            });
        } else {
            this.sendMessage(messageDto);
        }

    }

    /**
     * 异步发送消息
     * //TODO  建议改成mq等第三方中间件来处理
     *
     * @param messageDto
     */
    public void sendMessage(MessageDto messageDto) {

        flyflowThreadPoolConfig.execute(() -> {
            try {
                log.info("------------发送消息 --{}", messageDto.getType());

                String tenantId = messageDto.getTenantId();
                String processTenantId = StrUtil.blankToDefault(messageDto.getProcessTenantId(), tenantId);

                TenantUtil.put(tenantId);
                ProcessInstanceRecord processInstanceRecord = TenantManager.withoutTenantCondition(() -> {
                    return
                            processInstanceRecordService.getOne(QueryWrapper.create().select(PROCESS_INSTANCE_RECORD.DEFAULT_COLUMNS)
                                    .eq(ProcessInstanceRecord::getProcessInstanceId, messageDto.getProcessInstanceId())
                                    .eq(ProcessInstanceRecord::getTenantId, processTenantId));
                });


                if (processInstanceRecord == null) {
                    log.info("未查询到流程实例");
                    return;
                }


                //发起人
                String startUserId = processInstanceRecord.getUserId();
                UserDto startUserDto = ApiStrategyFactory.getStrategy().getUser(startUserId, processTenantId);

                //收件人
                String userId = messageDto.getUserId();
                if (StrUtil.isBlank(userId)) {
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
                if (StrUtil.isNotBlank(currentUserId)) {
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

                THIRD_MSG_QUEUE.put(messageDto);
                EMAIL_QUEUE.put(messageDto);


            } catch (Exception e) {
                log.error("Error:", e);
            } finally {
                TenantUtil.clear();
            }
        });


    }

}
