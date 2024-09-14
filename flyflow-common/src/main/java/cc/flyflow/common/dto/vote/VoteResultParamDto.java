package cc.flyflow.common.dto.vote;

import cc.flyflow.common.dto.PageQueryDto;
import lombok.Data;

import java.util.List;

/**
 * 投票结果查询参数
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/9/12 14:42
 */
@Data
public class VoteResultParamDto extends PageQueryDto {

    private String processInstanceId;
    private String nodeId;
    private String executionId;
    private List<String> executionIdList;
    //是否查询完成的任务
    private boolean completed;

}
