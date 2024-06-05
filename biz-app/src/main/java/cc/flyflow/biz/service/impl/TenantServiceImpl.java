package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.entity.Tenant;
import cc.flyflow.biz.local.service.ILocalDeptService;
import cc.flyflow.biz.local.service.ILocalRoleService;
import cc.flyflow.biz.local.service.ILocalUserService;
import cc.flyflow.biz.mapper.TenantMapper;
import cc.flyflow.biz.service.IMenuTemplateService;
import cc.flyflow.biz.service.ITenantService;
import cc.flyflow.biz.vo.DeptVO;
import cc.flyflow.biz.vo.UserBizVO;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.StatusEnum;
import cc.flyflow.common.dto.PageDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.TenantDto;
import cc.flyflow.common.dto.third.PageResultDto;
import cc.flyflow.common.dto.third.RoleDto;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-11-02 09:54
 */
@Slf4j
@Service
public class TenantServiceImpl extends ServiceImpl<TenantMapper, Tenant> implements ITenantService {


    @Resource
    private ILocalDeptService deptService;

    @Resource
    private ILocalRoleService roleService;


    @Resource
    private IMenuTemplateService menuTemplateService;

    /**
     * 查询列表
     *
     * @param pageDto
     * @return
     */
    @Override
    public R<PageResultDto<TenantDto>> queryList(PageDto pageDto) {
        Page<Tenant> page = this.lambdaQuery()

                .orderByDesc(Tenant::getCreateTime)
                .page(new Page<>(pageDto.getPageNum(), pageDto.getPageSize()));
        List<Tenant> records = page.getRecords();


        List<TenantDto> tenantDtoList = new ArrayList<>();
        if (CollUtil.isNotEmpty(records)) {

            records.forEach(item -> {
                TenantDto tenantDto = BeanUtil.copyProperties(item, TenantDto.class);
                tenantDtoList.add(tenantDto);
            });
        }
        PageResultDto<TenantDto> pageResultDto = new PageResultDto<>(page.getTotal(), tenantDtoList);
        return R.success(pageResultDto);
    }

    /**
     * 将所有的最新菜单同步到所有的租户
     *
     * @return
     */
    @Transactional
    @Override
    public R syncMenuToAllTenant() {

        List<Tenant> list = this.lambdaQuery().list();
        for (Tenant tenant : list) {
            menuTemplateService.copyNewTenantMenu(FlyFlowConstant.Organization.ROOT_ROLE,tenant.getTenantId());
        }


        return R.success();
    }
    /**
     * 创建租户
     *
     * @param tenantDto
     * @return
     */
    @Transactional
    @Override
    public R save(TenantDto tenantDto) {
        String tenantId = IdUtil.fastSimpleUUID();

        //创建部门
        DeptVO deptVO = new DeptVO();
        deptVO.setName(tenantDto.getName());
        deptVO.setParentId(Long.valueOf(ApiStrategyFactory.getStrategy().getDeptRootId()));
        deptVO.setStatus(StatusEnum.ENABLE.getValue());
        deptVO.setTenantId(tenantId);
        deptService.create(deptVO);
        //创建角色

        RoleDto roleDto = new RoleDto();
        roleDto.setId(FlyFlowConstant.Organization.ROOT_ROLE);
        roleDto.setName("超级管理员");
        roleDto.setStatus(StatusEnum.ENABLE.getValue());
        roleDto.setTenantId(tenantId);
        roleService.create(roleDto);


        //创建用户
        UserBizVO entity = new UserBizVO();

        entity.setDeptIdList(CollUtil.newArrayList(String.valueOf(deptVO.getId())));

        entity.setRoleIds(CollUtil.newArrayList(String.valueOf(roleDto.getId())));

        entity.setName(tenantDto.getAdminName());

        entity.setPhone(tenantDto.getAdminPhone());
        entity.setStatus(StatusEnum.ENABLE.getValue());
        entity.setTenantId(tenantId);
        entity.setPassword(tenantDto.getAdminPassword());


        ILocalUserService localUserService = SpringUtil.getBean(ILocalUserService.class);

        localUserService.createUser(entity);

        Tenant tenant = BeanUtil.copyProperties(tenantDto, Tenant.class);
        tenant.setTenantId(tenantId);
        tenant.setAdminId(String.valueOf(entity.getId()));
        tenant.setAdminName(tenantDto.getAdminName());
        this.save(tenant);

        menuTemplateService.copyNewTenantMenu(roleDto.getId(),tenantId);
        return R.success();
    }

    /**
     * 修改租户
     *
     * @param tenantDto
     * @return
     */
    @Override
    public R edit(TenantDto tenantDto) {
        this.lambdaUpdate()
                .eq(Tenant::getId,tenantDto.getId())
                .set(Tenant::getStatus,tenantDto.getStatus())
                .update(new Tenant());
        return R.success();
    }
}
