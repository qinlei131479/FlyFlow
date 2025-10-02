package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.ProcessInstanceComment;
import cc.flyflow.biz.vo.comment.ProcessInstanceCommentParamVo;
import cc.flyflow.outer.api.dto.R;
import com.mybatisflex.core.service.IService;

public interface IProcessInstanceCommentService extends IService<ProcessInstanceComment> {

    /**
     * 保存评论
     *
     * @param processInstanceCommentParamVo
     * @return
     */
    R<Object> saveComment(ProcessInstanceCommentParamVo processInstanceCommentParamVo);

    /**
     * 获取评论列表
     *
     * @param processInstanceId
     * @return
     */
    R<Object> getCommentList(String processInstanceId);

}
