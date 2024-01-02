package com.cxygzl.biz.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class BaseEntity {


    /**
     * 租户id
     */
    @ApiModelProperty("租户id")
    @TableField("`tenant_id`")
    private String tenantId;

    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id", position = 19)
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 逻辑删除字段
     */
    @ApiModelProperty(value = "逻辑删除字段", position = 20)
    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Boolean delFlag;
    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间", position = 21)
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间", position = 22)
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

}
