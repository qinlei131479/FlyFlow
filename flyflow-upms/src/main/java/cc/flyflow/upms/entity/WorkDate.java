package cc.flyflow.upms.entity;

import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import cc.flyflow.inner.api.entity.BaseEntity;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 工作日
 */
@Getter
@Setter
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@Table(value = "work_date", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
public class WorkDate extends BaseEntity {


    /**
     * 日期
     */
    @Column("date_col")
    private Date date;
    /**
     * 类型 1工作日 2休息日
     */
    @Column("type_col")
    private Integer type;


}
