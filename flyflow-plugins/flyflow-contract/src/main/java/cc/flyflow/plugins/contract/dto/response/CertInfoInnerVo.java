package cc.flyflow.plugins.contract.dto.response;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 内部生成的签章信息
 *
 * @className: CertInfoVo
 * @author: xiaoge
 * @date: 2025/9/20 16:17
 * @Version: 1.0
 * @description:
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class CertInfoInnerVo {
    /**
     * 签章证书
     */
    private String pfx;
    /**
     * 证书密码
     */
    private String password;
    /**
     * 签章图片
     */
    private String imgUrl;

}
