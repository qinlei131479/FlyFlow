package cc.flyflow.biz.api;

import cc.flyflow.biz.constants.MenuTypeEnum;
import cc.flyflow.biz.convert.DeptConvert;
import cc.flyflow.biz.convert.UserConvert;
import cc.flyflow.biz.entity.*;
import cc.flyflow.biz.local.mapper.DeptMapper;
import cc.flyflow.biz.local.service.*;
import cc.flyflow.biz.service.ICombinationGroupService;
import cc.flyflow.biz.service.IMenuTemplateService;
import cc.flyflow.biz.service.IRoleMenuService;
import cc.flyflow.biz.utils.DeptUtil;
import cc.flyflow.biz.utils.ThreadLocalBizUtil;
import cc.flyflow.biz.utils.UserUtil;
import cc.flyflow.biz.vo.AuthConfiguration;
import cc.flyflow.biz.vo.DeptVO;
import cc.flyflow.biz.vo.DictTypeQueryVO;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.ResultCode;
import cc.flyflow.common.constants.StatusEnum;
import cc.flyflow.common.constants.StringPool;
import cc.flyflow.common.dto.LoginUrlDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.*;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.TenantUtil;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.log.StaticLog;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import com.yomahub.tlog.context.TLogContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;
import java.util.stream.Collectors;

import static cc.flyflow.biz.entity.table.DeptUserTableDef.DEPT_USER;
import static cc.flyflow.biz.entity.table.UserTableDef.USER;

/**
 * API接口
 * 用来扩展数据：对接已存在的组织架构、角色等数据
 */
public interface ApiStrategy {
    /**
     * 初始化数据,主要是针对钉钉 企微 和飞书 项目启动的时候初始化数据库数据
     */
    void initData();

    /**
     * 初始化部门
     */
    default void loadRemoteDept() {

    }

    /**
     * 初始化用户
     */
    default R loadRemoteUser(String phone) {
        return R.success();
    }


    /**
     * 策略注册方法
     *
     * @param key
     */
    default void afterPropertiesSet(String key) {
        ApiStrategyFactory.register(key, this);
    }

    /**
     * 获取部门的根节点id
     *
     * @return
     */
    String getDeptRootId();


    /**
     * 根据部门id集合和角色id集合查询人员id集合
     *
     * @param userQueryDto 查询参数
     * @return
     */
    default List<UserPropertyDto> queryUserPropertyList(UserQueryDto userQueryDto) {

        ICombinationGroupService combinationGroupService = SpringUtil.getBean(ICombinationGroupService.class);

        R<List<UserPropertyDto>> listR = combinationGroupService.queryUserListByDeptIdListAndRoleIdList(userQueryDto.getDeptIdList(),
                userQueryDto.getRoleIdList(), userQueryDto.getPostIdList(), userQueryDto.getLabelIdList());
        return listR.getData();
    }

    /**
     * 根据用户id查询角色code集合
     *
     * @param userId
     * @return 角色编码集合
     */
    default List<String> loadRoleIdListByUserId(String userId) {

        ILocalUserRoleService userRoleService = SpringUtil.getBean(ILocalUserRoleService.class);

        List<UserRole> userRoleList = userRoleService.list(QueryWrapper.create().eq(UserRole::getUserId, userId));
        Set<String> roleIdSet = userRoleList.stream().map(UserRole::getRoleId).collect(Collectors.toSet());
        return CollUtil.newArrayList(roleIdSet);
    }

    /**
     * 根据用户id查询权限id
     *
     * @param userId
     * @return
     */
    default List<String> loadPermissionIdListByUserId(String userId) {
        List<String> roleIdList = this.loadRoleIdListByUserId(userId);
        if (CollUtil.isEmpty(roleIdList)) {
            return new ArrayList<>();
        }
        IRoleMenuService roleMenuService = SpringUtil.getBean(IRoleMenuService.class);
        Set<String> data = roleMenuService.listRolePerms(CollUtil.newHashSet(roleIdList)).getData();
        return CollUtil.newArrayList(data);
    }

