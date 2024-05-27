package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.UserLabel;
import cc.flyflow.common.dto.R;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 用户-岗位 服务类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-08
 */
public interface IUserLabelService extends IService<UserLabel> {
    /**
     * 根据用户id获取岗位key
     *
     * @param userId
     * @return
     */
    R<List<UserLabel>> queryListByUserId(String userId);

    /**
     * 根据用户id获取角色key集合
     * @param userId
     * @return
     */
    R<Set<String>> queryKeyByUserId(String userId);


}
