package cc.flyflow.outer.api.dto.form;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 级联
 */
@Data
public class CascadeFormValue implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String key;
    private String label;
    private List<String> value;
    private List<String> labelList;

}