    /**
     * 查询所有的权限
     *
     * @return
     */
    default List<String> loadAllPermissionIdList() {

        IMenuTemplateService menuTemplateService = SpringUtil.getBean(IMenuTemplateService.class);
        List<MenuTemplate> list = TenantManager.withoutTenantCondition(() -> {
            return menuTemplateService.queryChain().eq(MenuTemplate::getType, MenuTypeEnum.BUTTON.getValue()).list();
        });
//        List<MenuTemplate> list = menuTemplateService.queryChain().eq(MenuTemplate::getType, MenuTypeEnum.BUTTON.getValue()).list();

        return list.stream().map(MenuTemplate::getPerm).collect(Collectors.toList());
    }

    /**
     * 根据用户id查询岗位id
     *
     * @param userId
     * @return
     */
    default List<String> loadPostIdListByUserId(String userId) {

        ILocalUserPostService userPostService = SpringUtil.getBean(ILocalUserPostService.class);

        List<UserPost> userPostList = userPostService.list(QueryWrapper.create().eq(UserPost::getUserId, userId));
        Set<String> postIdSet = userPostList.stream().map(UserPost::getPostId).collect(Collectors.toSet());
        return CollUtil.newArrayList(postIdSet);
    }

    /**
     * 获取用户的标签id集合
     *
     * @param userId 用户id
     * @return 第一个值是标签组id  第二个是标签id
     */
    default List<List<String>> loadLabelIdListByUserId(String userId) {

        ILocalUserLabelService userLabelService = SpringUtil.getBean(ILocalUserLabelService.class);

        List<UserLabel> userLabelList = userLabelService.list(QueryWrapper.create().eq(UserLabel::getUserId, userId));
        List<List<String>> list = new ArrayList<>();
        for (UserLabel userLabel : userLabelList) {
            list.add(CollUtil.newArrayList(userLabel.getLabelGroupKey(), userLabel.getLabelKey()));
        }
        return list;
    }


    /**
     * 获取所有的角色
     *
     * @return
     */
    default List<RoleDto> loadAllRole() {

        ILocalRoleService localRoleService = SpringUtil.getBean(ILocalRoleService.class);

        List<Role> roleList = localRoleService.list();


        List<RoleDto> roleDtoList = new ArrayList<>();
        for (Role role : roleList) {
            RoleDto roleDto = RoleDto.builder().id(role.getKey())
                    .name(role.getName())
                    .status(role.getStatus())
                    .build();
            roleDtoList.add(roleDto);

        }

        return roleDtoList;
    }

    /**
     * 获取所有的岗位
     *
     * @return
     */
    default List<PostDto> loadAllPost() {

        ILocalPostService localPostService = SpringUtil.getBean(ILocalPostService.class);

        List<Post> postList = localPostService.list();


        List<PostDto> postDtoList = new ArrayList<>();
        for (Post post : postList) {
            PostDto roleDto = PostDto.builder().id(post.getKey())
                    .name(post.getName())
                    .status(post.getStatus())
                    .build();
            postDtoList.add(roleDto);

        }

        return postDtoList;
    }

