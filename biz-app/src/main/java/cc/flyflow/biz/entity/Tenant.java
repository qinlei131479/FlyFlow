package cc.flyflow.biz.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 租户
 * </p>
 *
 * @author Vincent
 * @since 2023-07-06
 */
@Getter
@Setter
@Accessors(chain = true)
public class Tenant extends BaseEntity {


    /**
     * 名称
     */
    @TableField("`name`")
    private String name;


    /**
     * 管理员id
     */
    @TableField("`admin_id`")
    private String adminId;
    @TableField("`admin_name`")
    private String adminName;


    @TableField("`status`")
    private Integer status;
    /**
     * 管理员手机号
     */
    @TableField("`admin_phone`")
    private String adminPhone;
}
