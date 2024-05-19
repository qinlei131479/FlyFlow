package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.Post;
import cc.flyflow.biz.entity.UserPost;
import cc.flyflow.biz.mapper.PostMapper;
import cc.flyflow.biz.service.IPostService;
import cc.flyflow.biz.service.IUserPostService;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.PostDto;
import cc.flyflow.common.utils.TenantUtil;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 角色 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-08
 */
@Service
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements IPostService {
    @Resource
    private IUserPostService userPostService;


    /**
     * 根据用户id获取角色key集合
     *
     * @param userId
     * @return
     */
    @Override
    public R<Set<String>> queryPostKeyByUserId(String userId) {
        List<UserPost> userPostList = userPostService.queryListByUserId(userId).getData();
        if (CollUtil.isEmpty(userPostList)) {
            return R.success(CollUtil.newHashSet());
        }
        Set<String> roleIdSet = userPostList.stream().map(UserPost::getPostId).collect(Collectors.toSet());

        return R.success(roleIdSet);

    }







    /**
     * 创建岗位
     *
     * @param postDto
     * @return
     */
    @Transactional
    @Override
    public R create(PostDto postDto) {
        String key = postDto.getId();
        Long count = this.lambdaQuery().eq(Post::getKey, key).count();
        if (count > 0) {
            return R.fail("岗位编码已存在");
        }
        String name = postDto.getName();
        count = this.lambdaQuery().eq(Post::getName, name).count();
        if (count > 0) {
            return R.fail("岗位名字已存在");
        }
        Post post = new Post();
        post.setName(name);
        post.setKey(key);
        post.setStatus(postDto.getStatus());
        post.setUserId(Long.valueOf(StpUtil.getLoginIdAsString()));
        this.save(post);
        return R.success();
    }

    /**
     * 修改岗位
     *
     * @param postDto
     * @return
     */
    @Override
    public R edit(PostDto postDto) {
        String tenantId = TenantUtil.get();
        String key = postDto.getId();
        Long count = this.lambdaQuery()
                .eq(Post::getKey, key)
                .count();
        if (count == 0) {
            return R.fail("岗位不存在");
        }
        String name = postDto.getName();
        count = this.lambdaQuery().ne(Post::getKey, key)
                .eq(Post::getName, name)
                .count();
        if (count > 0) {
            return R.fail("岗位名字已存在");
        }

        this.lambdaUpdate()
                .set(Post::getName, postDto.getName())
                .set(Post::getStatus, postDto.getStatus())
                .set(Post::getUserId, StpUtil.getLoginIdAsLong())
                .eq(Post::getKey, key)
                .update(new Post());

        return R.success();
    }

    /**
     * 删除岗位
     *
     * @param postDto
     * @return
     */
    @Transactional
    @Override
    public R delete(PostDto postDto) {
        this.lambdaUpdate().eq(Post::getKey, postDto.getId()).remove();
        LambdaQueryWrapper<UserPost> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserPost::getPostId, postDto.getId());
        userPostService.remove(queryWrapper);
        return R.success();
    }


}
