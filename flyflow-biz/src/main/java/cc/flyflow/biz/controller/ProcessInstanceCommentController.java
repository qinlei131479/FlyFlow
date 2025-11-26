package cc.flyflow.biz.controller;

import cc.flyflow.biz.service.IProcessInstanceCommentService;
import cc.flyflow.biz.vo.comment.ProcessInstanceCommentParamVo;
import cc.flyflow.inner.api.annos.WebRequestDecrypt;
import cc.flyflow.inner.api.annos.WebResponseEncrypt;
import cc.flyflow.outer.api.dto.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * 评论控制器
 * @author xiaoge
 */

@Tag(name = "评论控制器", description = "评论控制器")
@RestController
@RequestMapping(value = {"process-instance-comment"})
public class ProcessInstanceCommentController {

    @Resource
    private IProcessInstanceCommentService processInstanceCommentService;


    /**
     * 保存评论
     *
     * @param processInstanceCommentParamVo
     * @return
     */
    @WebRequestDecrypt
    @Operation(summary = "保存评论", description = "保存评论")
    @PostMapping("save")
    public R<Object> saveComment(@RequestBody ProcessInstanceCommentParamVo processInstanceCommentParamVo) {
        return processInstanceCommentService.saveComment(processInstanceCommentParamVo);
    }

    /**
     * 获取评论列表
     *
     * @param processInstanceId
     * @return
     */
    @WebResponseEncrypt
    @Operation(summary = "获取评论列表", description = "获取评论列表")
    @GetMapping("queryList")
    public R<Object> getCommentList(String processInstanceId) {
        return processInstanceCommentService.getCommentList(processInstanceId);
    }

}
