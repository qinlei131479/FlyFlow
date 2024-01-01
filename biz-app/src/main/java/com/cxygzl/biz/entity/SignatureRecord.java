package com.cxygzl.biz.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 签名url记录表
 * </p>
 *
 * @author Vincent
 * @since 2023-10-24
 */
@ApiModel(description = "<p> 签名url记录表 </p>")
@Getter
@Setter
@Accessors(chain = true)
@TableName("`signature_record`")
public class SignatureRecord extends BaseEntity {



    /**
     * 签名图片url
     */
    @ApiModelProperty(value = "签名图片url", position = 1)
    @TableField("`url`")
    private String url;

    /**
     * 用户
     */
    @ApiModelProperty(value = "用户", position = 2)
    @TableField("`user_id`")
    private String userId;


    /**
     * 租户id
     */
    @ApiModelProperty("租户id")
    @TableField("`tenant_id`")
    private String tenantId;
}
