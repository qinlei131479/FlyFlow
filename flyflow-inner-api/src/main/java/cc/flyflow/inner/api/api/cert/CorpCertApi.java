package cc.flyflow.inner.api.api.cert;

import cc.flyflow.inner.api.dto.response.cert.SignCorpCertInfo;
import cc.flyflow.outer.api.dto.R;

/**
 * @className: CorpCertApi
 * @author: xiaoge
 * @date: 2025/9/25 21:43
 * @Version: 1.0
 * @description:
 */
public interface CorpCertApi {

    /**
     * 根据印章类型 获取印章管理员
     *
     * @param sealType
     * @return
     */
    R<String> queryAdminIdBySealType(String sealType);

    /**
     * 根据印章类型 返回印章信息来加签
     *
     * @param sealType
     * @return
     */
    SignCorpCertInfo queryCertInfoBySealType(String sealType);
}
