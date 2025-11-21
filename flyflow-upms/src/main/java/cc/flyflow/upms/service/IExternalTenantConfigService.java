package cc.flyflow.upms.service;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.dto.request.externaltenant.CreateExternalTenantConfigParam;
import cc.flyflow.upms.dto.request.externaltenant.UpdateExternalTenantConfigParam;
import cc.flyflow.upms.dto.response.externaltenant.ExternalTenantConfigDetailDto;
import cc.flyflow.upms.dto.response.externaltenant.ExternalTenantConfigListDto;
import cc.flyflow.upms.dto.response.externaltenant.OtherApproveTenantDto;
import cc.flyflow.upms.entity.ExternalTenantConfig;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * @className: IExternalTenantConfigService
 * @author: xiaoge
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
     *
     * @return
     */
    R<List<OtherApproveTenantDto>> queryOtherApproveTenantList();

    /**
     * 保存外部租户配置
     *
     * @param createExternalTenantConfigParam
     * @return
     */
    R<Object> saveConfig(CreateExternalTenantConfigParam createExternalTenantConfigParam);

    /**
     * 修改配置
     *
     * @param updateExternalTenantConfigDto
     * @return
     */
    R<Object> updateConfig(UpdateExternalTenantConfigParam updateExternalTenantConfigDto);

    /**
     * 删除配置
     *
     * @param id
     * @return
     */
    R<Object> deleteConfig(String id);

    /**
     * 查询所有的配置列表
     *
     * @return
     */
    R<List<ExternalTenantConfigListDto>> queryAllList();

    /**
     * 查詢外部對接配置詳細信息
     *
     * @param id
     * @return
     */
    R<ExternalTenantConfigDetailDto> getDetail(String id);
}
