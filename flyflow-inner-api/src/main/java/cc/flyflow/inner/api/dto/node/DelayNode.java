package cc.flyflow.inner.api.dto.node;

import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/4/3 16:56
 */
@EqualsAndHashCode(callSuper = true)
@Schema(description = ": TODO")
@JsonTypeName("7")
@Data
public class DelayNode extends Node {


    @Schema(hidden = true)
    private Object value;
    /**
     * true:延迟时间  false：表示具体时间
     */

    @Schema(description = "true:延迟时间  false：表示具体时间")
    private Boolean mode;
    /**
     * 延迟单位
     */

    @Schema(description = "延迟单位")
    private String delayUnit;
    /**
     * 固定时间类型  1 输入时间 2 来自表单
     */
    private Integer fixTimeFlag=1;
    /**
     * 如果是来自表单  要填写的表单id
     */
    private String fixTimeFormId;
    /**
     * 表单名称
     */
    private String fixTimeFormName;


}
