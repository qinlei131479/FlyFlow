package cc.flyflow.upms.dto.request;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @className: EditPasswordDto
 * @author: xiaoge
 * @date: 2025/9/28 10:01
 * @Version: 1.0
 * @description:
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class EditUserPasswordDto {

    private String id;

    private String password;
}
