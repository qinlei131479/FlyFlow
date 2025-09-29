package cc.flyflow.biz.innerapi;

import cc.flyflow.biz.service.IParamDataService;
import cc.flyflow.inner.api.api.biz.ParamDataApi;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.flow.node.Node;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * @className: ParamDataApiImpl
 * @author: zhj
 * @date: 2025/9/25 21:58
 * @Version: 1.0
 * @description:
 */
@Component
public class ParamDataApiImpl implements ParamDataApi {

    @Resource
    private IParamDataService paramDataService;

    /**
     * 获取节点数据
     *
     * @param paramGroupKey
     * @param paramKey
     * @return
     */
    @Override
    public R<Node> getNode(String paramGroupKey, String paramKey) {
        return paramDataService.getNode(paramGroupKey, paramKey);
    }
}
