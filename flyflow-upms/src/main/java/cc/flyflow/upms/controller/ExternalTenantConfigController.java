package cc.flyflow.upms.controller;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.dto.request.externaltenant.CreateExternalTenantConfigParam;
import cc.flyflow.upms.dto.request.externaltenant.UpdateExternalTenantConfigParam;
import cc.flyflow.upms.dto.response.externaltenant.ExternalTenantConfigDetailDto;
import cc.flyflow.upms.dto.response.externaltenant.ExternalTenantConfigListDto;
import cc.flyflow.upms.dto.response.externaltenant.OtherApproveTenantDto;
import cc.flyflow.upms.service.IExternalTenantConfigService;
import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 租户管理控制器
 */

@RestController
@RequestMapping(value = {"external_tenant_config"})
public class ExternalTenantConfigController {

    @Resource
    private IExternalTenantConfigService externalTenantConfigService;


    /**
     * 查询其他支持本租户给发送任务的租户列表
     *
     * @return
     */
    @GetMapping("queryOtherApproveTenantList")
    public R<List<OtherApproveTenantDto>> queryOtherApproveTenantList() {
        return externalTenantConfigService.queryOtherApproveTenantList();
    }

    /**
     * 保存外部租户配置
     *
     * @param createExternalTenantConfigParam
     * @return
     */
    @SaCheckPermission({"sys:external_tenant_config:save_task_recipient"})
    @PostMapping("save")
    public R<Object> saveConfig(@RequestBody CreateExternalTenantConfigParam createExternalTenantConfigParam) {
        return externalTenantConfigService.saveConfig(createExternalTenantConfigParam);
    }

    /**
     * 修改外部租户配置
     *
     * @param updateExternalTenantConfigDto
     * @return
     */
    @SaCheckPermission({"sys:external_tenant_config:update_task_recipient"})
    @PutMapping("update")
    public R<Object> updateConfig(@RequestBody UpdateExternalTenantConfigParam updateExternalTenantConfigDto) {
        return externalTenantConfigService.updateConfig(updateExternalTenantConfigDto);
    }

    /**
     * 查询所有的配置列表
     *
     * @return
     */
    @GetMapping("queryAllList")
    public R<List<ExternalTenantConfigListDto>> queryAllList() {
        return externalTenantConfigService.queryAllList();
    }

    /**
     * 删除配置
     *
     * @param id
     * @return
     */
    @SaCheckPermission({"sys:external_tenant_config:delete_task_recipient"})
    @DeleteMapping("delete/{id}")
    public R<Object> deleteConfig(@PathVariable("id") String id) {
        return externalTenantConfigService.deleteConfig(id);
    }

    /**
     * 查詢外部對接配置詳細信息
     *
     * @param id
     * @return
     */
    @GetMapping("detail")
    public R<ExternalTenantConfigDetailDto> getDetail(String id) {
        return externalTenantConfigService.getDetail(id);
    }
}
