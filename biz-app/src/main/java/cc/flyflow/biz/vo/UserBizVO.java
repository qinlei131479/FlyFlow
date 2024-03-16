package cc.flyflow.biz.vo;

import cc.flyflow.biz.entity.User;
import cc.flyflow.common.dto.flow.NodeUser;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 用户对象
 */
@ApiModel(description = "用户对象")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserBizVO extends User {

    /**
     * 部门名称
     */
    @ApiModelProperty(value = "部门名称", position = 1)
    private String deptName;
    /**
     * 直属主管对象集合
     */
    @ApiModelProperty(value = "直属主管对象集合", position = 2)
    private List<NodeUser> parentShow;
    /**
     * 部门id集合
     */
    @ApiModelProperty(value = "部门id集合", position = 3)
    private List<String> depIdList;
    /**
     * 角色集合
     */
    @ApiModelProperty(value = "角色集合", position = 4)
    private Set<String> roles;
    /**
     * 权限集合
     */
    @ApiModelProperty(value = "权限集合", position = 5)
    private Set<String> perms;
    /**
     * 扩展字段
     */
    @ApiModelProperty(value = "扩展字段", position = 6)
    private List<UserFieldDataVo> userFieldDataList;
    /**
     * 参数数据
     */
    @ApiModelProperty(value = "参数数据", position = 7)
    private Map<String,Object> fieldData;
    /**
     * 验证码
     */
    @ApiModelProperty(value = "验证码", position = 8)
    private String verifyCode;
    /**
     * 验证码key
     */
    @ApiModelProperty(value = "验证码key", position = 9)
    private String verifyCodeKey;
    /**
     * 角色id集合
     */
    @ApiModelProperty(value = "角色id集合", position = 10)
    private List<String> roleIds;


}
