package cc.flyflow.biz.service;

import cc.flyflow.biz.dto.request.external_tenant_config.CreateExternalTenantConfigDto;
import cc.flyflow.biz.dto.request.external_tenant_config.UpdateExternalTenantConfigDto;
import cc.flyflow.biz.dto.response.external_tenant_config.ExternalTenantConfigDetailDto;
import cc.flyflow.biz.dto.response.external_tenant_config.ExternalTenantConfigListDto;
import cc.flyflow.biz.dto.response.external_tenant_config.OtherApproveTenantDto;
import cc.flyflow.biz.entity.ExternalTenantConfig;
import cc.flyflow.common.dto.R;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * @className: IExternalTenantConfigService
 * @author: zhj
 * @date: 2025/6/25 9:24
 * @Version: 1.0
 * @description:
 */
public interface IExternalTenantConfigService extends IService<ExternalTenantConfig> {
    /**
     * 查询外部任务接收人id
     *
     * @param tenantId       指定的租户id
     * @param targetTenantId
     * @return 人员id
     */
    R<String> getExternalTaskRecipientIdOfEnable(String tenantId, String targetTenantId);

    /**
     * 选择其他租户 不包括自己
     * @return
     */
    R<List<OtherApproveTenantDto>> queryOtherApproveTenantList();

    /**
     * 保存外部租户配置
     * @param createExternalTenantConfigDto
     * @return
     */
    R saveConfig(CreateExternalTenantConfigDto createExternalTenantConfigDto);

    /**
     * 修改配置
     * @param updateExternalTenantConfigDto
     * @return
     */
    R updateConfig(UpdateExternalTenantConfigDto updateExternalTenantConfigDto);

    /**
     * 删除配置
     * @param id
     * @return
     */
    R deleteConfig(String id);
    /**
     * 查询所有的配置列表
     * @return
     */
    R<List<ExternalTenantConfigListDto>> queryAllList();

    /**
     * 查詢外部對接配置詳細信息
     * @param id
     * @return
     */
    R<ExternalTenantConfigDetailDto> getDetail(String id);
}
