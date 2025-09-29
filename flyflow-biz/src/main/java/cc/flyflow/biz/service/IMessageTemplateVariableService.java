package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.MessageTemplateVariable;
import cc.flyflow.outer.api.dto.R;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2025/4/4 21:18
 */
public interface IMessageTemplateVariableService extends IService<MessageTemplateVariable> {
    /**
     * 查询当前的消息模板变量
     *
     * @return
     */
    R<List<MessageTemplateVariable>> queryCurrentList(String type);


}
