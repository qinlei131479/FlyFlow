package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.local.service.ILocalUserPostService;
import cc.flyflow.biz.service.IPostBizService;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.PostDto;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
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
    @Resource
    private ILocalUserPostService userPostService;



    /**
     * 查询所有角色
     *
     * @return
     */
    @Override
    public R queryAll() {
        List<PostDto> postDtoList = ApiStrategyFactory.getStrategy().loadAllPost();
        return R.success(postDtoList);
    }




}
