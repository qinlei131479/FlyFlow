package cc.flyflow.cert.dto.request;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 *
 * 生成企业印章图片
 *
 * @className: CreateCoprCertParamVo
 * @author: zhj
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
