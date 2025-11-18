package cc.flyflow.inner.api.dto.node;

import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import com.fasterxml.jackson.annotation.JsonTypeName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/4/3 16:56
 */
@EqualsAndHashCode(callSuper = true)
@JsonTypeName("2")
@Data
public class CopyNode extends SuperUserNode {

}
