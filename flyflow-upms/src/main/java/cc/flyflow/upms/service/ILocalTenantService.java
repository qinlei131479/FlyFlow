package cc.flyflow.upms.service;

import cc.flyflow.outer.api.dto.PageQueryDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import cc.flyflow.outer.api.dto.third.TenantDto;
import cc.flyflow.upms.dto.request.tenant.CreateTenantParam;
import cc.flyflow.upms.dto.request.tenant.EditTenantParam;
import cc.flyflow.upms.dto.response.OtherTenantDto;
import cc.flyflow.upms.entity.Tenant;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * 租户管理
 *
 * @author Vincent
 * @since 2023-06-10
 */
public interface ILocalTenantService extends IService<Tenant> {

    /**
     * 查询租户列表
     *
     * @param pageQueryDto
     * @return
     */
    PageResultDto<TenantDto> queryTenantList(PageQueryDto pageQueryDto);

    /**
     * 创建租户
     *
     * @param tenantDto
     * @return
     */
    R<Object> create(CreateTenantParam tenantDto);

    /**
     * 修改租户
     *
     * @param tenantDto
     * @return
     */
    R<Object> edit(EditTenantParam tenantDto);

    /**
     * 查询所有的租户id
     *
     * @return
     */
    R<List<String>> queryAllTenantIdList();

    /**
     * 获取租户的菜单ID集合
     *
     * @return 菜单ID集合(包括按钮权限ID)
     */
    R<List<String>> getTenantMenuIds(String tenantId);

    /**
     * 报错租户默认的外部任务对接人信息
     *
     * @param nodeUserList
     * @return
     */
    R<Object> saveDefaultExternalTaskRecipientInfo(List<NodeUser> nodeUserList);

    /**
     * 查询默认的外部对接人信息
     *
     * @return
     */
    R<List<NodeUser>> queryDefaultExternalTaskRecipientInfo();

    /**
     * 选择其他租户 不包括自己
     *
     * @return
     */
    R<List<OtherTenantDto>> queryOtherTenantList();
}
