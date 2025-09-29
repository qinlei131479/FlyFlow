package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.MessageTemplateVariable;
import cc.flyflow.biz.mapper.MessageTemplateVariableMapper;
import cc.flyflow.biz.service.IMessageTemplateVariableService;
import cc.flyflow.outer.api.dto.R;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2025/4/4 21:18
 */
@Slf4j
@Service
public class MessageTemplateVariableServiceImpl extends ServiceImpl<MessageTemplateVariableMapper,
        MessageTemplateVariable> implements IMessageTemplateVariableService {
    /**
     * 查询当前的消息模板变量
     *
     * @param type
     * @return
     */
    @Override
    public R<List<MessageTemplateVariable>> queryCurrentList(String type) {
        List<MessageTemplateVariable> list =
                this.queryChain().eq(MessageTemplateVariable::getType, type, StrUtil.isNotBlank(type)).list();
        return R.success(list);
    }
}
