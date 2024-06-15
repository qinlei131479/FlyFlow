package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.entity.Label;
import cc.flyflow.biz.local.mapper.LabelMapper;
import cc.flyflow.biz.local.service.ILocalLabelService;
import cc.flyflow.biz.service.ITenantClearService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 角色 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-08
 */
@Service
public class LocalLabelServiceImpl extends ServiceImpl<LabelMapper, Label> implements ILocalLabelService , ITenantClearService {

    /**
     * 清理租户数据
     */
    @Override
    public void clearTenant() {
        this.lambdaUpdate().remove();
    }

}
