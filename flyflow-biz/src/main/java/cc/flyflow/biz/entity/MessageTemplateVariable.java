package cc.flyflow.biz.entity;

import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import cc.flyflow.inner.api.entity.BaseEntity;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 消息模板-变量
 */
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "message_template_variable", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
@EqualsAndHashCode(callSuper = true)
public class MessageTemplateVariable extends BaseEntity {


    /**
     * 变量名称
     */
    @Column("name_col")
    private String name;

    /**
     * 变量key
     */
    @Column("key_col")
    private String key;

    /**
     * 类型
     */
    @Column("type_col")
    private String type;


}
