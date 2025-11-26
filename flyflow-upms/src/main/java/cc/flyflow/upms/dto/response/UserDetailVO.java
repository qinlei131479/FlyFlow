package cc.flyflow.upms.dto.response;

import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.third.UserDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 用户对象
 *
 * @author xiaoge
 */

@Schema(description = "用户对象")
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
public class UserDetailVO extends UserDto {


    /**
     * 直属主管对象集合
     */

    @Schema(description = "直属主管对象集合")
    private List<NodeUser> parentShow;
    /**
     * 部门id集合
     */

    @Schema(description = "部门id集合")
    private List<String> deptIdList;

    /**
     * 扩展字段
     */

    @Schema(description = "扩展字段")
    private List<UserFieldDataVo> userFieldDataList;


    /**
     * 角色id集合
     */

    @Schema(description = "角色id集合")
    private List<String> roleIds;
    /**
     * 岗位id集合
     */
    @Schema(description = "岗位id集合")
    private List<String> postIds;
    /**
     * 标签id集合
     */
    private List<List<String>> labelIds;


}
