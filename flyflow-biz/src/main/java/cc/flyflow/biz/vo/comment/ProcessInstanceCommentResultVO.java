package cc.flyflow.biz.vo.comment;

import cc.flyflow.biz.entity.ProcessInstanceComment;
import lombok.Data;

@Data
public class ProcessInstanceCommentResultVO extends ProcessInstanceComment {

    private String userName;
    private String userAvatar;
    private String parentUserName;
    private String showTimeStr;

}
