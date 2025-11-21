package cc.flyflow.upms.service.impl;


import cc.flyflow.inner.api.entity.BaseEntity;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.StatusEnum;
import cc.flyflow.outer.api.dto.PageQueryDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import cc.flyflow.outer.api.dto.third.TenantDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.outer.api.utils.TenantUtil;
import cc.flyflow.upms.dto.request.CreateUserDto;
import cc.flyflow.upms.dto.request.dept.CreateOrEditDeptParam;
import cc.flyflow.upms.dto.request.role.CreateRoleParam;
import cc.flyflow.upms.dto.request.tenant.CreateTenantParam;
import cc.flyflow.upms.dto.request.tenant.EditTenantParam;
import cc.flyflow.upms.dto.response.OtherTenantDto;
import cc.flyflow.upms.entity.Tenant;
import cc.flyflow.upms.mapper.TenantMapper;
import cc.flyflow.upms.service.*;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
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
import java.util.Map;

import static cc.flyflow.upms.entity.table.MenuTemplateTableDef.MENU_TEMPLATE;
import static cc.flyflow.upms.entity.table.RoleMenuTableDef.ROLE_MENU;
import static cc.flyflow.upms.entity.table.TenantTableDef.TENANT;


/**
 * @author xiaoge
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
    public PageResultDto<TenantDto> queryTenantList(PageQueryDto pageQueryDto) {

        Page<Tenant> page = TenantManager.withoutTenantCondition(() -> this.page(new Page<>(pageQueryDto.getPageNum(), pageQueryDto.getPageSize()),
                QueryWrapper.create().orderBy(Tenant::getCreateTime, false)));
        List<Tenant> records = page.getRecords();

        List<TenantDto> tenantDtoList = new ArrayList<>();
        if (CollUtil.isNotEmpty(records)) {

            records.forEach(item -> {
                TenantDto tenantDto = BeanUtil.copyProperties(item, TenantDto.class);
                tenantDtoList.add(tenantDto);
            });
        }
        PageResultDto<TenantDto> pageResultDto = new PageResultDto<>(page.getTotalRow(),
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
    public R<Object> create(CreateTenantParam tenantDto) {

        String rootId = SpringUtil.getProperty("dept.rootId");

        String tenantId = IdUtil.fastSimpleUUID();

        //创建部门
        CreateOrEditDeptParam deptVO = new CreateOrEditDeptParam();
        deptVO.setName(tenantDto.getName());
        deptVO.setParentId(rootId);
        deptVO.setStatus(StatusEnum.ENABLE.getValue());
        deptVO.setTenantId(tenantId);
        String deptId = deptService.create(deptVO).getData();
        //创建角色

        CreateRoleParam roleDto = new CreateRoleParam();
        roleDto.setKey(FlyFlowConstant.Organization.ROOT_ROLE);
        roleDto.setName("超级管理员");
        roleDto.setStatus(StatusEnum.ENABLE.getValue());
        roleDto.setTenantId(tenantId);
        roleService.create(roleDto);


        //创建用户
        CreateUserDto entity = new CreateUserDto();

        entity.setDeptIdList(CollUtil.newArrayList(deptId));

        entity.setRoleIds(CollUtil.newArrayList(String.valueOf(roleDto.getKey())));

        entity.setName(tenantDto.getAdminName());

        entity.setPhone(tenantDto.getAdminPhone());
        entity.setStatus(StatusEnum.ENABLE.getValue());
        entity.setTenantId(tenantId);
        entity.setPassword(tenantDto.getAdminPassword());


        ILocalUserService localUserService = SpringUtil.getBean(ILocalUserService.class);

        String userId = localUserService.createUser(entity).getData();


        Tenant tenant = BeanUtil.copyProperties(tenantDto, Tenant.class);
        tenant.setTenantId(tenantId);
        tenant.setAdminId(userId);
        tenant.setStatus(tenantDto.getStatus());
        tenant.setAdminName(tenantDto.getAdminName());
        this.save(tenant);

        //同步数据

        Map<String, SyncTenantApi> tenantApiMap = SpringUtil.getBeansOfType(SyncTenantApi.class);
        for (Map.Entry<String, SyncTenantApi> entry : tenantApiMap.entrySet()) {
            entry.getValue().syncTenantData(tenantId);
        }


        return R.success();

    }

    /**
     * 修改租户
     *
     * @param tenantDto
     * @return
     */
    @Override
    public R<Object> edit(EditTenantParam tenantDto) {

        if (CharSequenceUtil.equals(tenantDto.getTenantId(), TenantUtil.get())) {
            return R.fail("不允许编辑您所属的租户");
        }


        TenantManager.withoutTenantCondition(() ->
                this.updateChain()
                        .eq(Tenant::getTenantId, tenantDto.getTenantId())
                        .set(Tenant::getStatus, tenantDto.getStatus())
                        .update()
        );


        return R.success();

    }

    /**
     * 查询所有的租户id
     *
     * @return
     */
    @Override
    public R<List<String>> queryAllTenantIdList() {


        List<Tenant> list = TenantManager.withoutTenantCondition(() -> this.list(QueryWrapper.create()));


        List<String> collect = list.stream().map(BaseEntity::getTenantId).toList();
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
    public R<Object> saveDefaultExternalTaskRecipientInfo(List<NodeUser> nodeUserList) {
        if (CollUtil.isEmpty(nodeUserList)) {
            this.updateChain()
                    .set(Tenant::getDefaultExternalTaskRecipientId, null)
                    .set(Tenant::getDefaultExternalTaskRecipientContent, null)
                    .update();
        } else {
            this.updateChain()
                    .set(Tenant::getDefaultExternalTaskRecipientId, nodeUserList.get(0).getId())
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
        if (CharSequenceUtil.isBlank(defaultExternalTaskRecipientContent)) {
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
        List<OtherTenantDto> tenantList = TenantManager.withoutTenantCondition(() -> this.queryChain().select(TENANT.TENANT_ID.as("tenantId"), TENANT.NAME.as("name"))
                .ne(Tenant::getTenantId, TenantUtil.get())
                .eq(Tenant::getStatus, StatusEnum.ENABLE.getValue())
                .listAs(OtherTenantDto.class));
        return R.success(tenantList);
    }
}
