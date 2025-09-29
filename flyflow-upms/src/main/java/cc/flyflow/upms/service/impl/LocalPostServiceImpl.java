package cc.flyflow.upms.service.impl;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.dto.request.post.CreatePostParam;
import cc.flyflow.upms.dto.request.post.DelPostParam;
import cc.flyflow.upms.dto.request.post.EditPostParam;
import cc.flyflow.upms.entity.Post;
import cc.flyflow.upms.entity.UserPost;
import cc.flyflow.upms.mapper.PostMapper;
import cc.flyflow.upms.service.ILocalPostService;
import cc.flyflow.upms.service.ILocalUserPostService;
import cc.flyflow.upms.service.ITenantClearService;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    public R<Object> create(CreatePostParam postDto) {
        String key = postDto.getKey();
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
    public R<Object> edit(EditPostParam postDto) {
        String key = postDto.getKey();
        Long count = this
                .count(QueryWrapper.create().eq(Post::getKey, key));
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
    public R<Object> delete(DelPostParam postDto) {
        this.remove(QueryWrapper.create().eq(Post::getKey, postDto.getKey()));
        userPostService.remove(QueryWrapper.create().eq(UserPost::getPostId, postDto.getKey()));
        return R.success();
    }


}
