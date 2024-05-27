package cc.flyflow.biz.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 标签
 * @author Vincent
 * @since 2023-07-06
 */

@Schema(description = "标签")
@Getter
@Setter
@Accessors(chain = true)
public class Label extends BaseEntity {

    /**
     * 名字
     */

    @Schema(description = "名字")
    @TableField("`name`")
    private String name;


    /**
     * 唯一编码
     */

    @Schema(description = "唯一编码")
    @TableField("`key`")
    private String key;
    /**
     * 标签组key
     */
    @Schema(description = "标签组key")
    @TableField("`label_group_key`")
    private String labelGroupKey;



}
