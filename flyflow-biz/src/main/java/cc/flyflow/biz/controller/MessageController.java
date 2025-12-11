package cc.flyflow.biz.controller;

import cc.flyflow.biz.entity.Message;
import cc.flyflow.biz.service.IMessageService;
import cc.flyflow.biz.vo.message.MessageQueryVO;
import cc.flyflow.inner.api.config.log.NotWriteLogAnno;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import org.springframework.web.bind.annotation.*;

/**
 * 消息控制器
 */

@Tag(name = "消息控制器", description = "消息控制器")
@RestController
@RequestMapping(value = {"message"})
public class MessageController {

    @Resource
    private IMessageService messageService;


    /**
     * 获取未读数量
     */

    @Operation(summary = "获取未读数量", description = "获取未读数量")
    @NotWriteLogAnno(printResultLog = false, excludeAll = true)
    @SneakyThrows
    @GetMapping("/unreadNum")
    public R<Object> queryUnreadNum(Long lastTime) {
        return messageService.queryUnreadNum(lastTime);
    }

    /**
     * 获取未读数据
     */

    @Operation(summary = "获取未读数据", description = "获取未读数据")
    @NotWriteLogAnno(printResultLog = false, excludeAll = true)
    @SneakyThrows
    @GetMapping("/unreadData")
    public R<Object> queryUnreadData(String lastId) {
        return messageService.queryUnreadData(lastId);
    }

    /**
     * 查询列表
     *
     * @param pageDto
     * @return
     */


    @Operation(summary = "查询列表", description = "查询列表")
    @PostMapping("queryList")
    public R<PageResultDto<Message>> queryList(@RequestBody MessageQueryVO pageDto) {
        return messageService.queryList(pageDto);
    }

    /**
     * 删除消息
     *
     * @param messageDto
     * @return
     */


    @Operation(summary = "删除消息", description = "删除消息")
    @DeleteMapping("delete")
    public R<Object> delete(@RequestBody MessageQueryVO messageDto) {
        return messageService.delete(messageDto);
    }

    /**
     * 置为已读
     *
     * @param messageDto
     * @return
     */


    @Operation(summary = "置为已读", description = "置为已读")
    @PostMapping("read")
    public R<Object> read(@RequestBody MessageQueryVO messageDto) {
        return messageService.read(messageDto);
    }

    /**
     * 全部已读
     *
     * @return
     */
    @Operation(summary = "全部已读", description = "全部已读")
    @PostMapping("readAll")
    public R<Object> readAll() {
        return messageService.readAll();
    }


}
