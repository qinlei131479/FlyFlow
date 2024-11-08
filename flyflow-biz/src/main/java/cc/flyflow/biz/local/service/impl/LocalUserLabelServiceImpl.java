package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.entity.UserLabel;
import cc.flyflow.biz.local.mapper.UserLabelMapper;
import cc.flyflow.biz.local.service.ILocalUserLabelService;
import cc.flyflow.biz.service.ITenantClearService;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 用户-岗位 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-08
 */
@Service
public class LocalUserLabelServiceImpl extends ServiceImpl<UserLabelMapper, UserLabel> implements ILocalUserLabelService, ITenantClearService<UserLabel> {


}
