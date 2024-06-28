package cc.flyflow.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分页对象
 */
@Schema(description = "分页对象")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageQueryDto {

    /**
     * 页码
     */

    @Schema(description = "页码")
    private Integer pageNum;
    /**
     * 每页的数量
     */

    @Schema(description = "每页的数量")
    private Integer pageSize;


}
