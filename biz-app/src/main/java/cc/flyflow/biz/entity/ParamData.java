package cc.flyflow.biz.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 *参数数据
 * @author Vincent
 * @since 2023-07-06
 */
@Getter
@Setter
@Accessors(chain = true)
public class ParamData extends BaseEntity {


    /**
     * 参数组id
     */
    @TableField("`param_group_key`")
    private String paramGroupKey;

    /**
     * 表单数据
     */
    @TableField("`data`")
    private String data;


    @TableField("`param_key`")
    private String paramKey;



}
