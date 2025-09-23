package cc.flyflow.common.dto.flow.node;

import cc.flyflow.common.dto.flow.NodeUser;
import lombok.Data;

import java.io.IOException;
import java.io.Serial;
import java.util.List;

/**
 * 其他节点指定的人员范围
 * @author zhj
 * @version 1.0
 * @date 2024/11/16 20:09
 */
@Data
public class FromOtherNodeScope {
    private static final long serialVersionUID = 1L;
    /**
     * 范围
     */
    private int type =1;
    /**
     * 选项
     */
    private List<NodeUser> options;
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
