package cc.flyflow.biz.vo.message;

import cc.flyflow.outer.api.dto.PageQueryDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/11/26 13:54
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MessageQueryVO extends PageQueryDto {
    /**
     * 是否已读
     */

    @Schema(description = "是否已读")
    private Boolean readed;
    /**
     * id
     */

    @Schema(description = "id")
    private String id;

}
