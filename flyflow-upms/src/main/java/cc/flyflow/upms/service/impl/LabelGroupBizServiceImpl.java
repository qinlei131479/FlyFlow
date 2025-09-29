package cc.flyflow.upms.service.impl;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.LabelGroupDto;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.upms.service.ILabelGroupBizService;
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
    public R<List<LabelGroupDto>> queryAll() {
        List<LabelGroupDto> labelGroupDtoList = ApiStrategyFactory.getStrategy().loadAllLabelGroup();
        return R.success(labelGroupDtoList);
    }


}
