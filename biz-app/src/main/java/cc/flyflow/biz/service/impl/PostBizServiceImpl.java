package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.entity.UserPost;
import cc.flyflow.biz.service.IPostBizService;
import cc.flyflow.biz.service.IUserPostService;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.third.PostDto;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 岗位 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-08
 */
@Service
public class PostBizServiceImpl implements IPostBizService {
    @Resource
    private IUserPostService userPostService;



    /**
     * 查询所有角色
     *
     * @return
     */
    @Override
    public R queryAll() {
        List<PostDto> postDtoList = ApiStrategyFactory.getStrategy().loadAllPost();
        return R.success(postDtoList);
    }



    /**
     * 保存角色用户
     *
     * @param nodeUserDtoList
     * @param id
     * @return
     */
    @Transactional
    @Override
    public R saveUserList(List<NodeUser> nodeUserDtoList, String id) {
        LambdaQueryWrapper<UserPost> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserPost::getPostId, id);
        userPostService.remove(queryWrapper);

        for (NodeUser nodeUserDto : nodeUserDtoList) {
            UserPost userPost = new UserPost();

            userPost.setUserId(nodeUserDto.getId());
            userPost.setPostId(id);
            userPostService.save(userPost);

        }

        return R.success();
    }
}
