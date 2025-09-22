package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.entity.Message;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.mapper.MessageMapper;
import cc.flyflow.biz.service.IMessageService;
import cc.flyflow.biz.service.IProcessClearService;
import cc.flyflow.biz.service.IProcessInstanceRecordService;
import cc.flyflow.biz.service.ITenantClearService;
import cc.flyflow.inner.api.utils.UserUtil;
import cc.flyflow.biz.vo.message.MessageQueryVO;
import cc.flyflow.common.constants.IBaseEnum;
import cc.flyflow.common.constants.MessageTypeEnum;
import cc.flyflow.common.constants.YesNoEnum;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.MessageDto;
import cc.flyflow.common.dto.third.PageResultDto;
import cc.flyflow.common.dto.third.UserDto;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 通知消息 服务实现类
 * </p>
 *
 * @author xiaoge
 * @since 2023-07-25
 */
@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements IMessageService,
        IProcessClearService, ITenantClearService<Message> {

    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;

    /**
     * 查询未读数量
     *
     * @return
     */
    @Override
    public R queryUnreadNum(String lastId) {

        String userId = UserUtil.getCurrentUserId();

        Date lastCreateTime = null;

        if (StrUtil.isNotBlank(lastId)) {
            Message message = this.getById(lastId);
            if (message != null) {
                lastCreateTime = message.getCreateTime();
            }
        }

        Long num = this
              .count(QueryWrapper.create()  .eq(Message::getReaded, YesNoEnum.NO.getValue())

                      .eq(Message::getUserId, userId));

        Message message = this.getOne(QueryWrapper.create()
                .gt( Message::getCreateTime, lastCreateTime,lastCreateTime != null)
                .eq(Message::getUserId, userId)
                .ne(Message::getId, lastId,StrUtil.isNotBlank(lastId))
                .orderBy(Message::getCreateTime,false));

        Dict set = Dict.create().set("num", num)
                .set("maxId", message == null ? null : message.getId())
                .set("title", message == null ? null : message.getTitle())
                .set("content", message == null ? null : message.getContent());

        return R.success(set);
    }

    /**
     * 查询未读数据 并返回消息数据
     *
     * @param lastId
     * @return
     */
    @Override
    public R queryUnreadData(String lastId) {
        String userId = UserUtil.getCurrentUserId();

        Date lastCreateTime = null;

        if (StrUtil.isNotBlank(lastId)) {
            Message message = this.getById(lastId);
            if (message != null) {
                lastCreateTime = message.getCreateTime();
            }
        }

        Long num = this
                .count(QueryWrapper.create()  .eq(Message::getReaded, YesNoEnum.NO.getValue())

                        .eq(Message::getUserId, userId));

        Message message = this.getOne(QueryWrapper.create()
                .gt( Message::getCreateTime, lastCreateTime,lastCreateTime != null)
                .eq(Message::getUserId, userId)
                .ne(Message::getId, lastId,StrUtil.isNotBlank(lastId))
                .orderBy(Message::getCreateTime,false));

        Dict set = Dict.create().set("num", num)
                .set("maxId", message == null ? null : message.getId())
                .set("title", message == null ? null : message.getTitle())
                .set("content", message == null ? null : message.getContent());

        //查询待办消息
        {
            List list=new ArrayList();
            List<Message> messageList = this
                    .page(new Page<>(1,10),QueryWrapper.create()
                            .eq(Message::getReaded, YesNoEnum.NO.getValue())
                            .eq(Message::getType, MessageTypeEnum.TODO_TASK.getValue())
                            .eq(Message::getUserId, userId)
                            .orderBy(Message::getCreateTime, false)
                    ).getRecords()
                    ;
            for (Message message1 : messageList) {
                String processInstanceId = message1.getProcessInstanceId();

                ProcessInstanceRecord processInstanceRecord =  TenantManager.withoutTenantCondition(() -> {
                    return

                             processInstanceRecordService.getByProcessInstanceIdWithoutLargeData(processInstanceId,message1.getProcessTenantId());

                });

                String startUserId = processInstanceRecord.getUserId();
                UserDto user = ApiStrategyFactory.getStrategy().getUser(startUserId, message1.getProcessTenantId());
                Dict set1 = Dict.create()
                        .set("avatar", user.getAvatarUrl())
                        .set("title", message1.getTitle())
                        .set("description", message1.getContent())
                        .set("datetime", DateUtil.formatDateTime(message1.getCreateTime()));
                list.add(set1);
            }
            set.set("todoMsgList",list);
        }
   //查询通知消息
        {
            List list=new ArrayList();
            List<Message> messageList = this
                    .page(new Page<>(1,10),QueryWrapper.create()
                            .eq(Message::getReaded, YesNoEnum.NO.getValue())
                            .ne(Message::getType, MessageTypeEnum.TODO_TASK.getValue())
                            .eq(Message::getUserId, userId)
                            .orderBy(Message::getCreateTime, false)
                    ).getRecords()
                    ;
            for (Message message1 : messageList) {

                Dict set1 = Dict.create()
                        .set("title", message1.getTitle())
                        .set("extra", IBaseEnum.getLabelByValue(message1.getType(), MessageTypeEnum.class))
                        .set("description", message1.getContent())
                        .set("datetime", DateUtil.formatDateTime(message1.getCreateTime()));
                list.add(set1);
            }
            set.set("notifyMsgList",list);
        }

        return R.success(set);
    }

    /**
     * 保存消息
     *
     * @param messageDto
     * @return
     */
    @Override
    public R saveMessage(MessageDto messageDto) {
        Message message = BeanUtil.copyProperties(messageDto, Message.class);
        this.save(message);
        return R.success();
    }

    /**
     * 查询列表
     *
     * @param pageDto
     * @return
     */
    @Override
    public R<PageResultDto<Message>> queryList(MessageQueryVO pageDto) {
        com.mybatisflex.core.paginate.Page<Message> page = this.page(new com.mybatisflex.core.paginate.Page<>(pageDto.getPageNum(), pageDto.getPageSize()), QueryWrapper.create().eq(Message::getUserId, UserUtil.getCurrentUserId())

                .eq(Message::getReaded,YesNoEnum.convertFromBoolean(pageDto.getReaded()),
                        pageDto.getReaded() != null)
                .orderBy(Message::getCreateTime, false));

        return R.success(new PageResultDto<>(page.getTotalRow(),page.getRecords()));
    }

    /**
     * 删除消息
     *
     * @param messageDto
     * @return
     */
    @Override
    public R delete(MessageQueryVO messageDto) {
        this.removeById(messageDto.getId());
        return R.success();
    }

    /**
     * 置为已读
     *
     * @param messageDto
     * @return
     */
    @Override
    public R read(MessageQueryVO messageDto) {
        String userId = UserUtil.getCurrentUserId();
        this.updateChain()
                .set(Message::getReaded, true)
                .eq(Message::getUserId, userId)
                .eq(Message::getId, messageDto.getId())
                .eq(Message::getReaded, YesNoEnum.NO.getValue())

                .update();
        return R.success();
    }

    /**
     * 全部已读
     *
     * @return
     */
    @Override
    public R readAll() {
        String userId = UserUtil.getCurrentUserId();

        this.updateChain().set(Message::getReaded, true)
                .eq(Message::getUserId, userId)

                .eq(Message::getReaded, YesNoEnum.NO.getValue())

                .update();
        return R.success();
    }

    /**
     * 清理数据
     *
     * @param uniqueId              流程唯一id
     * @param flowIdList            process表 流程id集合
     * @param processIdList         process表的注解id集合
     * @param tenantId              租户id
     * @param processInstanceIdList
     */
    @Override
    public void clearProcess(String uniqueId, List<String> flowIdList, List<String> processIdList, String tenantId, List<String> processInstanceIdList) {

        TenantManager.withoutTenantCondition(() -> {
            this

                    .remove(QueryWrapper.create()  .in(Message::getFlowId, flowIdList,CollUtil.isNotEmpty(flowIdList))
                            .in(Message::getProcessInstanceId, processInstanceIdList,CollUtil.isNotEmpty(processInstanceIdList))
                            .eq(Message::getProcessTenantId, tenantId));
        });


    }
}
