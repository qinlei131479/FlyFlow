package cc.flyflow.outer.api.dto.form;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-07-25 09:34
 */
@Data
public class AreaFormValue implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 属性编码
     */
    private String code;

    /**
     * 属性名称
     */
    private String name;

    /**
     * 属性值列表
     */
    private List<String> value;

    /**
     * 名称对象列表
     */
    private List<String> nameObj;


}
