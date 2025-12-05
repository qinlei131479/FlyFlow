package cc.flyflow.outer.api.dto.vote;

import cc.flyflow.outer.api.dto.PageQueryDto;
import lombok.Data;

/**
 * 投票结果查询参数
 *
 * @author xiaoge
 * @version 1.0
 * @date 2024/9/12 14:42
 */
@Data
public class VoteResultParamDto extends PageQueryDto {

    private String processInstanceId;
    private String mainNodeId;
    //是否查询完成的任务
    private boolean completed;

    private String mainNodeUniqueId;

}
