package cc.flyflow.common.dto.flow.node;

import cc.flyflow.common.dto.flow.FormItemVO;
import cc.flyflow.common.dto.flow.Nobody;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.IOException;
import java.io.Serial;
import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @date 2024/4/3 16:56
 */
@Schema(description = ": TODO")
@Data
@JsonTypeName("18")
public class VoteNode extends SuperUserNode {
    private static final long serialVersionUID = 1L;
    /**
     * 没有人时处理方式
     */

    @Schema(description = "没有人时处理方式")
    private Nobody nobody;

    /**
     * 操作列表
     */

    @Schema(description = "操作列表")
    private List<Object> operList;


    /**
     * 表单列表
     */
    private List<FormItemVO> formList;

    /**
     * 投票结果执行的js代码
     */
    private String resultJsCode;
    /**
     * 投票结果映射的表单id
     */
    private String resultMappingFormId;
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
