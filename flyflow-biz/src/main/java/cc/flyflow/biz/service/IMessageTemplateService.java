package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.MessageTemplate;
import cc.flyflow.biz.vo.message_template.MessageTemplateEditParamVO;
import cc.flyflow.biz.vo.message_template.MessageTemplateResultVO;
import cc.flyflow.outer.api.dto.R;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2025/4/4 21:18
 */
public interface IMessageTemplateService extends IService<MessageTemplate> {
    /**
     * 查询当前的消息模板
     * 若没有 取默认配置
     *
     * @return
     */
    R<List<MessageTemplateResultVO>> queryCurrentList(String type);

    /**
     * 编辑数据
     *
     * @param messageTemplate
     * @return
     */
    R edit(MessageTemplateEditParamVO messageTemplate);
}
