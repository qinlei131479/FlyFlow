package cc.flyflow.web.controller;

import cc.flyflow.biz.service.IProcessInstanceCommentService;
import cc.flyflow.biz.vo.comment.ProcessInstanceCommentParamVo;
import cc.flyflow.common.dto.R;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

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
     * @param processInstanceCommentParamVo
     * @return
     */
    @PostMapping("save")
    public R saveComment(@RequestBody ProcessInstanceCommentParamVo processInstanceCommentParamVo){
        return processInstanceCommentService.saveComment(processInstanceCommentParamVo);
    }

    /**
     * 获取评论列表
     * @param processInstanceId
     * @return
     */
    @GetMapping("queryList")
   public R getCommentList(String processInstanceId){
        return processInstanceCommentService.getCommentList(processInstanceId);
    }

}
