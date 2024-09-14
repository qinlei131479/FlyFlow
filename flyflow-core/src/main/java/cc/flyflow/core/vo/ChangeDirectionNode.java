package cc.flyflow.core.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@Builder
@NoArgsConstructor
public class ChangeDirectionNode {

    private String nodeId;

    private String flowUniqueId;

    private String executionId;

}
