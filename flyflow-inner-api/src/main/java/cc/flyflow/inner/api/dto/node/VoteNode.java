package cc.flyflow.inner.api.dto.node;

import cc.flyflow.inner.api.dto.node.config.Nobody;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @date 2024/4/3 16:56
 */
@EqualsAndHashCode(callSuper = true)
@Schema(description = ": TODO")
@Data
@JsonTypeName("18")
public class VoteNode extends SuperUserNode {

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

}
