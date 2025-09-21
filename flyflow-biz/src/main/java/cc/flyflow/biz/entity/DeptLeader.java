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
 * 部门-主管表
 *
 * @author Vincent
 * @since 2023-12-27
 */
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "dept_leader",onInsert = InsertEntityListener.class,onUpdate = UpdateEntityListener.class)
public class DeptLeader extends BaseEntity {


    /**
     * 部门id
     */
    @Column("dept_id_col")
    private String  deptId;


    /**
     * 主管user_id
     */
    @Column("user_id_col")
    private String userId;

}
