package cc.flyflow.biz.controller;

import cc.flyflow.biz.service.IProcessInstanceCommentService;
import cc.flyflow.biz.vo.comment.ProcessInstanceCommentParamVo;
import cc.flyflow.outer.api.dto.R;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * 评论控制器
 */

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
    @GetMapping("queryList")
    public R<Object> getCommentList(String processInstanceId) {
        return processInstanceCommentService.getCommentList(processInstanceId);
    }

}
