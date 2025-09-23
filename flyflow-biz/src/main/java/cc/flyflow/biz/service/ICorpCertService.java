package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.CorpCert;
import cc.flyflow.biz.vo.cert.request.CreateCorpCertParamVo;
import cc.flyflow.biz.vo.cert.request.GenerateCorpCertSealUrlParamVo;
import cc.flyflow.biz.vo.cert.response.QueryAllCorpCertVo;
import cc.flyflow.common.dto.R;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * @className: ICorpCertService
 * @author: zhj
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
     * @param createCorpCertParamVo
     * @return
     */
    R create(CreateCorpCertParamVo createCorpCertParamVo);

    /**
     * 生成印章图片url
     * @param generateCorpCertSealUrlParamVo
     * @return
     */
    R<String> generateSealUrl(GenerateCorpCertSealUrlParamVo generateCorpCertSealUrlParamVo);

    /**
     * 获取所有的印章
     * @return
     */
    R<List<QueryAllCorpCertVo>> queryAllCorpCert();

    /**
     * 根据印章类型 获取印章管理员
     * @param sealType
     * @return
     */
    R<String> queryAdminIdBySealType(String sealType);
}
