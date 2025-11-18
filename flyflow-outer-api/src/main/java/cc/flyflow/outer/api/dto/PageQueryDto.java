package cc.flyflow.outer.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分页对象
 *
 * @author xiaoge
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
    @NotNull
    private Integer pageNum;
    /**
     * 每页的数量
     */

    @Schema(description = "每页的数量")
    @NotNull
    private Integer pageSize;


}
