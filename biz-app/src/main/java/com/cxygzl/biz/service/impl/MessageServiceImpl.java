package com.cxygzl.biz.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxygzl.biz.entity.Message;
import com.cxygzl.biz.mapper.MessageMapper;
import com.cxygzl.biz.service.IClearService;
import com.cxygzl.biz.service.IMessageService;
import com.cxygzl.biz.service.IProcessInstanceRecordService;
import com.cxygzl.common.dto.R;
import com.cxygzl.common.dto.third.MessageDto;
import com.cxygzl.common.utils.TenantUtil;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 通知消息 服务实现类
 * </p>
 *
 * @author cxygzl
 * @since 2023-07-25
 */
@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements IMessageService, IClearService {

    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;
    /**
     * 查询未读数量
     *
     * @return
     */
    @Override
    public R<Long> queryUnreadNum() {
        String userId = StpUtil.getLoginIdAsString();
        Long num = this.lambdaQuery()
                .eq(Message::getReaded,false)
                .eq(Message::getTenantId,TenantUtil.get())
                .eq(Message::getUserId, userId).count();
        return R.success(num);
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
    public R<Page<Message>> queryList(com.cxygzl.common.dto.MessageDto pageDto) {
        Page<Message> messagePage = this.lambdaQuery()
                .eq(Message::getUserId, StpUtil.getLoginIdAsString())
                .eq(Message::getTenantId,TenantUtil.get())
                .eq(pageDto.getReaded()!=null,Message::getReaded,pageDto.getReaded())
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
    public R delete(com.cxygzl.common.dto.MessageDto messageDto) {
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
    public R read(com.cxygzl.common.dto.MessageDto messageDto) {
        String userId = StpUtil.getLoginIdAsString();
        this.lambdaUpdate()
                .set(Message::getReaded,true)
                .eq(Message::getUserId,userId)
                .eq(Message::getId,messageDto.getId())
                .eq(Message::getReaded,false)
                .eq(Message::getTenantId,TenantUtil.get())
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
        String userId = StpUtil.getLoginIdAsString();

        this.lambdaUpdate().set(Message::getReaded,true)
                .eq(Message::getUserId,userId)

                .eq(Message::getReaded,false)
                .eq(Message::getTenantId,TenantUtil.get())
                .update(new Message());
        return R.success();
    }

    /**
     * 清理数据
     *
     * @param uniqueId      流程唯一id
     * @param flowIdList    process表 流程id集合
     * @param processIdList process表的注解id集合
     * @param tenantId      租户id
     */
    @Override
    public void clearProcess(String uniqueId, List<String> flowIdList, List<Long> processIdList, String tenantId) {


        this.lambdaUpdate()
                .in(Message::getFlowId, flowIdList)
                .eq(Message::getTenantId, tenantId)
                .remove();

    }
}
