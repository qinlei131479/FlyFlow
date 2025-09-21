package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.entity.PersonalCert;
import cc.flyflow.biz.mapper.PersonalCertMapper;
import cc.flyflow.biz.service.IPersonalCertService;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.exception.BusinessException;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.resrun.sdk.enums.APIResultEnum;
import org.resrun.sdk.service.SDKService;
import org.resrun.sdk.vo.base.Result;
import org.resrun.sdk.vo.request.CertEventRequest;
import org.resrun.sdk.vo.response.CertEventResponse;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.UUID;

import static cc.flyflow.biz.entity.table.PersonalCertTableDef.PERSONAL_CERT;

/**
 * @className: PersonalCertServiceImpl
 * @author: zhj
 * @date: 2025/9/20 16:06
 * @Version: 1.0
 * @description:
 */
@Slf4j
@Service
public class PersonalCertServiceImpl extends ServiceImpl<PersonalCertMapper, PersonalCert> implements IPersonalCertService {

    @Resource
    private SDKService sdkService;



    /**
     * 查询个人签章 若没有 就生成新的
     *
     * @param userId
     * @return
     */
    @Override
    public PersonalCert queryPersonalCertAndWithoutProduceNew(String userId) {
        PersonalCert personalCert = this.queryChain()
                .select(PERSONAL_CERT.ALL_COLUMNS)
                .eq(PersonalCert::getUserId, userId)
                .lt(PersonalCert::getEffectStartTime, new Date())
                .gt(PersonalCert::getEffectEndTime, DateUtil.offsetMinute(new Date(), 10))
                .one();
        if (personalCert != null) {
            return personalCert;
        }

        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(userId, null);

        //生成新的证书
        CertEventRequest certEventRequest = new CertEventRequest();
        certEventRequest.setCertSubject("FlyFlow@" + userDto.getName());
        certEventRequest.setCertPassword(RandomUtil.randomString(32));
        certEventRequest.setUniqueCode(UUID.randomUUID().toString());
        Result<CertEventResponse> entCert = sdkService.certEvent(certEventRequest);
        if (entCert == null || !entCert.getCode().equals(APIResultEnum.SUCCESS.getCode())) {
           throw new BusinessException(entCert.getMessage());
        }
        CertEventResponse data = entCert.getData();
        PersonalCert cert = new PersonalCert();
        cert.setUserId(userId);
        cert.setCertSubject(data.getCertSubject());
        cert.setCertPassword(data.getCertPassword());
        cert.setUniqueCode(certEventRequest.getUniqueCode());
        cert.setCertSn(data.getCertSN());
        cert.setPfx(data.getPfx());
        cert.setEffectStartTime(DateUtil.parse(data.getCertValidityNotBefore(),"yyyyMMddHHmmss"));
        cert.setEffectEndTime(DateUtil.parse(data.getCertValidityNotAfter(),"yyyyMMddHHmmss"));
        this.save(cert);



        return cert;
    }
}
