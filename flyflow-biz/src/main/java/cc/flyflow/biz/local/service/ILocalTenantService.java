package cc.flyflow.biz.local.service;

import cc.flyflow.biz.dto.response.tenant.OtherTenantDto;
import cc.flyflow.biz.entity.Tenant;
import cc.flyflow.common.dto.PageQueryDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.TenantDto;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.third.PageResultDto;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * 租户管理
 * @author Vincent
 * @since 2023-06-10
 */
public interface ILocalTenantService extends IService<Tenant> {

    /**
     * 查询租户列表
     * @param pageQueryDto
     * @return
     */
    PageResultDto<cc.flyflow.common.dto.third.TenantDto> queryTenantList(PageQueryDto pageQueryDto);

    /**
     * 创建租户
     * @param tenantDto
     * @return
     */
    R save(TenantDto tenantDto);

    /**
     * 修改租户
     * @param tenantDto
     * @return
     */
    R edit(TenantDto tenantDto);

    /**
     * 查询所有的租户id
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
     * @param nodeUserList
     * @return
     */
    R saveDefaultExternalTaskRecipientInfo(List<NodeUser> nodeUserList);

    /**
     * 查询默认的外部对接人信息
     * @return
     */
    R<List<NodeUser>> queryDefaultExternalTaskRecipientInfo();

    /**
     * 选择其他租户 不包括自己
     * @return
     */
    R<List<OtherTenantDto>> queryOtherTenantList();
}
