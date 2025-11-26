package cc.flyflow.inner.api.api.contract;

import cc.flyflow.inner.api.dto.request.core.SignContractFinishedParam;
import cc.flyflow.outer.api.dto.R;

/**
 * @className: ContractApi
 * @author: xiaoge
 * @date: 2025/9/24 15:58
 * @Version: 1.0
 * @description:
 */
public interface ContractApi {

    /**
     * 合同签署完成事件通知
     *
     * @param param
     * @return
     */
    R<Object> signContractFinishedEvent(SignContractFinishedParam param);
}
