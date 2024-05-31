package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.service.ILabelGroupBizService;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.LabelGroupDto;
import org.springframework.stereotype.Service;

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




}
