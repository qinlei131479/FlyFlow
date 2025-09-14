package cc.flyflow.web.controller;

import cc.flyflow.biz.service.IMessageTemplateService;
import cc.flyflow.biz.vo.message_template.MessageTemplateEditParamVO;
import cc.flyflow.common.dto.R;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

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
    public R queryCurrentList() {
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
    public R edit(@RequestBody MessageTemplateEditParamVO messageTemplate) {
        return service.edit(messageTemplate);
    }


}
