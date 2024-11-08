package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.SignatureRecord;
import cc.flyflow.biz.mapper.SignatureRecordMapper;
import cc.flyflow.biz.service.ISignatureRecordService;
import cc.flyflow.biz.utils.UserUtil;
import cc.flyflow.common.dto.R;
import cn.hutool.core.collection.CollUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-10-24 10:27
 */
@Slf4j
@Service
public class SignatureRecordServiceImpl extends ServiceImpl<SignatureRecordMapper,SignatureRecord> implements ISignatureRecordService {
    /**
     * 保存记录
     *
     * @param signatureRecord
     * @return
     */
    @Override
    public R create(SignatureRecord signatureRecord) {
        signatureRecord.setUserId(UserUtil.getCurrentUserId());
        save(signatureRecord);
        return R.success();
    }

    /**
     * 获取用户上次的签名数据
     *
     * @return
     */
    @Override
    public R<String> getUserLastUrl() {
        List<SignatureRecord> signatureRecordList = this
                .list(QueryWrapper.create().eq(SignatureRecord::getUserId, UserUtil.getCurrentUserId())
                        .orderBy(SignatureRecord::getCreateTime,false));
        if (CollUtil.isNotEmpty(signatureRecordList)) {
            SignatureRecord signatureRecord = signatureRecordList.get(0);

            return R.success(signatureRecord.getUrl());

        }
        return R.success("");
    }
}