    /**
     * 加载所有的标签组
     *
     * @return
     */
    default List<LabelGroupDto> loadAllLabelGroup() {

        ILocalLabelGroupService labelGroupService = SpringUtil.getBean(ILocalLabelGroupService.class);
        ILocalLabelService labelService = SpringUtil.getBean(ILocalLabelService.class);

        List<LabelGroup> labelGroupList = labelGroupService.list();
        List<Label> labelList = labelService.list();


        List<LabelGroupDto> labelGroupDtoList = new ArrayList<>();
        for (LabelGroup labelGroup : labelGroupList) {

            List<Label> labels = labelList.stream().filter(w -> StrUtil.equals(w.getLabelGroupKey(), labelGroup.getKey())).collect(Collectors.toList());

            List<LabelDto> labelDtoList = new ArrayList<>();
            for (Label label : labels) {
                LabelDto labelDto = LabelDto.builder().id(String.valueOf(label.getKey())).name(label.getName()).build();
                labelDtoList.add(labelDto);
            }

            LabelGroupDto labelGroupDto = LabelGroupDto.builder().id(labelGroup.getKey())
                    .name(labelGroup.getName())
                    .status(labelGroup.getStatus())
                    .labelList(labelDtoList)
                    .build();
            labelGroupDtoList.add(labelGroupDto);

        }

        return labelGroupDtoList;
    }


    /**
     * 根据父级id获取所有的部门
     * 若父级id为空 则获取所有的部门
     *
     * @param parentDeptId 父级id
     * @param tenantId
     * @return
     */
    default List<DeptDto> loadAllDept(String parentDeptId, String tenantId) {


        DeptMapper deptMapper = SpringUtil.getBean(DeptMapper.class);
        DeptConvert deptConvert = SpringUtil.getBean(DeptConvert.class);

        String currentTenantId = StrUtil.blankToDefault(tenantId, TenantUtil.get());

        List<DeptVO> list = TenantManager.withoutTenantCondition(() -> {
            return deptMapper.list(parentDeptId, currentTenantId);
        });

        List<DeptDto> deptDtoList = new ArrayList<>();

        for (DeptVO dept : list) {
            DeptDto deptDto = deptConvert.toDto(dept);
            String leaderIdStr = dept.getLeaderIdStr();
            if (StrUtil.isNotBlank(leaderIdStr)) {
                List<String> split = StrUtil.split(leaderIdStr, StringPool.COMMA);
                deptDto.setLeaderUserIdList(split);
            } else {
                deptDto.setLeaderUserIdList(new ArrayList<>());
            }
            deptDtoList.add(deptDto);
        }


        return deptDtoList;
    }

    /**
     * 查询上级部门 包含当前查询的部门
     *
     * @param deptId
     * @param tenantId
     * @return
     */
    default List<DeptDto> loadParentDept(String deptId, String tenantId) {

        List<DeptDto> deptDtoList = new ArrayList<>();

        Boolean supportRecursionAtDb = FlyFlowConstant.supportRecursionAtDb;

        DeptMapper deptMapper = SpringUtil.getBean(DeptMapper.class);
        DeptConvert deptConvert = SpringUtil.getBean(DeptConvert.class);

        String currentTenantId = StrUtil.blankToDefault(tenantId, TenantUtil.get());


        if (supportRecursionAtDb) {


            List<DeptVO> deptVOS = deptMapper.selectParentDeptList(deptId, currentTenantId);

            for (DeptVO dept : deptVOS) {
                DeptDto deptDto = deptConvert.toDto(dept);
                String leaderIdStr = dept.getLeaderIdStr();
                if (StrUtil.isNotBlank(leaderIdStr)) {
                    List<String> split = StrUtil.split(leaderIdStr, StringPool.COMMA);
                    deptDto.setLeaderUserIdList(split);
                } else {
                    deptDto.setLeaderUserIdList(new ArrayList<>());
                }
                deptDtoList.add(deptDto);
            }

            deptDtoList = CollUtil.reverseNew(deptDtoList);


        } else {

            List<DeptDto> allDept = loadAllDept(null, currentTenantId);
            List<DeptDto> parentDeptList = DeptUtil.selectParentByDept(deptId, allDept);

            deptDtoList.addAll(parentDeptList);
        }


        return deptDtoList;
    }

