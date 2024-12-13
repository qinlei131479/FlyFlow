package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.entity.*;
import cc.flyflow.biz.local.mapper.UserMapper;
import cc.flyflow.biz.local.service.*;
import cc.flyflow.biz.service.IFileService;
import cc.flyflow.biz.service.ITenantClearService;
import cc.flyflow.biz.utils.PasswordUtil;
import cc.flyflow.biz.utils.PinYinUtil;
import cc.flyflow.biz.vo.UserBizVO;
import cc.flyflow.common.constants.FormTypeEnum;
import cc.flyflow.common.constants.StringPool;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.dto.third.PageResultDto;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.dto.third.UserQueryDto;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cc.flyflow.biz.entity.table.DeptUserTableDef.DEPT_USER;
import static cc.flyflow.biz.entity.table.UserTableDef.USER;

/**
 * <p>
 * 用户表 服务实现类
 * </p>
 *
 * @author xiaoge
 * @since 2023-05-05
 */
@Slf4j
@Service
public class LocalUserServiceImpl extends ServiceImpl<UserMapper, User> implements ILocalUserService,
        ITenantClearService<User> {
    @Resource
    private ILocalUserFieldDataService userFieldDataService;
    @Resource
    private ILocalUserFieldService userFieldService;

    @Resource
    private ILocalUserRoleService userRoleService;

    @Resource
    private ILocalUserPostService userPostService;

    @Resource
    private ILocalDeptUserService deptUserService;


    @Resource
    private ILocalUserLabelService userLabelService;

    @Resource
    private ILocalDeptService localDeptService;


    @PostConstruct
    public void init() {
        //设置默认头像和密码

        ILocalTenantService tenantService = SpringUtil.getBean(ILocalTenantService.class);
        List<Tenant> tenantList = tenantService.list();
        for (Tenant tenant : tenantList) {
            TenantUtil.put(tenant.getTenantId());
            try {
                List<User> userList = this.list(QueryWrapper.create().isNull(User::getAvatarUrl));
                for (User user : userList) {
                    if (StrUtil.isBlank(user.getAvatarUrl())) {

                        IFileService fileService = SpringUtil.getBean(IFileService.class);
                        String url = fileService.generateUserNameAvatar(user.getName()).getData();
                        user.setAvatarUrl(url);
                    }



                    this.updateById(user);

                }
            } finally {
                TenantUtil.clear();
            }
        }


        //设置默认密码

    }

    /**
     * 修改密码
     *
     * @param user
     * @return
     */
    @Override
    public R password(User user) {
        String password = user.getPassword();


        String passwordKey = IdUtil.fastSimpleUUID();
        user.setPasswordKey(passwordKey);
        user.setPassword(PasswordUtil.produceFinalPassword(password,passwordKey));
        this.updateChain()
                .set(User::getPassword, user.getPassword())
                .set(User::getPasswordKey, user.getPasswordKey())
                .eq(User::getId, user.getId()).update();
        return R.success();
    }

    /**
     * 修改用户状态
     *
     * @param user
     * @return
     */
    @Override
    public R status(User user) {
        this.updateChain().set(User::getStatus, user.getStatus()).eq(User::getId, user.getId()).update();

        return R.success();
    }


    /**
     * 创建用户
     *
     * @param userBizVO
     * @return
     */
    @Transactional
    @Override
    public R createUser(UserBizVO userBizVO) {
        String password = userBizVO.getPassword();


        String tenantId = userBizVO.getTenantId();
        String phone = userBizVO.getPhone();
        Long count = this

                .count(QueryWrapper.create().eq(User::getPhone, phone)
                        .eq(User::getTenantId, tenantId, StrUtil.isNotBlank(tenantId)));
        if (count > 0) {
            return R.fail(StrUtil.format("手机号[{}]已注册", phone));
        }
        List<String> deptIdList = userBizVO.getDeptIdList();
        if (CollUtil.isEmpty(deptIdList)) {
            return R.fail("请选择部门");
        }
        userBizVO.setPy(PinYinUtil.getFirstPinYin(userBizVO.getName()));
        userBizVO.setPinyin(PinYinUtil.getAllPinyin(userBizVO.getName()));

        if (StrUtil.isNotBlank(password)) {
            String passwordKey = IdUtil.fastSimpleUUID();
            userBizVO.setPasswordKey(passwordKey);

            userBizVO.setPassword(PasswordUtil.produceFinalPassword(password,passwordKey));
        }


        //没有头像 默认生成一个头像
        if (StrUtil.isBlank(userBizVO.getAvatarUrl())) {
            IFileService fileService = SpringUtil.getBean(IFileService.class);
            String avatarUrl = fileService.generateUserNameAvatar(userBizVO.getName()).getData();
            userBizVO.setAvatarUrl(avatarUrl);
        }

        this.save(userBizVO);
        //保存部门

        for (String s : deptIdList) {
            DeptUser deptUser = new DeptUser();
            deptUser.setUserId(String.valueOf(userBizVO.getId()));
            deptUser.setDeptId(s);
            deptUser.setTenantId(tenantId);
            deptUserService.save(deptUser);
        }

        //额外的字段
        Map<String, Object> fieldData = userBizVO.getFieldData();
        List<UserField> userFieldList = userFieldService
                .list(QueryWrapper.create().eq(UserField::getTenantId, tenantId, StrUtil.isNotBlank(tenantId)));
        if (CollUtil.isNotEmpty(userFieldList)) {

            for (UserField userField : userFieldList) {
                String key = userField.getKey();
                String str = MapUtil.getStr(fieldData, key);
                if (StrUtil.isBlank(str)) {
                    continue;
                }

                if (StrUtil.equals(userField.getType(), FormTypeEnum.MULTI_SELECT.getValue())) {
                    List list = MapUtil.get(fieldData, key, List.class);
                    str = JsonUtil.toJSONString(list);
                }
                UserFieldData userFieldData = new UserFieldData();

                userFieldData.setUserId(userBizVO.getId());

                userFieldData.setData(str);
                userFieldData.setKey(key);
                userFieldData.setTenantId(tenantId);
                userFieldDataService.save(userFieldData);

            }
        }

        //保存角色
        List<String> roleIds = userBizVO.getRoleIds();
        if (CollUtil.isNotEmpty(roleIds)) {

            for (String roleId : roleIds) {
                UserRole entity = new UserRole();

                entity.setUserId(String.valueOf(userBizVO.getId()));
                entity.setRoleId(roleId);
                entity.setTenantId(tenantId);
                userRoleService.save(entity);

            }
        }
        //保存岗位
        List<String> postIds = userBizVO.getPostIds();
        if (CollUtil.isNotEmpty(postIds)) {
            for (String postId : postIds) {
                UserPost entity = new UserPost();

                entity.setUserId(String.valueOf(userBizVO.getId()));
                entity.setPostId(postId);
                entity.setTenantId(tenantId);
                userPostService.save(entity);

            }
        }
        //处理标签
        List<List<String>> labelIds = userBizVO.getLabelIds();
        if (CollUtil.isNotEmpty(labelIds)) {

            if (CollUtil.isNotEmpty(labelIds)) {
                for (List<String> labelId : labelIds) {
                    UserLabel entity = new UserLabel();
                    entity.setUserId(String.valueOf(userBizVO.getId()));
                    entity.setLabelKey(labelId.get(1));
                    entity.setLabelGroupKey(labelId.get(0));
                    entity.setQueryLabelKey(StrUtil.format("{}{}{}", entity.getLabelGroupKey(), StringPool.PIPE,
                            entity.getLabelKey()));

                    entity.setTenantId(tenantId);
                    userLabelService.save(entity);
                }
            }
        }
        return R.success();
    }

    /**
     * 修改用户
     *
     * @param userBizVO
     * @return
     */
    @Transactional
    @Override
    public R editUser(UserBizVO userBizVO) {

        String userId = userBizVO.getId();
        if (userBizVO.getParentId() != null) {
            if (userBizVO.getParentId().equals(userId)) {
                return R.fail("直属领导不能是用户自己");
            }
        }
        List<String> deptIdList = userBizVO.getDeptIdList();

        if (CollUtil.isEmpty(deptIdList)) {
            return R.fail("请选择部门");
        }

        String phone = userBizVO.getPhone();
        Long count = this.count(QueryWrapper.create().eq(User::getPhone, phone).ne(User::getId, userId));
        if (count > 0) {
            return R.fail(StrUtil.format("手机号[{}]已注册", phone));
        }

        userBizVO.setPy(PinYinUtil.getFirstPinYin(userBizVO.getName()));
        userBizVO.setPinyin(PinYinUtil.getAllPinyin(userBizVO.getName()));
        this.updateById(userBizVO);
        //处理部门
        deptUserService.remove(QueryWrapper.create().eq(DeptUser::getUserId, userId));
        for (String s : deptIdList) {
            DeptUser deptUser = new DeptUser();
            deptUser.setUserId(String.valueOf(userId));
            deptUser.setDeptId(s);
            deptUserService.save(deptUser);
        }

        //删除所有的扩展字段

        userFieldDataService.remove(QueryWrapper.create().eq(UserFieldData::getUserId, userId));

        //额外的字段
        Map<String, Object> fieldData = userBizVO.getFieldData();
        List<UserField> userFieldList = userFieldService.list();
        for (UserField userField : userFieldList) {
            String key = userField.getKey();
            String str = MapUtil.getStr(fieldData, key);
            if (StrUtil.isBlank(str)) {
                continue;
            }

            if (StrUtil.equals(userField.getType(), FormTypeEnum.MULTI_SELECT.getValue())) {
                List list = MapUtil.get(fieldData, key, List.class);
                str = JsonUtil.toJSONString(list);
            }
            UserFieldData userFieldData = new UserFieldData();

            userFieldData.setUserId(userId);

            userFieldData.setData(str);
            userFieldData.setKey(key);
            userFieldDataService.save(userFieldData);

        }
        //先删除用户角色
        userRoleService.remove(QueryWrapper.create().eq(UserRole::getUserId, userId));


        //保存角色
        List<String> roleIds = userBizVO.getRoleIds();
        for (String roleId : roleIds) {
            UserRole entity = new UserRole();

            entity.setUserId(String.valueOf(userId));
            entity.setRoleId(roleId);

            userRoleService.save(entity);

        }

        userPostService.remove(QueryWrapper.create().eq(UserPost::getUserId, userId));

        //保存岗位
        List<String> postIds = userBizVO.getPostIds();
        for (String postId : postIds) {
            UserPost entity = new UserPost();

            entity.setUserId(String.valueOf(userBizVO.getId()));
            entity.setPostId(postId);

            userPostService.save(entity);

        }
        //处理标签
        userLabelService.remove(QueryWrapper.create().eq(UserLabel::getUserId, userId));
        List<List<String>> labelIds = userBizVO.getLabelIds();
        if (CollUtil.isNotEmpty(labelIds)) {
            for (List<String> labelId : labelIds) {
                UserLabel entity = new UserLabel();
                entity.setUserId(String.valueOf(userBizVO.getId()));
                entity.setLabelKey(labelId.get(1));
                entity.setLabelGroupKey(labelId.get(0));
                entity.setQueryLabelKey(StrUtil.format("{}{}{}", entity.getLabelGroupKey(), StringPool.PIPE,
                        entity.getLabelKey()));


                userLabelService.save(entity);
            }
        }


        return R.success();
    }


    /**
     * 查询本地数据库用户列表
     *
     * @param userListQueryVO 查询参数
     * @return
     */
    @Override
    public PageResultDto<UserDto> queryLocalList(UserQueryDto userListQueryVO) {
        String queryVODeptId = userListQueryVO.getDeptId();

        List<String> queryVODeptIdList = userListQueryVO.getDeptIdList();

        QueryWrapper queryWrapper =
                QueryWrapper.create().select(USER.DEFAULT_COLUMNS).from(USER.as("u"))
                        .like(User::getName, userListQueryVO.getName(), StrUtil.isNotBlank(userListQueryVO.getName()))
                        .eq(User::getStatus, userListQueryVO.getStatus(), userListQueryVO.getStatus() != null)
                        .and(w -> {
                            w.like(User::getName, userListQueryVO.getKeywords()).or(q -> {
                                q.like(User::getPhone, userListQueryVO.getKeywords());
                            });
                        }, StrUtil.isNotBlank(userListQueryVO.getKeywords()))
                        .orderBy(User::getStatus, false)
                        .orderBy(User::getCreateTime, false);
        if (StrUtil.isNotBlank(queryVODeptId) || CollUtil.isNotEmpty(queryVODeptIdList)) {
            queryWrapper.leftJoin(DEPT_USER.as("du")).on(DEPT_USER.USER_ID.eq(USER.ID));
            if (StrUtil.isNotBlank(queryVODeptId)) {
                queryWrapper.eq(DeptUser::getDeptId, queryVODeptId);
            }
            if (CollUtil.isNotEmpty(queryVODeptIdList)) {
                queryWrapper.in(DeptUser::getDeptId, queryVODeptIdList);

            }
        }
        Page<User> pageFlex = this.page(new Page<>(userListQueryVO.getPageNum(), userListQueryVO.getPageSize()), queryWrapper);
        List<UserBizVO> records = BeanUtil.copyToList(pageFlex.getRecords(), UserBizVO.class);

        List<UserDto> userDtoList = new ArrayList<>();
        for (UserBizVO record : records) {
            UserDto userDto = new UserDto();
            userDto.setId(String.valueOf(record.getId()));
            userDto.setParentId(String.valueOf(record.getParentId()));
            userDto.setName(record.getName());
            userDto.setAvatarUrl(record.getAvatarUrl());
            userDto.setStatus(record.getStatus());
            userDto.setPhone(record.getPhone());
            userDto.setTenantId(record.getTenantId());

            //获取部门数据
            List<DeptDto> deptDtoList = localDeptService.queryDeptList(userDto.getId());
            List<String> deptIdList = deptDtoList.stream().map(DeptDto::getId).collect(Collectors.toList());
            String deptName = deptDtoList.stream().map(DeptDto::getName).collect(Collectors.joining(","));

            userDto.setDeptName(deptName);
            userDto.setDeptIdList(deptIdList);


            userDtoList.add(userDto);
        }

        PageResultDto<UserDto> pageResultDto = new PageResultDto<>();
        pageResultDto.setTotal(pageFlex.getTotalRow());
        pageResultDto.setRecords(userDtoList);

        return pageResultDto;
    }
}
