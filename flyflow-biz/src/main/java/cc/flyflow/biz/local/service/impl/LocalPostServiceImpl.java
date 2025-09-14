package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.entity.Post;
import cc.flyflow.biz.entity.UserPost;
import cc.flyflow.biz.local.mapper.PostMapper;
import cc.flyflow.biz.local.service.ILocalPostService;
import cc.flyflow.biz.local.service.ILocalUserPostService;
import cc.flyflow.biz.service.ITenantClearService;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.PostDto;
import cc.flyflow.common.utils.TenantUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;

/**
 * <p>
 * 角色 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-08
 */
@Service
public class LocalPostServiceImpl extends ServiceImpl<PostMapper, Post> implements ILocalPostService,
        ITenantClearService<Post> {
    @Resource
    private ILocalUserPostService userPostService;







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
        Long count = this.count(QueryWrapper.create().eq(Post::getKey, key));
        if (count > 0) {
            return R.fail("岗位编码已存在");
        }
        String name = postDto.getName();
        count = this.count(QueryWrapper.create().eq(Post::getName, name));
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
        Long count = this
                .count(QueryWrapper.create() .eq(Post::getKey, key));
        if (count == 0) {
            return R.fail("岗位不存在");
        }
        String name = postDto.getName();
        count = this
                .count(QueryWrapper.create().ne(Post::getKey, key)
                        .eq(Post::getName, name));
        if (count > 0) {
            return R.fail("岗位名字已存在");
        }

        this.updateChain()
                .set(Post::getName, postDto.getName())
                .set(Post::getStatus, postDto.getStatus())
                .eq(Post::getKey, key)
                .update();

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
        this.remove(QueryWrapper.create().eq(Post::getKey, postDto.getId()));
        userPostService.remove(QueryWrapper.create().eq(UserPost::getPostId, postDto.getId()));
        return R.success();
    }


}