    /**
     * 获取下级部门列表 包括当前查询的部门
     *
     * @param deptId
     * @return
     */
    default List<DeptDto> loadChildDept(String deptId, Integer level, Integer maxLevel) {

        List<DeptDto> deptDtoList = new ArrayList<>();

        Boolean supportRecursionAtDb = FlyFlowConstant.supportRecursionAtDb;

        DeptMapper deptMapper = SpringUtil.getBean(DeptMapper.class);
        DeptConvert deptConvert = SpringUtil.getBean(DeptConvert.class);

        ILocalDeptService localDeptService = SpringUtil.getBean(ILocalDeptService.class);

        if (supportRecursionAtDb) {

            String deptIdTemp = null;
            List<String> deptIdList = null;

            if (StrUtil.isNotBlank(deptId)) {
                // 判断根节点
                if (StrUtil.equals(deptId, getDeptRootId())) {
                    deptIdTemp = null;
                    deptIdList = new ArrayList<>();

                    List<Dept> list = localDeptService.list(QueryWrapper.create().eq(Dept::getParentId, deptId));
                    for (Dept dept : list) {
                        deptIdList.add(dept.getId());
                    }

                } else {
                    deptIdTemp = deptId;
                }

            }

            List<DeptVO> deptList = deptMapper.selectChildDeptList(deptIdTemp, level, maxLevel, deptIdList,
                    TenantUtil.get());
            for (DeptVO dept : deptList) {
                DeptDto deptDto = deptConvert.toDto(dept);

                String leaderIdStr = dept.getLeaderIdStr();
                if (StrUtil.isNotBlank(leaderIdStr)) {
                    List<String> split = StrUtil.split(leaderIdStr, StringPool.COMMA);
                    deptDto.setLeaderUserIdList(split);
                } else {
                    deptDto.setLeaderUserIdList(new ArrayList<>());
                }
                deptDtoList.add(deptDto);
            }
        } else if (level == null && maxLevel == null) {

            List<DeptDto> allDept = loadAllDept(null, null);


            List<DeptDto> childrenDeptList = DeptUtil.selectChildrenByDept(deptId, allDept);

            deptDtoList.addAll(childrenDeptList);
        } else if (level != null) {

            List<DeptDto> allDept = loadAllDept(null, null);


            Map<String, Integer> map = DeptUtil.markLevel(allDept, deptId, 1);

            for (Map.Entry<String, Integer> entry : map.entrySet()) {
                if (entry.getValue() == level.intValue()) {
                    DeptDto deptDto = allDept.stream().filter(w -> w.getId().equals(entry.getKey())).findFirst().get();

                    deptDtoList.add(deptDto);
                }
            }
        } else if (maxLevel != null) {


            List<DeptDto> allDept = loadAllDept(null, null);

            Map<String, Integer> map = DeptUtil.markLevel(allDept, deptId, 1);

            for (Map.Entry<String, Integer> entry : map.entrySet()) {
                if (entry.getValue() <= maxLevel) {
                    DeptDto deptDto =
                            allDept.stream().filter(w -> w.getId().equals(entry.getKey())).findFirst().orElse(null);
                    if (deptDto != null) {
                        deptDtoList.add(deptDto);
                    }
                }
            }

        }


        return deptDtoList;
    }

