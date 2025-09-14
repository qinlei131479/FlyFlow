package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.dto.request.external_tenant_config.CreateExternalTenantConfigDto;
import cc.flyflow.biz.dto.request.external_tenant_config.UpdateExternalTenantConfigDto;
import cc.flyflow.biz.dto.response.external_tenant_config.ExternalTenantConfigDetailDto;
import cc.flyflow.biz.dto.response.external_tenant_config.ExternalTenantConfigListDto;
import cc.flyflow.biz.dto.response.external_tenant_config.OtherApproveTenantDto;
import cc.flyflow.biz.entity.ExternalTenantConfig;
import cc.flyflow.biz.entity.Tenant;
import cc.flyflow.biz.local.mapper.ExternalTenantConfigMapper;
import cc.flyflow.biz.local.service.ILocalTenantService;
import cc.flyflow.biz.service.IExternalTenantConfigService;
import cc.flyflow.common.constants.StatusEnum;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

import static cc.flyflow.biz.entity.table.ExternalTenantConfigTableDef.EXTERNAL_TENANT_CONFIG;
import static cc.flyflow.biz.entity.table.TenantTableDef.TENANT;

/**
 * @className: ExternalTenantConfigServiceImpl
 * @author: zhj
 * @date: 2025/6/25 9:24
 * @Version: 1.0
 * @description:
 */
@Service
@Slf4j
public class ExternalTenantConfigServiceImpl extends ServiceImpl<ExternalTenantConfigMapper, ExternalTenantConfig> implements IExternalTenantConfigService {

    @Resource
    private ILocalTenantService localTenantService;

    /**
     * 查询外部任务接收人id
     *
     * @param tenantId       指定的租户id
     * @param targetTenantId
     * @return 人员id
     */
    @Override
    public R<String> getExternalTaskRecipientIdOfEnable(String tenantId, String targetTenantId) {
        //先查询指定租户配置的
        ExternalTenantConfig externalTenantConfig = TenantManager.withoutTenantCondition(() -> {
            return this.queryChain()
                    .eq(ExternalTenantConfig::getTenantId, tenantId)
                    .eq(ExternalTenantConfig::getExternalTenantId, targetTenantId)
                    .eq(ExternalTenantConfig::getStatus, StatusEnum.ENABLE.getValue())
                    .one();
        });
        if (externalTenantConfig == null) {
            return R.fail("未查询到配置的外部租户信息");
        }
        String taskRecipientId = externalTenantConfig.getTaskRecipientId();
        if (StrUtil.isNotBlank(taskRecipientId)) {
            return R.success(taskRecipientId);
        }
        Tenant tenant = TenantManager.withoutTenantCondition(() -> {
            return localTenantService.queryChain().eq(Tenant::getTenantId, tenantId).one();
        });
        if (tenant == null) {
            return R.fail("未查询租户信息");

        }
        String defaultExternalTaskRecipientId = tenant.getDefaultExternalTaskRecipientId();
        return R.success(defaultExternalTaskRecipientId);
    }

    /**
     * 选择其他租户 不包括自己
     *
     * @return
     */
    @Override
    public R<List<OtherApproveTenantDto>> queryOtherApproveTenantList() {
        List<OtherApproveTenantDto> dtoList = TenantManager.withoutTenantCondition(() -> {

            QueryWrapper queryWrapper = QueryWrapper.create().select(EXTERNAL_TENANT_CONFIG.TENANT_ID.as("tenantId"), TENANT.NAME.as("name")).from(EXTERNAL_TENANT_CONFIG.as("etc"))
                    .leftJoin(TENANT.as("t")).on(TENANT.TENANT_ID.eq(EXTERNAL_TENANT_CONFIG.TENANT_ID))
                    .where(EXTERNAL_TENANT_CONFIG.EXTERNAL_TENANT_ID.eq(TenantUtil.get())
                            .and(EXTERNAL_TENANT_CONFIG.STATUS.eq(StatusEnum.ENABLE.getValue()))
                            .and(TENANT.STATUS.eq(StatusEnum.ENABLE.getValue()))
                            .and(TENANT.DEFAULT_EXTERNAL_TASK_RECIPIENT_ID.isNotNull().or(EXTERNAL_TENANT_CONFIG.TASK_RECIPIENT_ID.isNotNull()))
                    );

            return this.listAs(queryWrapper, OtherApproveTenantDto.class);
        });

        return R.success(dtoList);
    }

