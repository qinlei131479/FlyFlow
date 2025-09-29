package cc.flyflow.upms.service;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.dto.request.UserFieldParamVO;
import cc.flyflow.upms.entity.UserField;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * <p>
 * 用户字段 服务类
 * </p>
 *
 * @author xiaoge
 * @since 2023-05-17
 */
public interface ILocalUserFieldService extends IService<UserField> {
    /**
     * 保存变量
     *
     * @param userFieldParamVOList
     * @return
     */
    R<Object> save(List<UserFieldParamVO> userFieldParamVOList);

    /**
     * 查询用户属性字段
     *
     * @return
     */
    R<List<UserField>> queryAll();

}
