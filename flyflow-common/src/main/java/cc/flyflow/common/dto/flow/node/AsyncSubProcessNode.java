package cc.flyflow.common.dto.flow.node;

import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/4/3 16:56
 */
@Schema(description = ": TODO")
@JsonTypeName("16")
@Data
public class AsyncSubProcessNode extends SubProcessNode {
    private static final long serialVersionUID = 1L;
}
