package cc.flyflow.biz.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.core.keygen.KeyGenerators;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

@Schema
@Data
public class BaseEntity {


    /**
     * 租户id
     */

    @Schema(description = "租户id")
    @Column(value = "tenant_id",tenantId = true)
    private String tenantId;

    /**
     * 用户id
     */

    @Schema(description = "用户id")
    @Id(keyType = KeyType.Generator,value = KeyGenerators.snowFlakeId)
    private String id;

    /**
     * 逻辑删除字段
     */

    @Schema(description = "逻辑删除字段")
    @Column(isLogicDelete = true,onInsertValue = "0")
    private Integer delFlag;
    /**
     * 创建时间
     */

    @Schema(description = "创建时间")
    @Column(onInsertValue = "now()")
    private Date createTime;

    /**
     * 更新时间
     */

    @Schema(description = "更新时间")
    @Column(onInsertValue = "now()",onUpdateValue = "now()")
    private Date updateTime;

}
