package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.convert.MessageTemplateConvert;
import cc.flyflow.biz.entity.MessageTemplate;
import cc.flyflow.biz.entity.MessageTemplateVariable;
import cc.flyflow.biz.mapper.MessageTemplateMapper;
import cc.flyflow.biz.service.IMessageTemplateService;
import cc.flyflow.biz.service.IMessageTemplateVariableService;
import cc.flyflow.biz.vo.message_template.MessageTemplateEditParamVO;
import cc.flyflow.biz.vo.message_template.MessageTemplateResultVO;
import cc.flyflow.outer.api.constants.IBaseEnum;
import cc.flyflow.outer.api.constants.MessageTypeEnum;
import cc.flyflow.outer.api.dto.R;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2025/4/4 21:18
 */
@Slf4j
@Service
public class MessageTemplateServiceImpl extends ServiceImpl<MessageTemplateMapper, MessageTemplate> implements IMessageTemplateService {


    @Resource
    private MessageTemplateConvert messageTemplateConvert;

    @Resource
    private IMessageTemplateVariableService messageTemplateVariableService;

    /**
     * 查询当前的消息模板
     * 若没有 取默认配置
     *
     * @return
     */
    @Override
    public R<List<MessageTemplateResultVO>> queryCurrentList(String type) {
        //查询默认的
        List<MessageTemplateResultVO> defaultTemplateList = TenantManager.withoutTenantCondition(() -> {
            List<MessageTemplate> list = this.queryChain()
                    .eq(MessageTemplate::getTenantId, "default")
                    .eq(MessageTemplate::getType, type,
                            CharSequenceUtil.isNotBlank(type)).list();
            List<MessageTemplateResultVO> resultVOList = messageTemplateConvert.toResultVOList(list);
            List<MessageTemplateVariable> variableList = messageTemplateVariableService.queryCurrentList(null).getData();
            for (MessageTemplateResultVO messageTemplateResultVO : resultVOList) {
                List<MessageTemplateVariable> collect = variableList.stream().filter(w -> w.getType().equals(messageTemplateResultVO.getType())).collect(Collectors.toList());
                messageTemplateResultVO.setVariableList(collect);
                messageTemplateResultVO.setTypeName(IBaseEnum.getLabelByValue(messageTemplateResultVO.getType(), MessageTypeEnum.class));


            }
            return resultVOList;
        });
        //查询租户独有的
        List<MessageTemplate> list = this.list(QueryWrapper.create().eq(MessageTemplate::getType, type,
                CharSequenceUtil.isNotBlank(type)));
        List<MessageTemplateVariable> variableList = messageTemplateVariableService.queryCurrentList(null).getData();


        List<MessageTemplateResultVO> resultVOList = messageTemplateConvert.toResultVOList(list);
        for (MessageTemplateResultVO messageTemplateResultVO : resultVOList) {
            messageTemplateResultVO.setTypeName(IBaseEnum.getLabelByValue(messageTemplateResultVO.getType(), MessageTypeEnum.class));
            List<MessageTemplateVariable> collect = variableList.stream().filter(w -> w.getType().equals(messageTemplateResultVO.getType())).collect(Collectors.toList());
            messageTemplateResultVO.setVariableList(collect);
        }

        for (MessageTemplateResultVO messageTemplate : defaultTemplateList) {
            boolean anyMatch = resultVOList.stream().anyMatch(w -> w.getType().equals(messageTemplate.getType()));
            if (anyMatch) {
                continue;
            }
            resultVOList.add(messageTemplate);
        }
        CollUtil.sort(resultVOList, (o1, o2) -> {
            String t1 = o1.getType();
            String t2 = o2.getType();
            return t1.compareTo(t2);
        });
        return R.success(resultVOList);


    }

    /**
     * 编辑数据
     *
     * @param messageTemplate
     * @return
     */
    @Override
    public R<Object> edit(MessageTemplateEditParamVO messageTemplate) {
        MessageTemplate one = this.queryChain().eq(MessageTemplate::getType, messageTemplate.getType()).one();
        if (one == null) {
            one = new MessageTemplate();
            one.setContent(messageTemplate.getContent());
            one.setTitle(messageTemplate.getTitle());
            one.setType(messageTemplate.getType());
            this.save(one);
        } else {
            one.setContent(messageTemplate.getContent());
            one.setTitle(messageTemplate.getTitle());
            this.updateById(one);
        }
        //修改变量
        messageTemplateVariableService.updateChain().eq(MessageTemplateVariable::getType, messageTemplate.getType()).remove();
        List<MessageTemplateVariable> variableList = messageTemplate.getVariableList();
        if (CollUtil.isNotEmpty(variableList)) {
            for (MessageTemplateVariable messageTemplateVariable : variableList) {
                MessageTemplateVariable t = new MessageTemplateVariable();
                t.setType(messageTemplate.getType());
                t.setKey(messageTemplateVariable.getKey());
                t.setName(messageTemplateVariable.getName());
                messageTemplateVariableService.save(t);
            }
        }
        return R.success();
    }
}
