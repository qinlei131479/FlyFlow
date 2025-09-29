package cc.flyflow.upms.service.impl;

import cc.flyflow.upms.entity.Label;
import cc.flyflow.upms.mapper.LabelMapper;
import cc.flyflow.upms.service.ILocalLabelService;
import cc.flyflow.upms.service.ITenantClearService;
import com.mybatisflex.spring.service.impl.ServiceImpl;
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
public class LocalLabelServiceImpl extends ServiceImpl<LabelMapper, Label> implements ILocalLabelService,
        ITenantClearService<Label> {


}