    /**
     * 批量查询下级部门
     *
     * @param deptIdList
     * @return
     */
    default List<DeptDto> batchLoadChildDept(List<String> deptIdList) {

        List<DeptDto> deptDtoList = new ArrayList<>();

        if (CollUtil.isEmpty(deptIdList)) {
            return deptDtoList;
        }

        Boolean supportRecursionAtDb = FlyFlowConstant.supportRecursionAtDb;

        DeptMapper deptMapper = SpringUtil.getBean(DeptMapper.class);
        DeptConvert deptConvert = SpringUtil.getBean(DeptConvert.class);

        if (supportRecursionAtDb) {

            List<DeptVO> deptList = deptMapper.selectChildDeptList(null, null, null, deptIdList,
                    TenantUtil.get());
            for (DeptVO dept : deptList) {
                DeptDto deptDto = deptConvert.toDto(dept);
                String leaderIdStr = dept.getLeaderIdStr();
                if (StrUtil.isNotBlank(leaderIdStr)) {
                    List<String> split = StrUtil.split(leaderIdStr, StringPool.COMMA);
                    deptDto.setLeaderUserIdList(split);
                } else {
                    deptDto.setLeaderUserIdList(new ArrayList<>());
                }
                deptDtoList.add(deptDto);
            }
        } else {
            List<DeptDto> allDept = this.loadAllDept(null, null);
            for (String deptId : deptIdList) {
                List<DeptDto> deptList = DeptUtil.selectChildrenByDept(deptId, allDept);
                for (DeptDto deptDto : deptList) {
                    boolean b = deptDtoList.stream().anyMatch(w -> StrUtil.equals(w.getId(), deptDto.getId()));
                    if (!b) {
                        deptDtoList.add(deptDto);
                    }
                }
            }

        }
        return deptDtoList;
    }


    /**
     * 根据用户id获取用户
     *
     * @param userId
     * @param tenantId
     * @return
     */
    default UserDto getUser(String userId, String tenantId) {
        ILocalDeptUserService deptUserService = SpringUtil.getBean(ILocalDeptUserService.class);
        ILocalUserService localUserService = SpringUtil.getBean(ILocalUserService.class);
        UserConvert userConvert = SpringUtil.getBean(UserConvert.class);

        String currentTenantId = StrUtil.blankToDefault(tenantId, TenantUtil.get());

        return TenantManager.withoutTenantCondition(() -> {

            User user = localUserService.getOne(QueryWrapper.create().eq(User::getId, userId).eq(User::getTenantId,
                    currentTenantId));


            if (user == null) {
                return null;
            }
            UserDto userDto = userConvert.toDto(user);
            userDto.setDeptIdList(deptUserService.queryDeptIdList(userId, currentTenantId));
            return userDto;
        });

    }

    /**
     * 查询子级的用户id
     *
     * @param userId 用户id
     * @return
     */
    default List<String> getChildUserIdList(String userId) {
        ILocalUserService localUserService = SpringUtil.getBean(ILocalUserService.class);

        List<User> list = localUserService.list(QueryWrapper.create().eq(User::getParentId, userId));
        return list.stream().map(w -> String.valueOf(w.getId())).collect(Collectors.toList());
    }

    /**
     * 批量获取用户
     *
     * @param userIdList
     * @param tenantId
     * @return
     */
    default Map<String, UserDto> batchGetUser(Set<String> userIdList, String tenantId) {
        if (CollUtil.isEmpty(userIdList)) {
            return new HashMap<>();
        }

        String currentTenantId = StrUtil.blankToDefault(tenantId, TenantUtil.get());

        ILocalDeptUserService deptUserService = SpringUtil.getBean(ILocalDeptUserService.class);
        ILocalUserService localUserService = SpringUtil.getBean(ILocalUserService.class);
        UserConvert userConvert = SpringUtil.getBean(UserConvert.class);

        return TenantUtil.setAndReverse(currentTenantId, () -> {
            //查询数据库  key是用户id
            Map<String, List<String>> m = deptUserService.queryDeptIdList(CollUtil.newArrayList(userIdList));

            List<User> list = localUserService.list(QueryWrapper.create().in(User::getId, userIdList));

            Map<String, UserDto> map = new HashMap<>();

            for (User user : list) {
                UserDto userDto = userConvert.toDto(user);
                userDto.setDeptIdList(m.get(user.getId()));
                map.put(String.valueOf(user.getId()), userDto);
            }
            return map;
        });


    }

