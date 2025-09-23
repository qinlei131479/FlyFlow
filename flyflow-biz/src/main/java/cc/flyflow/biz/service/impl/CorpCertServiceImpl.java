package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.convert.CorpCertConvert;
import cc.flyflow.biz.entity.CorpCert;
import cc.flyflow.biz.local.service.ILocalTenantService;
import cc.flyflow.biz.mapper.CorpCertMapper;
import cc.flyflow.biz.service.ICorpCertService;
import cc.flyflow.biz.service.IFileService;
import cc.flyflow.biz.vo.cert.request.CreateCorpCertParamVo;
import cc.flyflow.biz.vo.cert.request.GenerateCorpCertSealUrlParamVo;
import cc.flyflow.biz.vo.cert.response.QueryAllCorpCertVo;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.exception.BusinessException;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.resrun.sdk.enums.APIResultEnum;
import org.resrun.sdk.service.EntSealGenerateService;
import org.resrun.sdk.service.SDKService;
import org.resrun.sdk.vo.base.Result;
import org.resrun.sdk.vo.request.CertEventRequest;
import org.resrun.sdk.vo.response.CertEventResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static cc.flyflow.biz.entity.table.CorpCertTableDef.CORP_CERT;
import static cc.flyflow.common.constants.FlyFlowConstant.RedisKeyClass.REFRESH_CERT_BY_TASK_KEY;

/**
 * @className: CorpCertServiceImpl
 * @author: zhj
 * @date: 2025/9/20 15:07
 * @Version: 1.0
 * @description:
 */
@Slf4j
@Service
public class CorpCertServiceImpl extends ServiceImpl<CorpCertMapper, CorpCert> implements ICorpCertService {

    @Resource
    private ILocalTenantService localTenantService;
    @Resource
    private SDKService sdkService;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private EntSealGenerateService entSealGenerateService;


    @Resource
    private IFileService fileService;


    @Resource
    private CorpCertConvert corpCertConvert;


    /**
     * 定时任务  20分钟查询一次 刷新证书
     */
    @Scheduled(cron = "0 0/20 * * * ?")
    @Async
    public void performTask() {
        Boolean b = stringRedisTemplate.opsForValue().setIfAbsent(REFRESH_CERT_BY_TASK_KEY, "1", Duration.ofHours(1));
        if (!b) {
            return;
        }
        log.info("开始检查刷新企业证书");
        try {
            this.produceNewCertByTask();
        } finally {
            stringRedisTemplate.delete(REFRESH_CERT_BY_TASK_KEY);
        }
    }

    /**
     * 定时创建新的签章证书
     */
    @Override
    public void produceNewCertByTask() {
        List<String> tenantIdList = localTenantService.queryAllTenantIdList().getData();
        for (String s : tenantIdList) {
            TenantUtil.setAndReverse(s, () -> {
                //还有1个小时 到期的证书
                List<CorpCert> list = this.queryChain().le(CorpCert::getEffectEndTime, DateUtil.offsetHour(new Date(), 1)).list();
                for (CorpCert cert : list) {

                    //生成新的证书
                    produceNewAndSetValue(cert);
                    this.updateById(cert);
                }
            });
        }

    }

    private void produceNewAndSetValue(CorpCert cert) {
        CertEventRequest certEventRequest = new CertEventRequest();
        certEventRequest.setCertSubject("FlyFlow@" + cert.getCorpName());
        certEventRequest.setCertPassword(RandomUtil.randomString(32));
        certEventRequest.setUniqueCode(UUID.randomUUID().toString());
        Result<CertEventResponse> entCert = sdkService.certEvent(certEventRequest);
        if (entCert == null || !entCert.getCode().equals(APIResultEnum.SUCCESS.getCode())) {
            throw new BusinessException(entCert.getMessage());
        }
        CertEventResponse data = entCert.getData();
        cert.setCertSubject(data.getCertSubject());
        cert.setCertPassword(data.getCertPassword());
        cert.setUniqueCode(certEventRequest.getUniqueCode());
        cert.setCertSn(data.getCertSN());
        cert.setPfx(data.getPfx());
        cert.setEffectStartTime(DateUtil.parse(data.getCertValidityNotBefore(), "yyyyMMddHHmmss"));
        cert.setEffectEndTime(DateUtil.parse(data.getCertValidityNotAfter(), "yyyyMMddHHmmss"));
    }

    /**
     * 新增签章
     *
     * @param createCorpCertParamVo
     * @return
     */
    @Transactional
    @Override
    public R create(CreateCorpCertParamVo createCorpCertParamVo) {
        String sealType = createCorpCertParamVo.getSealType();
        CorpCert corpCert = this.queryChain().select(CORP_CERT.DEFAULT_COLUMNS).eq(CorpCert::getSealType, sealType).one();


        CorpCert cert = new CorpCert();
        if (corpCert != null) {
            cert = corpCertConvert.toSelf(corpCert);
        }
        cert.setSealType(sealType);
        cert.setCorpName(createCorpCertParamVo.getCorpName());
        cert.setType(createCorpCertParamVo.getType());
        cert.setAdminId(createCorpCertParamVo.getAdmin().get(0).getId());
        cert.setAdmin(createCorpCertParamVo.getAdmin());
        cert.setTopText(createCorpCertParamVo.getTopText());
        cert.setMiddleText(createCorpCertParamVo.getMiddleText());

        produceNewAndSetValue(cert);


        if (createCorpCertParamVo.getType() == 1) {
            //生成图片
            byte[] entSealByte = entSealGenerateService.generateEntSeal(createCorpCertParamVo.getTopText(), createCorpCertParamVo.getMiddleText());
            if (entSealByte == null) {
                return R.fail("签章制作失败");
            }
            String url = fileService.save(entSealByte, "a.png").getData();
            cert.setUrl(url);
        } else {
            cert.setUrl(createCorpCertParamVo.getUrl());
        }

        this.saveOrUpdate(cert);

        return R.success(cert.getUrl());
    }

    /**
     * 生成印章图片url
     *
     * @param generateCorpCertSealUrlParamVo
     * @return
     */
    @Override
    public R<String> generateSealUrl(GenerateCorpCertSealUrlParamVo generateCorpCertSealUrlParamVo) {
        //生成图片
        byte[] entSealByte = entSealGenerateService.generateEntSeal(generateCorpCertSealUrlParamVo.getTopText(), generateCorpCertSealUrlParamVo.getMiddleText());
        if (entSealByte == null) {
            return R.fail("签章制作失败");
        }
        String url = fileService.save(entSealByte, "a.png").getData();
        return R.success(url);
    }

    /**
     * 获取所有的印章
     *
     * @return
     */
    @Override
    public R<List<QueryAllCorpCertVo>> queryAllCorpCert() {
        List<CorpCert> list = this.queryChain().select(CORP_CERT.DEFAULT_COLUMNS).list();
        return R.success(corpCertConvert.toQueryAllCorpCertVoList(list));
    }

    /**
     * 根据印章类型 获取印章管理员
     *
     * @param sealType
     * @return
     */
    @Override
    public R<String> queryAdminIdBySealType(String sealType) {
        CorpCert corpCert = this.queryChain()
                .ge(CorpCert::getEffectEndTime, DateUtil.offsetMinute(new Date(), 10))
                .eq(CorpCert::getSealType, sealType)
                .one();
        if (corpCert != null) {
            return R.success(corpCert.getAdminId());
        }

        return R.fail("未获取到印章管理员");
    }
}
