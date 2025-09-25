package cc.flyflow.file.dto.request;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author huiju
 */
@EqualsAndHashCode
@Data
public class UploadBase64Dto {

    private String base64;

    private String fileName;

}
