package cc.flyflow.outer.api.dto.flow;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author xiaoge
 */
@Schema
@Data
public class HttpSetting {


    @Schema(hidden = true)
    private Boolean enable;

    @Schema(hidden = true)
    private String url;

    @Schema(hidden = true)
    private List<HttpSettingData> header;

    @Schema(hidden = true)
    private List<HttpSettingData> body;

    @Schema(hidden = true)
    private List<HttpSettingData> result;

    /**
     * 如果数据是列表  则该字段表示列表的key
     */
    private String resultKey;
}
