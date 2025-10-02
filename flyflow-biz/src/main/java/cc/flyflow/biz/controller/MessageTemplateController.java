package cc.flyflow.biz.controller;

import cc.flyflow.biz.service.IMessageTemplateService;
import cc.flyflow.biz.vo.message_template.MessageTemplateEditParamVO;
import cc.flyflow.biz.vo.message_template.MessageTemplateResultVO;
import cc.flyflow.outer.api.dto.R;
import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 消息模板
 */

@RestController
@RequestMapping(value = {"message-template"})
public class MessageTemplateController {

    @Resource
    private IMessageTemplateService service;


    /**
     * 查询当前企业的消息模板
     *
     * @return
     */
    @GetMapping("queryCurrentList")
    public R<List<MessageTemplateResultVO>> queryCurrentList() {
        return service.queryCurrentList(null);
    }

    /**
     * 编辑数据
     *
     * @param messageTemplate
     * @return
     */
    @SaCheckPermission({"sys:message_template:edit"})
    @PutMapping("edit")
    public R<Object> edit(@RequestBody MessageTemplateEditParamVO messageTemplate) {
        return service.edit(messageTemplate);
    }


}
