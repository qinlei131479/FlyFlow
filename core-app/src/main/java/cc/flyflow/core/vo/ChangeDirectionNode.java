package cc.flyflow.core.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class ChangeDirectionNode {

    private String nodeId;

    private String flowUniqueId;

    private String executionId;

}
