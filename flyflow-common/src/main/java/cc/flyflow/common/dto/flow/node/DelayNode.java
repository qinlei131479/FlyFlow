package cc.flyflow.common.dto.flow.node;

import cc.flyflow.common.dto.flow.Node;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.IOException;
import java.io.Serial;

/**
 * @author zhj
 * @version 1.0
 * @date 2024/4/3 16:56
 */
@Schema(description = ": TODO")
@JsonTypeName("7")
@Data
public class DelayNode extends Node {

    private static final long serialVersionUID = 1L;


    @Schema(hidden = true)
    private Object value;
    /**
     * true:延迟时间  false：表示具体时间
     */

    @Schema(description = "true:延迟时间  false：表示具体时间")
    private Boolean mode;
    /**
     * 延迟单位
     */

    @Schema(description = "延迟单位")
    private String delayUnit;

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
