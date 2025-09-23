package cc.flyflow.common.dto;

import lombok.Data;

import java.io.IOException;
import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhj
 * @version 1.0
 * @description: 表单变化记录对象
 * @date 2024/2/19 16:12
 */
@Data
public class FormChangeRecordDto implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 表单id
     */
    private String formId;
    /**
     * 改变人的id
     */
    private String userId;
    /**
     * 改变人的名字
     */
    private String userName;
    /**
     * 表单值
     */
    private Object value;
    /**
     * 旧的表单值
     */
    private Object oldValue;
    /**
     * 改变的时间
     */
    private String date;

    @Serial
    private void writeObject(java.io.ObjectOutputStream stream)
            throws IOException {
        stream.defaultWriteObject();
    }

    @Serial
    private void readObject(java.io.ObjectInputStream stream)
            throws IOException, ClassNotFoundException {
        stream.defaultReadObject();
    }
}
