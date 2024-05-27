package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.UserLabel;
import cc.flyflow.biz.mapper.UserLabelMapper;
import cc.flyflow.biz.service.IUserLabelService;
import cc.flyflow.common.dto.R;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户-岗位 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-08
 */
@Service
public class UserLabelServiceImpl extends ServiceImpl<UserLabelMapper, UserLabel> implements IUserLabelService {

    /**
     * 根据用户id获取岗位key
     *
     * @param userId
     * @return
     */
    @Override
    public R<List<UserLabel>> queryListByUserId(String userId) {
        List<UserLabel> userLabelList = this.lambdaQuery().eq(UserLabel::getUserId, userId).list();
        return R.success(userLabelList);
    }

    /**
     * 根据用户id获取角色key集合
     *
     * @param userId
     * @return
     */
    @Override
    public R<Set<String>> queryKeyByUserId(String userId) {
        List<UserLabel> userLabelList = this.queryListByUserId(userId).getData();
        if (CollUtil.isEmpty(userLabelList)) {
            return R.success(CollUtil.newHashSet());
        }
        Set<String> keySet = userLabelList.stream().map(UserLabel::getLabelKey).collect(Collectors.toSet());

        return R.success(keySet);
    }
}
