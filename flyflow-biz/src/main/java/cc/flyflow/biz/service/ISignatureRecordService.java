package cc.flyflow.biz.service;

import com.baomidou.mybatisplus.extension.service.IService;
import cc.flyflow.biz.entity.SignatureRecord;
import cc.flyflow.common.dto.R;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-10-24 10:26
 */
public interface ISignatureRecordService extends IService<SignatureRecord> {
    /**
     * 保存记录
     * @param signatureRecord
     * @return
     */
    R create(SignatureRecord signatureRecord);

    /**
     * 获取用户上次的签名数据
     * @return
     */
    R<String> getUserLastUrl();

}
