package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.SignatureRecord;
import cc.flyflow.outer.api.dto.R;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-10-24 10:26
 */
public interface ISignatureRecordService extends IService<SignatureRecord> {
    /**
     * 保存记录
     *
     * @param signatureRecord
     * @return
     */
    R<Object> create(SignatureRecord signatureRecord);

    /**
     * 获取用户上次的签名数据
     *
     * @return
     */
    R<String> getUserLatestUrl();

    /**
     * 查询用户最新的记录列表 默认10个
     *
     * @return
     */
    R<List<String>> getUserLatestUrlList();

}
