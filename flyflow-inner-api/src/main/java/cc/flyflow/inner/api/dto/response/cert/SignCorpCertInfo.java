package cc.flyflow.inner.api.dto.response.cert;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 查询印章的信息 用来盖章加签的
 *
 * @className: SignCertInfo
 * @author: xiaoge
 * @date: 2025/9/25 21:49
 * @Version: 1.0
 * @description:
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class SignCorpCertInfo {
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
