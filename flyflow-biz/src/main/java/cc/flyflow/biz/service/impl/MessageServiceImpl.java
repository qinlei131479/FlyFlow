package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.Message;
import cc.flyflow.biz.mapper.MessageMapper;
import cc.flyflow.biz.service.IMessageService;
import cc.flyflow.biz.service.IProcessClearService;
import cc.flyflow.biz.service.ITenantClearService;
import cc.flyflow.biz.utils.UserUtil;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.MessageDto;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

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
        IProcessClearService, ITenantClearService {
    /**
     * 清理租户数据
     */
    @Override
    public void clearTenant() {
        this.lambdaUpdate().remove();
    }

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

        Long num = this.lambdaQuery()
                .eq(Message::getReaded, false)
                .eq(Message::getTenantId, TenantUtil.get())
                .eq(Message::getUserId, userId).count();

        Message message = this.lambdaQuery().eq(Message::getTenantId, TenantUtil.get())
                .gt(lastCreateTime != null, Message::getCreateTime, lastCreateTime)
                .eq(Message::getUserId, userId)
                .orderByDesc(Message::getCreateTime)
                .last("limit 1").one();

        Dict set = Dict.create().set("num", num)
                .set("maxId", message == null ? null : message.getId())
                .set("title", message == null ? null : message.getTitle())
                .set("content", message == null ? null : message.getContent());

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
    public R<Page<Message>> queryList(cc.flyflow.common.dto.MessageDto pageDto) {
        Page<Message> messagePage = this.lambdaQuery()
                .eq(Message::getUserId, UserUtil.getCurrentUserId())
                .eq(Message::getTenantId, TenantUtil.get())
                .eq(pageDto.getReaded() != null, Message::getReaded, pageDto.getReaded())
                .orderByDesc(Message::getCreateTime)
                .page(new Page<>(pageDto.getPageNum(), pageDto.getPageSize()));
        return R.success(messagePage);
    }

    /**
     * 删除消息
     *
     * @param messageDto
     * @return
     */
    @Override
    public R delete(cc.flyflow.common.dto.MessageDto messageDto) {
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
    public R read(cc.flyflow.common.dto.MessageDto messageDto) {
        String userId = UserUtil.getCurrentUserId();
        this.lambdaUpdate()
                .set(Message::getReaded, true)
                .eq(Message::getUserId, userId)
                .eq(Message::getId, messageDto.getId())
                .eq(Message::getReaded, false)
                .eq(Message::getTenantId, TenantUtil.get())
                .update(new Message());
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

        this.lambdaUpdate().set(Message::getReaded, true)
                .eq(Message::getUserId, userId)

                .eq(Message::getReaded, false)
                .eq(Message::getTenantId, TenantUtil.get())
                .update(new Message());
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


        this.lambdaUpdate()
                .in(CollUtil.isNotEmpty(flowIdList),Message::getFlowId, flowIdList)
                .in(CollUtil.isNotEmpty(processInstanceIdList),Message::getProcessInstanceId, processInstanceIdList)
                .eq(Message::getTenantId, tenantId)
                .remove();

    }
}