    /**
     * 保存外部租户配置
     *
     * @param createExternalTenantConfigDto
     * @return
     */
    @Transactional
    @Override
    public R saveConfig(CreateExternalTenantConfigDto createExternalTenantConfigDto) {

        //判斷是否存在了

        boolean exists = this.queryChain().eq(ExternalTenantConfig::getExternalTenantId, createExternalTenantConfigDto.getExternalTenantId()).exists();
        if (exists) {
            return R.fail("当前外部租户数据已配置，不能重复配置");
        }


        ExternalTenantConfig externalTenantConfig = new ExternalTenantConfig();
        externalTenantConfig.setExternalTenantId(createExternalTenantConfigDto.getExternalTenantId());
        externalTenantConfig.setStatus(createExternalTenantConfigDto.getStatus());
        List<NodeUser> nodeUserList = createExternalTenantConfigDto.getTaskRecipientInfo();
        if (CollUtil.isNotEmpty(nodeUserList)) {
            externalTenantConfig.setTaskRecipientId(nodeUserList.get(0).getId());
            externalTenantConfig.setTaskRecipientInfo(JsonUtil.toJSONString(nodeUserList));
        }

        this.save(externalTenantConfig);

        return R.success();
    }

    /**
     * 修改配置
     *
     * @param updateExternalTenantConfigDto
     * @return
     */
    @Override
    public R updateConfig(UpdateExternalTenantConfigDto updateExternalTenantConfigDto) {
        ExternalTenantConfig externalTenantConfig = this.getById(updateExternalTenantConfigDto.getId());
        if (externalTenantConfig == null) {
            return R.fail("数据不存在");
        }
        List<NodeUser> nodeUserList = updateExternalTenantConfigDto.getTaskRecipientInfo();

        this.updateChain()
                .eq(ExternalTenantConfig::getId, updateExternalTenantConfigDto.getId())
                .set(ExternalTenantConfig::getStatus, updateExternalTenantConfigDto.getStatus())
                .set(ExternalTenantConfig::getTaskRecipientInfo, null, CollUtil.isEmpty(nodeUserList))
                .set(ExternalTenantConfig::getTaskRecipientId,CollUtil.isNotEmpty(nodeUserList)? nodeUserList.get(0).getId():null)
                .set(ExternalTenantConfig::getTaskRecipientInfo, JsonUtil.toJSONString(nodeUserList), CollUtil.isNotEmpty(nodeUserList))
                .update();

        return R.success();
    }

    /**
     * 删除配置
     *
     * @param id
     * @return
     */
    @Override
    public R deleteConfig(String id) {
        this.removeById(id);
        return R.success();
    }

    /**
     * 查询所有的配置列表
     *
     * @return
     */
    @Override
    public R<List<ExternalTenantConfigListDto>> queryAllList() {

        List<ExternalTenantConfigListDto> dtoList = new ArrayList<>();

        List<ExternalTenantConfig> list = this.queryChain().list();
        for (ExternalTenantConfig externalTenantConfig : list) {
            String externalTenantId = externalTenantConfig.getExternalTenantId();
            Tenant tenant = TenantManager.withoutTenantCondition(() -> {
                return localTenantService.queryChain().eq(Tenant::getTenantId, externalTenantId).one();
            });

            String taskRecipientInfo = externalTenantConfig.getTaskRecipientInfo();

            ExternalTenantConfigListDto externalTenantConfigListDto = new ExternalTenantConfigListDto();
            externalTenantConfigListDto.setId(externalTenantConfig.getId());
            externalTenantConfigListDto.setExternalTenantName(tenant.getName());
            externalTenantConfigListDto.setStatus(externalTenantConfig.getStatus());
            if (StrUtil.isNotBlank(taskRecipientInfo)) {
                List<NodeUser> nodeUserList = JsonUtil.parseArray(taskRecipientInfo, NodeUser.class);
                if (CollUtil.isNotEmpty(nodeUserList)) {
                    externalTenantConfigListDto.setTaskRecipientName(nodeUserList.get(0).getName());
                }
            }
            dtoList.add(externalTenantConfigListDto);
        }
        return R.success(dtoList);
    }

    /**
     * 查詢外部對接配置詳細信息
     *
     * @param id
     * @return
     */
    @Override
    public R<ExternalTenantConfigDetailDto> getDetail(String id) {
        ExternalTenantConfig externalTenantConfig = this.getById(id);

        ExternalTenantConfigDetailDto externalTenantConfigDetailDto = new ExternalTenantConfigDetailDto();
        externalTenantConfigDetailDto.setId(externalTenantConfig.getId());
        externalTenantConfigDetailDto.setExternalTenantId(externalTenantConfig.getExternalTenantId());
        externalTenantConfigDetailDto.setStatus(externalTenantConfig.getStatus());

        String taskRecipientInfo = externalTenantConfig.getTaskRecipientInfo();

        externalTenantConfigDetailDto.setTaskRecipientInfo(JsonUtil.parseArray(taskRecipientInfo, NodeUser.class));

        return R.success(externalTenantConfigDetailDto);
    }
}
