package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.UserPost;
import cc.flyflow.common.dto.R;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 用户-岗位 服务类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-08
 */
public interface IUserPostService extends IService<UserPost> {
    /**
     * 根据用户id获取岗位key
     *
     * @param userId
     * @return
     */
    R<List<UserPost>> queryListByUserId(String userId);

}
