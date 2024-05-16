package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.Post;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.PostDto;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Set;

/**
 * <p>
 * 角色 服务类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-08
 */
public interface IPostService extends IService<Post> {

    /**
     * 根据用户id获取角色key集合
     * @param userId
     * @return
     */
    R<Set<String>> queryPostKeyByUserId(String userId);





    /**
     * 创建
     *
     * @param postDto
     * @return
     */
    R create(PostDto postDto);

    /**
     * 修改
     *
     * @param postDto
     * @return
     */
    R edit(PostDto postDto);

    /**
     * 删除
     *
     * @param postDto
     * @return
     */
    R delete(PostDto postDto);



}
