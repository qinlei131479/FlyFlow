package cc.flyflow.upms.entity;

import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import cc.flyflow.inner.api.entity.BaseEntity;
import cc.flyflow.upms.config.UserOnSetListener;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 用户表
 * </p>
 *
 * @author Vincent
 * @since 2023-07-06
 */
@Schema(description = "<p> 用户表 </p>")
@Getter
@Setter
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@Table(onSet = UserOnSetListener.class, value = "user", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
public class User extends BaseEntity {


    /**
     * 用户名
     */
    @Schema(description = "用户名")
    @com.mybatisflex.annotation.Column("name_col")
    private String name;

    /**
     * 拼音  全拼
     */
    @Schema(description = "拼音  全拼")
    @com.mybatisflex.annotation.Column("pinyin_col")
    private String pinyin;

    /**
     * 直属领导id
     */
    @Schema(description = "直属领导id")
    @com.mybatisflex.annotation.Column("parent_id_col")
    private String parentId;

    /**
     * 拼音, 首字母缩写
     */
    @Schema(description = "拼音, 首字母缩写")
    @com.mybatisflex.annotation.Column("py_col")
    private String py;


    /**
     * 头像url
     */
    @Schema(description = "头像url")
    @com.mybatisflex.annotation.Column("avatar_url_col")
    private String avatarUrl;

    /**
     * 邮箱
     */
    @com.mybatisflex.annotation.Column("email_col")
    private String email;


    /**
     * 登录密码
     */
    @Schema(description = "登录密码")
    @com.mybatisflex.annotation.Column(value = "password_col")
    private String password;
    /**
     * 登录密码校验key
     */
    @Schema(description = "登录密码校验key")
    @com.mybatisflex.annotation.Column(value = "password_key_col")
    private String passwordKey;

    /**
     * 手机号
     */
    @Schema(description = "手机号")
    @com.mybatisflex.annotation.Column("phone_col")
    private String phone;
    @Schema(hidden = true)
    @com.mybatisflex.annotation.Column("status_col")
    private Integer status;
    /**
     * 是否是飞书账号，只有飞书账号才会给飞书发消息
     */
    @com.mybatisflex.annotation.Column("is_fs_account_col")
    private Integer fsAccount;
    /**
     * 是否是钉钉账号，只有钉钉账号才会给钉钉发消息
     */
    @com.mybatisflex.annotation.Column("is_dd_account_col")
    private Integer ddAccount;
    /**
     * 是否是企微账号，只有企微账号才会给企微发消息
     */
    @com.mybatisflex.annotation.Column("is_qw_account_col")
    private Integer qwAccount;
}
