package cc.flyflow.plugins.cert.dto.request;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 *
 * 生成企业印章图片
 *
 * @className: CreateCoprCertParamVo
 * @author: xiaoge
 * @date: 2025/9/20 17:00
 * @Version: 1.0
 * @description:
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class GenerateCorpCertSealUrlParamVo {

    private String middleText;

    private String topText;


}
