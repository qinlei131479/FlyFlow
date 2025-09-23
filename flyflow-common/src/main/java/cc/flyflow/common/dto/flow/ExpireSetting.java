package cc.flyflow.common.dto.flow;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 过期设置
 * @author huiju
 */
@Schema(description = "过期设置")
@Data
public class ExpireSetting implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * 是否启用
     */

    @Schema(description = "是否启用")
    private Boolean enable;
    /**
     * 提醒时间数值
     */

    @Schema(description = "提醒时间数值")
    private Integer value;
    /**
     * 提醒时间单位
     */

    @Schema(description = "提醒时间单位")
    private String valueUnit;
    /**
     * 1通知2自动通过3自动拒绝4指定人员
     */

    @Schema(description = "1通知2自动通过3自动拒绝4指定人员")
    private Integer type;

    /**
     * 一次提醒还是循环
     */

    @Schema(description = "一次提醒还是循环")
    private Boolean once;
    /**
     * 提醒次数
     */
    private Integer alertTimes;
    /**
     * 提醒间隔
     */
    private Integer alertValue;
    /**
     * 提醒间隔单位
     */
    private String alertValueUnit;

}
