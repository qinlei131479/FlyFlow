package cc.flyflow.plugins.cert.service;


import cc.flyflow.plugins.cert.dto.request.CreateCorpCertParamVo;
import cc.flyflow.plugins.cert.dto.request.GenerateCorpCertSealUrlParamVo;
import cc.flyflow.plugins.cert.dto.response.QueryAllCorpCertVo;
import cc.flyflow.plugins.cert.entity.CorpCert;
import cc.flyflow.outer.api.dto.R;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * @className: ICorpCertService
 * @author: xiaoge
 * @date: 2025/9/20 15:07
 * @Version: 1.0
 * @description:
 */
public interface ICorpCertService extends IService<CorpCert> {
    /**
     * 定时创建新的签章证书
     */
    void produceNewCertByTask();

    /**
     * 新增签章
     *
     * @param createCorpCertParamVo
     * @return
     */
    R<Object> create(CreateCorpCertParamVo createCorpCertParamVo);

    /**
     * 生成印章图片url
     *
     * @param generateCorpCertSealUrlParamVo
     * @return
     */
    R<String> generateSealUrl(GenerateCorpCertSealUrlParamVo generateCorpCertSealUrlParamVo);

    /**
     * 获取所有的印章
     *
     * @return
     */
    R<List<QueryAllCorpCertVo>> queryAllCorpCert();


}
