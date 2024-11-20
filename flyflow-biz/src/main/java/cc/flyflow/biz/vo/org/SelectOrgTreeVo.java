package cc.flyflow.biz.vo.org;

import cc.flyflow.common.dto.flow.node.FromOtherNodeScope;
import lombok.Data;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/11/16 20:20
 */
@Data
public class SelectOrgTreeVo {

    private String deptId;

    private String type;

    private FromOtherNodeScope scopeConfig;
}
