package cc.flyflow.biz.entity;

import com.mybatisflex.annotation.Column;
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
