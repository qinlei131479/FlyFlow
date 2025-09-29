package cc.flyflow.upms.service.impl;


import cc.flyflow.upms.entity.UserLabel;
import cc.flyflow.upms.mapper.UserLabelMapper;
import cc.flyflow.upms.service.ILocalUserLabelService;
import cc.flyflow.upms.service.ITenantClearService;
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
