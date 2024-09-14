package cc.flyflow.biz.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 用户-岗位
 * </p>
 *
 * @author Vincent
 * @since 2023-07-06
 */
@Getter
@Setter
@Accessors(chain = true)
public class UserPost extends BaseEntity {

    /**
     * 用户id
     */
    @TableField("`user_id`")
    private String userId;

    /**
     * 岗位id
     */
    @TableField("`post_id`")
    private String postId;
}
