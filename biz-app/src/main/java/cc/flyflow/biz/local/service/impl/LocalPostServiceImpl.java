package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.entity.Post;
import cc.flyflow.biz.entity.UserPost;
import cc.flyflow.biz.local.mapper.PostMapper;
import cc.flyflow.biz.local.service.ILocalPostService;
import cc.flyflow.biz.local.service.ILocalUserPostService;
import cc.flyflow.biz.service.ITenantClearService;
import cc.flyflow.biz.utils.UserUtil;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.PostDto;
import cc.flyflow.common.utils.TenantUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * <p>
 * 角色 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-08
 */
@Service
public class LocalPostServiceImpl extends ServiceImpl<PostMapper, Post> implements ILocalPostService, ITenantClearService {
    @Resource
    private ILocalUserPostService userPostService;




    /**
     * 清理租户数据
     */
    @Override
    public void clearTenant() {
        this.lambdaUpdate().remove();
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
