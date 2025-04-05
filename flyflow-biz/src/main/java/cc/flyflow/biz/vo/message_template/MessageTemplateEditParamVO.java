package cc.flyflow.biz.vo.message_template;

import cc.flyflow.biz.entity.MessageTemplate;
import cc.flyflow.biz.entity.MessageTemplateVariable;
import lombok.Data;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2025/4/4 22:45
 */
@Data
public class MessageTemplateEditParamVO extends MessageTemplate {
    /**
     * 变量集合
     */
    private List<MessageTemplateVariable> variableList;

}
