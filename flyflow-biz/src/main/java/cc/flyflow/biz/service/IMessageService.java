package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.Message;
import cc.flyflow.biz.vo.message.MessageQueryVO;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.MessageDto;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import com.mybatisflex.core.service.IService;

/**
 * <p>
 * 通知消息 服务类
 * </p>
 *
 * @author xiaoge
 * @since 2023-07-25
 */
public interface IMessageService extends IService<Message> {
    /**
     * 查询未读数量
     *
     * @return
     */
    R<Object> queryUnreadNum(String lastId);

    /**
     * 查询未读数据 并返回消息数据
     *
     * @param lastId
     * @return
     */
    R<Object> queryUnreadData(String lastId);

    /**
     * 保存消息
     *
     * @param messageDto
     * @return
     */
    R<Object> saveMessage(MessageDto messageDto);

    /**
     * 查询列表
     *
     * @param pageDto
     * @return
     */
    R<PageResultDto<Message>> queryList(MessageQueryVO pageDto);

    /**
     * 删除消息
     *
     * @param messageDto
     * @return
     */
    R<Object> delete(MessageQueryVO messageDto);

    /**
     * 置为已读
     *
     * @param messageDto
     * @return
     */
    R<Object> read(MessageQueryVO messageDto);

    /**
     * 全部已读
     *
     * @return
     */
    R<Object> readAll();

}
