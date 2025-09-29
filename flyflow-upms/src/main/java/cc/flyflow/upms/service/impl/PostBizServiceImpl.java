package cc.flyflow.upms.service.impl;

import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.PostDto;
import cc.flyflow.upms.service.IPostBizService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 岗位 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-08
 */
@Service
public class PostBizServiceImpl implements IPostBizService {


    /**
     * 查询所有角色
     *
     * @return
     */
    @Override
    public R<List<PostDto>> queryAll() {
        List<PostDto> postDtoList = ApiStrategyFactory.getStrategy().loadAllPost();
        return R.success(postDtoList);
    }


}
