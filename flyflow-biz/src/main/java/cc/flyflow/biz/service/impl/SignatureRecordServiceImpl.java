package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.SignatureRecord;
import cc.flyflow.biz.mapper.SignatureRecordMapper;
import cc.flyflow.biz.service.ISignatureRecordService;
import cc.flyflow.inner.api.utils.UserUtil;
import cc.flyflow.outer.api.dto.R;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-10-24 10:27
 */
@Slf4j
@Service
public class SignatureRecordServiceImpl extends ServiceImpl<SignatureRecordMapper, SignatureRecord> implements ISignatureRecordService {
    /**
     * 保存记录
     *
     * @param signatureRecord
     * @return
     */
    @Override
    public R<Object> create(SignatureRecord signatureRecord) {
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
    public R<String> getUserLatestUrl() {
        SignatureRecord one = this
                .getOne(QueryWrapper.create()
                        .eq(SignatureRecord::getUserId, UserUtil.getCurrentUserId())
                        .orderBy(SignatureRecord::getCreateTime, false));
        if (one != null) {
            return R.success(one.getUrl());

        }
        return R.success("");
    }

    /**
     * 查询用户最新的记录列表 默认10个
     *
     * @return
     */
    @Override
    public R<List<String>> getUserLatestUrlList() {


        List<SignatureRecord> list = this.queryChain().eq(SignatureRecord::getUserId, UserUtil.getCurrentUserId())
                .orderBy(SignatureRecord::getCreateTime, false)
                .limit(10).list();
        List<String> collect = list.stream().map(SignatureRecord::getUrl).collect(Collectors.toList());
        return R.success(collect);
    }
}
