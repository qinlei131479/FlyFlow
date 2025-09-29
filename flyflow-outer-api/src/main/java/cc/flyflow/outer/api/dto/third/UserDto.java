package cc.flyflow.outer.api.dto.third;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    /**
     * 用户id 不能为空
     */
    private String id;
    /**
     * 直属领导id
     */
    private String parentId;
    /**
     * 邮箱
     */
    private String email;

    /**
     * 用户姓名 不能为空
     */
    private String name;
    /**
     * 用户头像 不能为空
     */
    private String avatarUrl;
    /**
     * 用户所属部门id 可以为空
     */
    private List<String> deptIdList;
    /**
     * 用户状态 0禁用 1启用
     */
    private Integer status;

    /**
     * 手机号
     */
    private String phone;
    /**
     * 部门名称
     */
    private String deptName;
    /**
     * 租户id
     */
    private String tenantId;

    /**
     * 是否是飞书账号，只有飞书账号才会给飞书发消息
     */
    private Integer fsAccount;
    /**
     * 是否是钉钉账号，只有钉钉账号才会给钉钉发消息
     */
    private Integer ddAccount;
    /**
     * 是否是企微账号，只有企微账号才会给企微发消息
     */
    private Integer qwAccount;
}
