package cc.flyflow.common.dto.flow;

import lombok.Data;

import java.io.Serializable;

@Data
public class SameAsStarter implements Serializable {
    private static final long serialVersionUID = 1L;

    private String handler;


}
