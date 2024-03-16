package cc.flyflow.common.dto;

import cc.flyflow.common.dto.flow.NodeUser;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 管理员转交
 */
@ApiModel(description = "管理员转交")
@Data
public class AdminHandOverDto {
    /**
     * 任务对象集合
     */
    @ApiModelProperty(value = "任务对象集合", position = 1)
    private List<TaskDto> taskDtoList;
    /**
     * 用户
     */
    @ApiModelProperty(value = "用户", position = 2)
    private NodeUser user;
    /**
     * 实例id
     */
    @ApiModelProperty(value = "实例id", position = 3)
    private String processInstanceId;
    /**
     * 当前用户id
     */
    @ApiModelProperty(value = "当前用户id", position = 4)
    private String currentUserId;
    /**
     * 当前用户名
     */
    @ApiModelProperty(value = "当前用户名", position = 5)
    private String currentUserName;



}
