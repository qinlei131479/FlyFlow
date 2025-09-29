package cc.flyflow.outer.api.dto.third;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Schema
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPropertyDto {
    /**
     * 部门id 不能为空
     */

    @Schema(description = "部门id 不能为空")
    private String deptId;
    /**
     * 用户id
     */
    private String userId;
    /**
     * 角色id
     */
    private String roleId;
    /**
     * 标签id
     */
    private String labelId;
    private String labelGroupId;
    /**
     * 岗位id
     */
    private String postId;
    /**
     * 用户名称
     */
    private String userName;




}
