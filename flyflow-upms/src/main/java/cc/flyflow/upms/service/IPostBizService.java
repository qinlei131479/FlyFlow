package cc.flyflow.upms.service;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.PostDto;

import java.util.List;

/**
 * <p>
 * 岗位 服务类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-08
 */
public interface IPostBizService {


    /**
     * 查询所有
     *
     * @return
     */
    R<List<PostDto>> queryAll();


}
