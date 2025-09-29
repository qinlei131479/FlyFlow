package cc.flyflow.outer.api.dto.form;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 富文本
 *
 * @author Huijun Zhao
 * @description
 * @date 2023-07-28 10:36
 */

@Data
public class RichTextValue implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    private String html;
    private String text;

}