    /**
     * 批量获取部门集合
     *
     * @param deptIdList 部门id集合
     * @return
     */
    default List<DeptDto> getDeptList(List<String> deptIdList) {

        ILocalDeptService localDeptService = SpringUtil.getBean(ILocalDeptService.class);
        DeptConvert deptConvert = SpringUtil.getBean(DeptConvert.class);
        ILocalDeptLeaderService deptLeaderService = SpringUtil.getBean(ILocalDeptLeaderService.class);

        List<Dept> deptList = localDeptService.list(QueryWrapper.create().in(Dept::getId, deptIdList));


        List<DeptDto> deptDtoList = deptConvert.toDtoList(deptList);

        List<DeptLeader> deptLeaderList = deptLeaderService.list(QueryWrapper.create().in(DeptLeader::getDeptId, deptIdList));
        for (DeptDto deptDto : deptDtoList) {
            List<String> userIdList = deptLeaderList.stream().filter(w -> StrUtil.equals(w.getDeptId(), deptDto.getId()))
                    .map(DeptLeader::getUserId).collect(Collectors.toList());
            deptDto.setLeaderUserIdList(userIdList);
        }


        return deptDtoList;
    }


    /**
     * 根据名字或者部门id搜索用户
     *
     * @param name
     * @param deptId
     * @return
     */
    default List<UserDto> searchUser(String name, String deptId) {

        ILocalUserService localUserService = SpringUtil.getBean(ILocalUserService.class);
        QueryWrapper queryWrapper = QueryWrapper.create().select(USER.DEFAULT_COLUMNS).from(USER.as("u"));
        if (StrUtil.isNotBlank(deptId)) {
            queryWrapper = queryWrapper.leftJoin(DEPT_USER.as("du")).on(DEPT_USER.USER_ID.eq(USER.ID))
                    .where(DEPT_USER.DEPT_ID.eq(deptId));
        }
        if (StrUtil.isNotBlank(name)) {
            queryWrapper = queryWrapper.and(w -> {
                w.like(User::getPinyin, name).or(q -> {
                    q.like(User::getPy, name).or(b -> {
                        b.like(User::getName, name).or(e -> {
                            e.like(User::getPhone, name);
                        });
                    });
                });
            });

        }

        List<User> userList = localUserService.list(queryWrapper);
        UserConvert userConvert = SpringUtil.getBean(UserConvert.class);

        return userConvert.toDtoList(userList);
    }

    /**
     * 根据token获取用户id
     * 处理自动登录接口请求的
     * 若账号密码登录，不需要对接该接口
     *
     * @param token
     * @return
     */
    String getUserIdByToken(String token);

    /**
     * 查询用户属性
     *
     * @return
     */
    default List<UserFieldDto> queryUserFieldList() {
        ILocalUserFieldService userFieldService = SpringUtil.getBean(ILocalUserFieldService.class);
        List<UserField> list = userFieldService.list();
        return BeanUtil.copyToList(list, UserFieldDto.class);
    }

    /**
     * 查询用户属性值
     *
     * @return
     */
    default Map<String, String> queryUserFieldData(String userId) {

        ILocalUserFieldDataService userFieldDataService = SpringUtil.getBean(ILocalUserFieldDataService.class);
        List<UserFieldData> userFieldDataList = userFieldDataService.list(QueryWrapper.create().eq(UserFieldData::getUserId, userId));
        Map<String, String> collect = userFieldDataList.stream().collect(Collectors.toMap(UserFieldData::getKey, UserFieldData::getData));
        return collect;
    }


    /**
     * 重新拉取数据
     * 现在用来钉钉同步数据使用 其他业务视情况决定是否启用
     */
    default void loadRemoteData() {

    }

    /**
     * 获取登录地址
     *
     * @return
     */
    default LoginUrlDto getLoginUrl() {
        String property = SpringUtil.getProperty("login.captcha");
        String tenantEnable = SpringUtil.getProperty("tenant.enable");
        return LoginUrlDto.builder().innerUrl(true)
                .url("/aplogin")
                .captcha(Convert.toBool(property))
                .tenantEnable(Convert.toBool(tenantEnable))
                .build();

    }

