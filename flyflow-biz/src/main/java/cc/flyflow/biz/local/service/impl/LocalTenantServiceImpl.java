package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.dto.response.tenant.OtherTenantDto;
import cc.flyflow.biz.entity.Tenant;
import cc.flyflow.biz.local.mapper.TenantMapper;
import cc.flyflow.biz.local.service.ILocalDeptService;
import cc.flyflow.biz.local.service.ILocalRoleService;
import cc.flyflow.biz.local.service.ILocalTenantService;
import cc.flyflow.biz.local.service.ILocalUserService;
import cc.flyflow.biz.vo.DeptVO;
import cc.flyflow.biz.vo.UserBizVO;
import cc.flyflow.biz.vo.role.CreateRoleParamVo;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.StatusEnum;
import cc.flyflow.common.dto.PageQueryDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.TenantDto;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.third.PageResultDto;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.TenantUtil;
import cc.flyflow.inner.api.entity.BaseEntity;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryCondition;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static cc.flyflow.biz.entity.table.MenuTemplateTableDef.MENU_TEMPLATE;
import static cc.flyflow.biz.entity.table.RoleMenuTableDef.ROLE_MENU;
import static cc.flyflow.biz.entity.table.TenantTableDef.TENANT;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-11-02 09:54
 */
@Slf4j
@Service
public class LocalTenantServiceImpl extends ServiceImpl<TenantMapper, Tenant> implements ILocalTenantService {


    @Resource
    private ILocalDeptService deptService;

    @Resource
    private ILocalRoleService roleService;


    /**
     * 查询租户列表
     *
     * @param pageQueryDto
     * @return
     */
    @Override
    public PageResultDto<cc.flyflow.common.dto.third.TenantDto> queryTenantList(PageQueryDto pageQueryDto) {

        Page<Tenant> page = TenantManager.withoutTenantCondition(() -> {
            return this.page(new Page<>(pageQueryDto.getPageNum(), pageQueryDto.getPageSize()),
                    QueryWrapper.create().orderBy(Tenant::getCreateTime, false));
        });
        List<Tenant> records = page.getRecords();

        List<cc.flyflow.common.dto.third.TenantDto> tenantDtoList = new ArrayList<>();
        if (CollUtil.isNotEmpty(records)) {

            records.forEach(item -> {
                cc.flyflow.common.dto.third.TenantDto tenantDto = BeanUtil.copyProperties(item, cc.flyflow.common.dto.third.TenantDto.class);
                tenantDtoList.add(tenantDto);
            });
        }
        PageResultDto<cc.flyflow.common.dto.third.TenantDto> pageResultDto = new PageResultDto<>(page.getTotalRow(),
                tenantDtoList);
        return (pageResultDto);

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
        deptVO.setParentId(ApiStrategyFactory.getStrategy().getDeptRootId());
        deptVO.setStatus(StatusEnum.ENABLE.getValue());
        deptVO.setTenantId(tenantId);
        deptService.create(deptVO);
        //创建角色

        CreateRoleParamVo roleDto = new CreateRoleParamVo();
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

        if (StrUtil.equals(tenantDto.getTenantId(), TenantUtil.get())) {
            return R.fail("不允许编辑您所属的租户");
        }


        TenantManager.withoutTenantCondition(() -> {
            this.updateChain()
                    .eq(Tenant::getTenantId, tenantDto.getTenantId())
                    .set(Tenant::getStatus, tenantDto.getStatus())
                    .update();
        });


        return R.success();

    }

    /**
     * 查询所有的租户id
     *
     * @return
     */
    @Override
    public R<List<String>> queryAllTenantIdList() {


        List<Tenant> list = TenantManager.withoutTenantCondition(() -> {
            return this.list();
        });


        List<String> collect = list.stream().map(BaseEntity::getTenantId).collect(Collectors.toList());
        return R.success(collect);

    }

    /**
     * 获取租户的菜单ID集合
     *
     * @param tenantId 角色ID
     * @return 菜单ID集合(包括按钮权限ID)
     */
    @Override
    public R<List<String>> getTenantMenuIds(String tenantId) {


        List<String> list = TenantManager.withoutTenantCondition(() -> {
            QueryWrapper queryWrapper = QueryWrapper.create()
                    .select(MENU_TEMPLATE.ID).from(ROLE_MENU.as("rm")).innerJoin(MENU_TEMPLATE).as("m").on(MENU_TEMPLATE.UNIQUE_ID.eq(ROLE_MENU.MENU_ID))
                    .where(ROLE_MENU.TENANT_ID.eq(tenantId));
            return this.listAs(queryWrapper, String.class);
        });


        return R.success(list);
    }

    /**
     * 报错租户默认的外部任务对接人信息
     *
     * @param nodeUserList
     * @return
     */
    @Transactional
    @Override
    public R saveDefaultExternalTaskRecipientInfo(List<NodeUser> nodeUserList) {
        if(CollUtil.isEmpty(nodeUserList)){
            this.updateChain()
                    .set(Tenant::getDefaultExternalTaskRecipientId,null)
                    .set(Tenant::getDefaultExternalTaskRecipientContent,null)
                    .update();
        }else{
            this.updateChain()
                    .set(Tenant::getDefaultExternalTaskRecipientId,nodeUserList.get(0).getId())
                    .set(Tenant::getDefaultExternalTaskRecipientContent, JsonUtil.toJSONString(nodeUserList))
                    .update();
        }
        return R.success();
    }

    /**
     * 查询默认的外部对接人信息
     *
     * @return
     */
    @Override
    public R<List<NodeUser>> queryDefaultExternalTaskRecipientInfo() {
        Tenant tenant = this.getOne(QueryCondition.createEmpty());
        String defaultExternalTaskRecipientContent = tenant.getDefaultExternalTaskRecipientContent();
        if(StrUtil.isBlank(defaultExternalTaskRecipientContent)){
            return R.success(new ArrayList<>());
        }
        return R.success(JsonUtil.parseArray(defaultExternalTaskRecipientContent, NodeUser.class));
    }

    /**
     * 选择其他租户 不包括自己
     *
     * @return
     */
    @Override
    public R<List<OtherTenantDto>> queryOtherTenantList() {
        List<OtherTenantDto> tenantList = TenantManager.withoutTenantCondition(() -> {
            return this.queryChain().select(TENANT.TENANT_ID.as("tenantId"),TENANT.NAME.as("name"))
                    .ne(Tenant::getTenantId, TenantUtil.get())
                    .eq(Tenant::getStatus, StatusEnum.ENABLE.getValue())
                    .listAs(OtherTenantDto.class);
        });
        return R.success(tenantList);
    }
}
