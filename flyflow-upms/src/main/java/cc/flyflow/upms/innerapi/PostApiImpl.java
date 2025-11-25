package cc.flyflow.upms.innerapi;

import cc.flyflow.inner.api.api.upms.PostApi;
import cc.flyflow.outer.api.dto.third.PostDto;
import cc.flyflow.upms.entity.Post;
import cc.flyflow.upms.service.ILocalPostService;
import cn.hutool.extra.spring.SpringUtil;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @className: PostApiImpl
 * @author: xiaoge
 * @date: 2025/9/28 16:22
 * @Version: 1.0
 * @description:
 */
@Component
public class PostApiImpl implements PostApi {
    /**
     * 获取所有的岗位
     *
     * @return
     */
    @Override
    public List<PostDto> loadAllPost() {
        ILocalPostService localPostService = SpringUtil.getBean(ILocalPostService.class);

        List<Post> postList = localPostService.list();


        List<PostDto> postDtoList = new ArrayList<>();
        for (Post post : postList) {
            PostDto roleDto = PostDto.builder().id(post.getKey())
                    .name(post.getName())
                    .status(post.getStatus())
                    .build();
            postDtoList.add(roleDto);

        }

        return postDtoList;
    }
}
