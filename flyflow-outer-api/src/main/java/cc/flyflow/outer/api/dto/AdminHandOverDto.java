package cc.flyflow.outer.api.dto;

import cc.flyflow.outer.api.dto.form.NodeUser;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 管理员转交
 */

@Schema(description = "管理员转交")
@Data
public class AdminHandOverDto {
    /**
     * 任务对象集合
     */

    @Schema(description = "任务对象集合")
    private List<TaskDto> taskDtoList;
    /**
     * 用户
     */

    @Schema(description = "用户")
    private NodeUser user;
    /**
     * 实例id
     */

    @Schema(description = "实例id")
    private String processInstanceId;
    /**
     * 当前用户id
     */

    @Schema(description = "当前用户id")
    private String currentUserId;
    /**
     * 当前用户名
     */

    @Schema(description = "当前用户名")
    private String currentUserName;



}
