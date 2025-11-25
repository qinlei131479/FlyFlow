package cc.flyflow.upms.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
import java.util.Map;

/**
 * 创建用户数据传输对象
 * 用于封装创建用户时所需的各种信息
 *
 * @author xiaoge
 * @version 1.0
 * @date 2025/9/28 10:06
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class CreateUserDto {

    /**
     * 用户密码
     */
    private String password;

    /**
     * 租户ID
     */
    private String tenantId;
    /**
     * 直属领导id
     */
    @Schema(description = "直属领导id")
    private String parentId;
    /**
     * 用户手机号
     */
    private String phone;

    /**
     * 用户姓名
     */
    private String name;

    /**
     * 头像url
     */
    @Schema(description = "头像url")
    private String avatarUrl;
    /**
     * 邮箱
     */
    private String email;

    private Integer status;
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


    /**
     * 部门ID集合
     * 用户所属的部门列表
     */
    @Schema(description = "部门id集合")
    private List<String> deptIdList;

    /**
     * 标签ID集合
     * 用户关联的标签信息，支持多层标签结构
     */
    private List<List<String>> labelIds;


    /**
     * 字段数据映射
     * 用于存储各种参数数据的键值对
     */
    @Schema(description = "参数数据")
    private Map<String, Object> fieldData;


    /**
     * 角色ID集合
     * 用户分配的具体角色ID列表
     */
    @Schema(description = "角色id集合")
    private List<String> roleIds;

    /**
     * 岗位ID集合
     * 用户担任的岗位列表
     */
    @Schema(description = "岗位id集合")
    private List<String> postIds;
}
