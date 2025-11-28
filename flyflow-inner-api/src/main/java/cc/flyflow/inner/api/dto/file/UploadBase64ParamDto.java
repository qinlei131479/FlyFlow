package cc.flyflow.inner.api.dto.file;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @author: xiaoge
 */
@Data
public class UploadBase64ParamDto {

    @NotBlank
    private String base64;

    @NotBlank
    private String fileName;

}
