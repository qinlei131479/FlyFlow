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
 * 消息模板
 */
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "message_template", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
@EqualsAndHashCode(callSuper = true)
public class MessageTemplate extends BaseEntity {


    /**
     * 标题
     */
    @Column("title_col")
    private String title;

    /**
     * 内容
     */
    @Column("content_col")
    private String content;

    /**
     * 类型
     */
    @Column("type_col")
    private String type;


}
