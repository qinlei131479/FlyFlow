package cc.flyflow.biz.local.service;

import com.baomidou.mybatisplus.extension.service.IService;
import cc.flyflow.biz.entity.UserField;
import cc.flyflow.biz.vo.UserFieldParamVO;
import cc.flyflow.common.dto.R;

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
     R save(List<UserFieldParamVO> userFieldParamVOList);

    /**
     * 查询用户属性字段
     *
     * @return
     */
     R queryAll();

}
