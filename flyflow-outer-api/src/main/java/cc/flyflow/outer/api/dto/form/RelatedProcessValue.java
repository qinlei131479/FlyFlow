package cc.flyflow.outer.api.dto.form;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class RelatedProcessValue implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String flowId;

    private String processInstanceId;
    private String processName;
    private Integer tabIndex;

}
