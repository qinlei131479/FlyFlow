package cc.flyflow.upms.service.impl;


import cc.flyflow.upms.entity.UserPost;
import cc.flyflow.upms.mapper.UserPostMapper;
import cc.flyflow.upms.service.ILocalUserPostService;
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
public class LocalUserPostServiceImpl extends ServiceImpl<UserPostMapper, UserPost> implements ILocalUserPostService,
        ITenantClearService<UserPost> {


}
