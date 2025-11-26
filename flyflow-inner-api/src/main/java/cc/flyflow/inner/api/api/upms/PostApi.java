package cc.flyflow.inner.api.api.upms;

import cc.flyflow.outer.api.dto.third.PostDto;

import java.util.List;

/**
 * @className: PostApi
 * @author: xiaoge
 * @date: 2025/9/28 16:21
 * @Version: 1.0
 * @description:
 */
public interface PostApi {

    /**
     * 获取所有的岗位
     *
     * @return
     */
    List<PostDto> loadAllPost();
}
