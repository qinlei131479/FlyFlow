package cc.flyflow.biz.vo;

import cc.flyflow.outer.api.dto.flow.HttpSetting;
import cc.flyflow.outer.api.dto.form.UploadValue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

/**
 * 图片识别参数
 * @author xiaoge
 */
@Data
public class FormRecognizeImgParamVo {
    /**
     * 流程id
     */
    @NotBlank
    private String flowId;
    /**
     * 表单id
     */
    @NotBlank
    private String formId;

    private Map<String, Object> paramMap;
    /**
     * 流程示例id
     */
    private String processInstanceId;

    @NotNull
    private HttpSetting httpSetting;

    /**
     * 图片信息
     */
    @NotNull
    private UploadValue uploadValue;
}
