package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.entity.UserPost;
import cc.flyflow.biz.local.mapper.UserPostMapper;
import cc.flyflow.biz.local.service.ILocalUserPostService;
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
public class LocalUserPostServiceImpl extends ServiceImpl<UserPostMapper, UserPost> implements ILocalUserPostService,
        ITenantClearService<UserPost> {


}
