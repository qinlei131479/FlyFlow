package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.entity.UserLabel;
import cc.flyflow.biz.service.ILabelGroupBizService;
import cc.flyflow.biz.service.IUserLabelService;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.third.LabelGroupDto;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 标签组 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-08
 */
@Service
public class LabelGroupBizServiceImpl implements ILabelGroupBizService {
    @Resource
    private IUserLabelService userLabelService;



    /**
     * 查询所有角色
     *
     * @return
     */
    @Override
    public R queryAll() {
        List<LabelGroupDto> labelGroupDtoList = ApiStrategyFactory.getStrategy().loadAllLabelGroup();
        return R.success(labelGroupDtoList);
    }



    /**
     * 保存角色用户
     *
     * @param nodeUserDtoList
     * @param id
     * @return
     */
    @Transactional
    @Override
    public R saveUserList(List<NodeUser> nodeUserDtoList, String id) {
        LambdaQueryWrapper<UserLabel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserLabel::getLabelKey, id);
        userLabelService.remove(queryWrapper);

        for (NodeUser nodeUserDto : nodeUserDtoList) {
            UserLabel userPost = new UserLabel();

            userPost.setUserId(nodeUserDto.getId());
            userPost.setLabelKey(id);
            userLabelService.save(userPost);

        }

        return R.success();
    }
}
