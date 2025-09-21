package cc.flyflow.biz.entity;

import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import cc.flyflow.inner.api.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 部门表
 * </p>
 *
 * @author Vincent
 * @since 2023-07-06
 */
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "dept",onInsert = InsertEntityListener.class,onUpdate = UpdateEntityListener.class)
public class Dept  extends BaseEntity {

    /**
     * 部门名
     */
    @Column("name_col")
    private String name;

    /**
     * 上级部门id
     */
    @Column("parent_id_col")
    private String parentId;





    @Column("status_col")
    private Integer status;
    @Column("sort_col")
    private Integer sort;
}
