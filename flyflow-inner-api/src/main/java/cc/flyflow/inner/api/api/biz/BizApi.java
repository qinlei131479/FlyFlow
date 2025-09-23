package cc.flyflow.inner.api.api.biz;

import cc.flyflow.common.dto.R;
import cc.flyflow.inner.api.dto.request.core.SignContractFinishedParam;

/**
 * @className: BizApi
 * @author: zhj
 * @date: 2025/9/23 20:54
 * @Version: 1.0
 * @description:
 */
public interface BizApi {

    /**
     * 合同签署完成事件通知
     * @param param
     * @return
     */
    R<Object> signContractFinishedEvent(SignContractFinishedParam param);

}
