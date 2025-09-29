package cc.flyflow.outer.api.dto.flow.node;

import cc.flyflow.outer.api.dto.form.NodeUser;
import lombok.Data;

import java.util.List;

/**
 * 其他节点指定的人员范围
 *
 * @author zhj
 * @version 1.0
 * @date 2024/11/16 20:09
 */
@Data
public class FromOtherNodeScope {

    /**
     * 范围
     */
    private int type = 1;
    /**
     * 选项
     */
    private List<NodeUser> options;

}