    /**
     * 获取登录参数
     * 钉钉扫码登录使用
     * 其他业务视情况决定是否启用
     *
     * @return
     */
    default Object getLoginParam(Map<String, Object> paramMap) {
        return new HashMap<>();
    }

    /**
     * 获取租户信息
     *
     * @param tenantId
     * @return
     */
    default TenantDto getTenant(String tenantId) {

        return TenantManager.withoutTenantCondition(() -> {
            ILocalTenantService localTenantService = SpringUtil.getBean(ILocalTenantService.class);

            Tenant tenant = localTenantService.getOne(QueryWrapper.create().eq(Tenant::getTenantId, tenantId));
            if (tenant == null) {
                return null;
            }
            TenantDto tenantDto = new TenantDto();
            tenantDto.setTenantId(tenant.getTenantId());
            tenantDto.setName(tenant.getName());
            tenantDto.setStatus(tenant.getStatus());

            return tenantDto;
        });


    }

    /**
     * 根据手机号查询用户所在的租户
     *
     * @param phone
     * @return
     */
    default List<TenantDto> queryUserTenantListByPhone(String phone) {

        ILocalTenantService localTenantService = SpringUtil.getBean(ILocalTenantService.class);
        ILocalUserService localUserService = SpringUtil.getBean(ILocalUserService.class);

        List<TenantDto> tenantDtoList = new ArrayList<>();

        List<Tenant> tenantList = TenantManager.withoutTenantCondition(() -> {
            return localTenantService.list(QueryWrapper.create().eq(Tenant::getStatus,
                    StatusEnum.ENABLE.getValue()));
        });

        for (Tenant tenant : tenantList) {
            TenantUtil.setAndReverse(tenant.getTenantId(), () -> {
                Long count = localUserService

                        .count(QueryWrapper.create().eq(User::getPhone, phone)
                                .eq(User::getStatus, StatusEnum.ENABLE.getValue()));
                if (count > 0) {
                    TenantDto tenantDto = new TenantDto();
                    tenantDto.setTenantId(tenant.getTenantId());
                    tenantDto.setName(tenant.getName());
                    tenantDto.setStatus(tenant.getStatus());


                    tenantDtoList.add(tenantDto);
                }
            });


        }

        return tenantDtoList;
    }

    /**
     * 查询字典类型
     *
     * @param keywords 关键字
     * @param dataType
     * @return
     */
    default List<DictTypeDto> queryDictTypeList(String keywords, String dataType) {

        DictTypeQueryVO queryParams = new DictTypeQueryVO();
        queryParams.setKeywords(keywords);
        queryParams.setDataType(dataType);


        List<DictType> data = SpringUtil.getBean(ILocalDictTypeService.class).getDictTypePage(queryParams).getData();
        return BeanUtil.copyToList(data, DictTypeDto.class);
    }

    /**
     * 查询字典
     *
     * @param keywords 关键字
     * @param typeCode 字典类型编码
     * @return
     */
    default List<DictDto> queryDictList(String keywords, String typeCode) {
        List<Dict> data = SpringUtil.getBean(ILocalDictService
                .class).listDictOptions(typeCode, keywords).getData();
        return BeanUtil.copyToList(data, DictDto.class);
    }

    /**
     * 发送消息
     * 业务行对接消息
     *
     * @param messageDto
     */
    void sendMsg(MessageDto messageDto);

