package cc.flyflow.inner.api.api.cert;

import cc.flyflow.inner.api.dto.response.cert.SignPersonalCertInfo;

/**
 * @className: CorpCertApi
 * @author: xiaoge
 * @date: 2025/9/25 21:43
 * @Version: 1.0
 * @description:
 */
public interface PersonalCertApi {


    /**
     * 返回个人印章信息 若没有就生成新的返回
     *
     * @param sealType
     * @return
     */
    SignPersonalCertInfo queryPersonalCertAndWithoutProduceNew(String userId);
}
