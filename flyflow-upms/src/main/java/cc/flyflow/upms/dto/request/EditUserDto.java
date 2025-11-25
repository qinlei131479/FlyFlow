package cc.flyflow.upms.dto.request;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @className: EditUserDto
 * @author: xiaoge
 * @date: 2025/9/28 10:39
 * @Version: 1.0
 * @description:
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class EditUserDto extends CreateUserDto {

    private String id;
}