    /**
     * 处理不同的登录
     *
     * @param request
     * @param response
     * @param handler
     */
    default boolean handleLoginInterceptor(HttpServletRequest request, HttpServletResponse response, Object handler) {

        AuthConfiguration authConfiguration = SpringUtil.getBean(AuthConfiguration.class);

        //已登录loginid
        boolean loginOk = false;
        if (!StrUtil.equals(authConfiguration.getType(), FlyFlowConstant.UserAuthType.CUSTOM)) {
            //不是自定义
            //  先判断satoken的
            boolean login = StpUtil.isLogin();
            //未登录 还是web的
            if (!login && StrUtil.equals(authConfiguration.getType(), FlyFlowConstant.UserAuthType.WEB)) {
                StaticLog.debug("未登录地址:{}", request.getServletPath());
                loginError(response, "校验未登录");
                return false;
            }
            if (login) {
                loginOk = true;
                ThreadLocalBizUtil.putUserId(StpUtil.getLoginIdAsString());

            }
        }
        if (!loginOk) {
            //未登录
            if (!StrUtil.equals(authConfiguration.getType(), FlyFlowConstant.UserAuthType.WEB)) {
                String authCode = request.getHeader(FlyFlowConstant.UserAuthType.HEADER_USER_ID_KEY);
                if (StrUtil.isBlank(authCode)) {
                    loginError(response, "从请求头未获取到token信息");
                    return false;
                } else {
                    //校验jwt


                    List<String> ipList = authConfiguration.getIpList();
                    if (CollUtil.isEmpty(ipList)) {
                        loginError(response, "未配置ip白名单");
                        return false;
                    }

                    String clientIP = JakartaServletUtil.getClientIP(request);
                    if (!ipList.contains(clientIP)) {
                        loginError(response, StrUtil.format("ip:[{}]不在允许范围内", clientIP));
                        return false;
                    }

                    ThreadLocalBizUtil.putUserId(authCode);
                }
            } else {
                boolean login = StpUtil.isLogin();
                if (!login) {
                    StaticLog.debug("未登录地址:{}", request.getServletPath());
                    loginError(response, "校验未登录");
                    return false;
                }
            }
        }
        String currentUserId = UserUtil.getCurrentUserId();

        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(currentUserId, null);
        if (userDto == null || userDto.getStatus() != StatusEnum.ENABLE.getValue().intValue()) {
            StaticLog.info("已登录 未查询到用户 地址:{} 租户id:{} 用户id:{}", request.getServletPath(), TenantUtil.get(), currentUserId);
            //退出登录
            StpUtil.logout();
            loginError(response, "通过登录的用户id未查询到数据库相对应的用户");
            return false;
        }
        return true;
    }

    /**
     * 登录拦截器结束后的处理
     *
     * @param request
     * @param response
     * @param handler
     * @param e
     */
    default void handleLoginInterceptorAfterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception e) {
    }


    default void loginError(HttpServletResponse response, String msg) {
        try {
            StaticLog.info("登录失败，错误原因：{}", msg);
            response.setContentType("text/html; charset=UTF-8");
            R fail = R.fail(StrUtil.isNotBlank(msg) ? msg : ResultCode.TOKEN_EXPIRED.getLabel());
            fail.setCode(ResultCode.TOKEN_EXPIRED.getValue());
            fail.setTraceId(TLogContext.getTraceId());
            PrintWriter writer = response.getWriter();
            writer.append(JsonUtil.toJSONString(fail));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 获取代理人数据
     *
     * @param userIdSet
     * @param tenantId
     * @return key是被代理人  value是代理人
     */
    default Map<String, String> queryAgentUserMap(Set<String> userIdSet, String tenantId) {
        ILocalAgentUserService localAgentUserService = SpringUtil.getBean(ILocalAgentUserService.class);
        return TenantUtil.setAndReverse(StrUtil.blankToDefault(tenantId, TenantUtil.get()), () -> {
            List<AgentUser> list = localAgentUserService.queryChain()
                    .in(AgentUser::getUserId, userIdSet)
                    .eq(AgentUser::getStatus, StatusEnum.ENABLE.getValue())
                    .lt(AgentUser::getStartDate, new Date())
                    .ge(AgentUser::getEndDate, new Date())
                    .list();

            return list.stream().collect(Collectors.toMap(AgentUser::getUserId, AgentUser::getTargetUserId));
        });

    }

}
