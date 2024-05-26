package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.UserPost;
import cc.flyflow.biz.mapper.UserPostMapper;
import cc.flyflow.biz.service.IUserPostService;
import cc.flyflow.common.dto.R;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 用户-岗位 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-08
 */
@Service
public class UserPostServiceImpl extends ServiceImpl<UserPostMapper, UserPost> implements IUserPostService {

    /**
     * 根据用户id获取岗位key
     *
     * @param userId
     * @return
     */
    @Override
    public R<List<UserPost>> queryListByUserId(String userId) {
        List<UserPost> userRoleList = this.lambdaQuery().eq(UserPost::getUserId, userId).list();
        return R.success(userRoleList);
    }
}
