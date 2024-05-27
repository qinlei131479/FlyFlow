package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.LabelGroup;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.LabelGroupDto;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Set;

/**
 * <p>
 * 角色 服务类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-08
 */
public interface ILabelGroupService extends IService<LabelGroup> {





    /**
     * 创建
     *
     * @param labelGroupDto
     * @return
     */
    R create(LabelGroupDto labelGroupDto);

    /**
     * 修改
     *
     * @param labelGroupDto
     * @return
     */
    R edit(LabelGroupDto labelGroupDto);

    /**
     * 删除
     *
     * @param labelGroupDto
     * @return
     */
    R delete(LabelGroupDto labelGroupDto);



}
