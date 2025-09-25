package cc.flyflow.inner.api.api.biz;

import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.Node;

/**
 * @className: ParamDataApi
 * @author: zhj
 * @date: 2025/9/25 21:56
 * @Version: 1.0
 * @description:
 */
public interface ParamDataApi {

    /**
     * 获取节点数据
     * @param paramGroupKey
     * @param paramKey
     * @return
     */
    R<Node> getNode(String paramGroupKey, String paramKey);


}
