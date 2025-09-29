package cc.flyflow.upms.service;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.dto.request.labelgroup.CreateLabelGroupParam;
import cc.flyflow.upms.dto.request.labelgroup.DelLabelGroupParam;
import cc.flyflow.upms.dto.request.labelgroup.EditLabelGroupParam;
import cc.flyflow.upms.entity.LabelGroup;
import com.mybatisflex.core.service.IService;

/**
 * <p>
 * 角色 服务类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-08
 */
public interface ILocalLabelGroupService extends IService<LabelGroup> {


    /**
     * 创建
     *
     * @param labelGroupDto
     * @return
     */
    R<Object> create(CreateLabelGroupParam labelGroupDto);

    /**
     * 修改
     *
     * @param labelGroupDto
     * @return
     */
    R<Object> edit(EditLabelGroupParam labelGroupDto);

    /**
     * 删除
     *
     * @param labelGroupDto
     * @return
     */
    R<Object> delete(DelLabelGroupParam labelGroupDto);


}
