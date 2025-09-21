package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.PersonalCert;
import com.mybatisflex.core.service.IService;

/**
 * @className: IPersonalCertService
 * @author: zhj
 * @date: 2025/9/20 16:05
 * @Version: 1.0
 * @description:
 */
public interface IPersonalCertService extends IService<PersonalCert> {
    /**
     * 查询个人签章 若没有 就生成新的
     * @param userId
     * @return
     */
    PersonalCert queryPersonalCertAndWithoutProduceNew(String userId);

}
