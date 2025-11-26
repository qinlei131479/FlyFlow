package cc.flyflow.plugins.file.dto.request;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author: xiaoge
 */
@EqualsAndHashCode(callSuper = false)
@Data
public class UploadBase64Dto {

    private String base64;

    private String fileName;

}
