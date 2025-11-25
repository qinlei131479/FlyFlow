package cc.flyflow.upms.dto.request.menu;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @className: EditMenuDto
 * @author: xiaoge
 * @date: 2025/9/28 15:10
 * @Version: 1.0
 * @description:
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class EditMenuDto extends CreateMenuDto {

    private String id;
}
