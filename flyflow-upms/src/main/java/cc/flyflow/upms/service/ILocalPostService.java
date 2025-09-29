package cc.flyflow.upms.service;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.dto.request.post.CreatePostParam;
import cc.flyflow.upms.dto.request.post.DelPostParam;
import cc.flyflow.upms.dto.request.post.EditPostParam;
import cc.flyflow.upms.entity.Post;
import com.mybatisflex.core.service.IService;

/**
 * <p>
 * 角色 服务类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-08
 */
public interface ILocalPostService extends IService<Post> {


    /**
     * 创建
     *
     * @param postDto
     * @return
     */
    R<Object> create(CreatePostParam postDto);

    /**
     * 修改
     *
     * @param postDto
     * @return
     */
    R<Object> edit(EditPostParam postDto);

    /**
     * 删除
     *
     * @param postDto
     * @return
     */
    R<Object> delete(DelPostParam postDto);


}
