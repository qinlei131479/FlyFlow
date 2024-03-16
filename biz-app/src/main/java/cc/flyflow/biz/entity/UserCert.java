package cc.flyflow.biz.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 用户证书
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("`user_cert`")
public class UserCert extends BaseEntity {


    /**
     * 用户id
     */
    @TableField("`user_id`")
    private String userId;

    /**
     * 失效日期
     */
    @TableField("`expire_date`")
    private Date expireDate;
    /**
     * 证书
     */
    @TableField("`content`")
    private byte[] content;
    /**
     * 证书密码
     */
    @TableField("`password`")
    private String password;
}
