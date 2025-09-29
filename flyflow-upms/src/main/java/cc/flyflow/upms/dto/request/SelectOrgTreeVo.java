package cc.flyflow.upms.dto.request;

import cc.flyflow.outer.api.dto.flow.node.FromOtherNodeScope;
import lombok.Data;

/**
 * @author zhj
 * @version 1.0
 * @date 2024/11/16 20:20
 */
@Data
public class SelectOrgTreeVo {

    private String deptId;

    private String type;

    private FromOtherNodeScope scopeConfig;
}
