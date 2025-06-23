package cc.flyflow.common.dto.flow;

import lombok.Data;

import java.io.Serializable;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-07-28 10:36
 */
@Data
public class SelectValue implements Serializable {
    private static final long serialVersionUID = 1L;
    private String key;

    private String value;

}
