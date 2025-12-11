package cc.flyflow.upms.service.impl;

import cc.flyflow.inner.api.utils.PasswordUtil;
import cc.flyflow.outer.api.constants.FormTypeEnum;
import cc.flyflow.outer.api.constants.StringPool;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.DeptDto;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import cc.flyflow.outer.api.dto.third.UserQueryDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.upms.dto.request.CreateUserDto;
import cc.flyflow.upms.dto.request.EditUserDto;
import cc.flyflow.upms.dto.request.EditUserPasswordDto;
import cc.flyflow.upms.dto.request.EditUserStatusDto;
import cc.flyflow.upms.dto.response.UserListDto;
import cc.flyflow.upms.entity.*;
import cc.flyflow.upms.mapper.UserMapper;
import cc.flyflow.upms.service.*;
import cc.flyflow.upms.utils.PinYinUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryChain;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cc.flyflow.upms.entity.table.DeptUserTableDef.DEPT_USER;
import static cc.flyflow.upms.entity.table.UserLabelTableDef.USER_LABEL;
import static cc.flyflow.upms.entity.table.UserTableDef.USER;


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
@RequiredArgsConstructor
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


    /**
     * 修改密码
     *
     * @param user
     * @return
     */
    @Override
    public R<Object> password(EditUserPasswordDto user) {
        String password = user.getPassword();
        String passwordKey = IdUtil.fastSimpleUUID();
        this.updateChain()
                .set(User::getPassword, PasswordUtil.produceFinalPassword(password, passwordKey))
                .set(User::getPasswordKey, passwordKey)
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
    public R<Object> status(EditUserStatusDto user) {
        this.updateChain().set(User::getStatus, user.getStatus()).eq(User::getId, user.getId()).update();

        return R.success();
    }


    /**
     * 创建用户
     *
     * @param createUserDto
     * @return
     */
    @Transactional
    @Override
    public R<String> createUser(CreateUserDto createUserDto) {
        String password = createUserDto.getPassword();


        String tenantId = createUserDto.getTenantId();
        String phone = createUserDto.getPhone();
        Long count = this.count(QueryWrapper.create().eq(User::getPhone, phone)
                .eq(User::getTenantId, tenantId, CharSequenceUtil.isNotBlank(tenantId)));

        if (count > 0) {
            return R.fail("手机号已注册");
        }

        List<String> deptIdList = createUserDto.getDeptIdList();

        if (CollUtil.isEmpty(deptIdList)) {
            return R.fail("请选择部门");
        }

        User user = new User();
        user.setName(createUserDto.getName());

        user.setParentId(createUserDto.getParentId());

        user.setAvatarUrl(createUserDto.getAvatarUrl());
        user.setEmail(createUserDto.getEmail());

        user.setPhone(phone);
        user.setStatus(createUserDto.getStatus());
        user.setFsAccount(createUserDto.getFsAccount());
        user.setDdAccount(createUserDto.getDdAccount());
        user.setQwAccount(createUserDto.getQwAccount());
        user.setTenantId(tenantId);


        user.setPy(PinYinUtil.getFirstPinYin(createUserDto.getName()));
        user.setPinyin(PinYinUtil.getAllPinyin(createUserDto.getName()));

        //密码
        if (CharSequenceUtil.isNotBlank(password)) {
            String passwordKey = IdUtil.fastSimpleUUID();
            user.setPasswordKey(passwordKey);
            user.setPassword(PasswordUtil.produceFinalPassword(password, passwordKey));
        }


        this.save(user);
        //保存部门

        for (String s : deptIdList) {
            DeptUser deptUser = new DeptUser();
            deptUser.setUserId(String.valueOf(user.getId()));
            deptUser.setDeptId(s);
            deptUser.setTenantId(tenantId);
            deptUserService.save(deptUser);
        }

        //额外的字段
        Map<String, Object> fieldData = createUserDto.getFieldData();
        List<UserField> userFieldList = userFieldService
                .list(QueryWrapper.create().eq(UserField::getTenantId, tenantId, CharSequenceUtil.isNotBlank(tenantId)));
        if (CollUtil.isNotEmpty(userFieldList)) {

            for (UserField userField : userFieldList) {
                String key = userField.getKey();
                String str = MapUtil.getStr(fieldData, key);
                if (CharSequenceUtil.isBlank(str)) {
                    continue;
                }

                if (CharSequenceUtil.equals(userField.getType(), FormTypeEnum.MULTI_SELECT.getValue())) {
                    List<Object> list = MapUtil.get(fieldData, key, List.class);
                    str = JsonUtil.toJSONString(list);
                }
                UserFieldData userFieldData = new UserFieldData();

                userFieldData.setUserId(user.getId());

                userFieldData.setData(str);
                userFieldData.setKey(key);
                userFieldData.setTenantId(tenantId);
                userFieldDataService.save(userFieldData);

            }
        }

        //保存角色
        List<String> roleIds = CollUtil.newArrayList(createUserDto.getRoleIds());


        for (String roleId : roleIds) {
            UserRole entity = new UserRole();

            entity.setUserId(String.valueOf(user.getId()));
            entity.setRoleId(roleId);
            entity.setTenantId(tenantId);
            userRoleService.save(entity);

        }

        //保存岗位
        List<String> postIds = CollUtil.newArrayList(createUserDto.getPostIds());

        for (String postId : postIds) {
            UserPost entity = new UserPost();

            entity.setUserId(String.valueOf(user.getId()));
            entity.setPostId(postId);
            entity.setTenantId(tenantId);
            userPostService.save(entity);

        }

        //处理标签
        List<List<String>> labelIds = CollUtil.newArrayList(createUserDto.getLabelIds());

        for (List<String> labelId : labelIds) {
            UserLabel entity = new UserLabel();
            entity.setUserId(String.valueOf(user.getId()));
            entity.setLabelKey(labelId.get(1));
            entity.setLabelGroupKey(labelId.get(0));
            entity.setQueryLabelKey(CharSequenceUtil.format("{}{}{}", entity.getLabelGroupKey(), StringPool.PIPE,
                    entity.getLabelKey()));

            entity.setTenantId(tenantId);
            userLabelService.save(entity);
        }


        return R.success(user.getId());
    }

    /**
     * 修改用户
     *
     * @param editUserDto
     * @return
     */
    @Transactional
    @Override
    public R<Object> editUser(EditUserDto editUserDto) {

        String userId = editUserDto.getId();
        if (CharSequenceUtil.equals(editUserDto.getParentId(), userId)) {
            return R.fail("直属领导不能是用户自己");
        }
        List<String> deptIdList = editUserDto.getDeptIdList();

        if (CollUtil.isEmpty(deptIdList)) {
            return R.fail("请选择部门");
        }

        String phone = editUserDto.getPhone();
        Long count = this.count(QueryWrapper.create().eq(User::getPhone, phone).ne(User::getId, userId));
        if (count > 0) {
            return R.fail(CharSequenceUtil.format("手机号[{}]已注册", phone));
        }
        User user = new User();
        user.setId(editUserDto.getId());
        user.setName(editUserDto.getName());

        user.setParentId(editUserDto.getParentId());

        user.setAvatarUrl(editUserDto.getAvatarUrl());
        user.setEmail(editUserDto.getEmail());

        user.setPhone(phone);
        user.setStatus(editUserDto.getStatus());
        user.setFsAccount(editUserDto.getFsAccount());
        user.setDdAccount(editUserDto.getDdAccount());
        user.setQwAccount(editUserDto.getQwAccount());


        user.setPy(PinYinUtil.getFirstPinYin(editUserDto.getName()));
        user.setPinyin(PinYinUtil.getAllPinyin(editUserDto.getName()));

        if (CharSequenceUtil.isNotBlank(editUserDto.getPassword())) {
            String passwordKey = IdUtil.fastSimpleUUID();
            user.setPasswordKey(passwordKey);

            user.setPassword(PasswordUtil.produceFinalPassword(editUserDto.getPassword(), passwordKey));
        }

        this.updateById(user);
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
        Map<String, Object> fieldData = editUserDto.getFieldData();
        List<UserField> userFieldList = userFieldService.list();
        for (UserField userField : userFieldList) {
            String key = userField.getKey();
            String str = MapUtil.getStr(fieldData, key);
            if (CharSequenceUtil.isBlank(str)) {
                continue;
            }

            if (CharSequenceUtil.equals(userField.getType(), FormTypeEnum.MULTI_SELECT.getValue())) {
                List<Object> list = MapUtil.get(fieldData, key, List.class);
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
        List<String> roleIds = editUserDto.getRoleIds();
        for (String roleId : roleIds) {
            UserRole entity = new UserRole();

            entity.setUserId(String.valueOf(userId));
            entity.setRoleId(roleId);

            userRoleService.save(entity);

        }

        userPostService.remove(QueryWrapper.create().eq(UserPost::getUserId, userId));

        //保存岗位
        List<String> postIds = editUserDto.getPostIds();
        for (String postId : postIds) {
            UserPost entity = new UserPost();

            entity.setUserId(String.valueOf(editUserDto.getId()));
            entity.setPostId(postId);

            userPostService.save(entity);

        }
        //处理标签
        userLabelService.remove(QueryWrapper.create().eq(UserLabel::getUserId, userId));
        List<List<String>> labelIds = editUserDto.getLabelIds();
        if (CollUtil.isNotEmpty(labelIds)) {
            for (List<String> labelId : labelIds) {
                UserLabel entity = new UserLabel();
                entity.setUserId(String.valueOf(editUserDto.getId()));
                entity.setLabelKey(labelId.get(1));
                entity.setLabelGroupKey(labelId.get(0));
                entity.setQueryLabelKey(CharSequenceUtil.format("{}{}{}", entity.getLabelGroupKey(), StringPool.PIPE,
                        entity.getLabelKey()));


                userLabelService.save(entity);
            }
        }


        return R.success();
    }


    /**
     * 查询本地数据库用户列表
     *
     * @param userQueryDto 查询参数
     * @return
     */
    @Override
    public PageResultDto<UserListDto> queryLocalList(UserQueryDto userQueryDto) {
        String queryDeptId = userQueryDto.getDeptId();

        List<String> queryDeptIdList = userQueryDto.getDeptIdList();

        QueryChain<User> userQueryChain = this.queryChain().select(USER.DEFAULT_COLUMNS).from(USER.as("u"))
                .like(User::getName, userQueryDto.getName(), CharSequenceUtil.isNotBlank(userQueryDto.getName()))
                .eq(User::getStatus, userQueryDto.getStatus(), userQueryDto.getStatus() != null)
                .orderBy(User::getStatus, false)
                .orderBy(User::getCreateTime, false);
        if (CharSequenceUtil.isNotBlank(userQueryDto.getKeywords())) {
            userQueryChain.and(USER.NAME.like(userQueryDto.getKeywords()).or(USER.PHONE.like(userQueryDto.getKeywords())));
        }

        if (CharSequenceUtil.isNotBlank(queryDeptId) || CollUtil.isNotEmpty(queryDeptIdList)) {
            userQueryChain.leftJoin(DEPT_USER.as("du")).on(DEPT_USER.USER_ID.eq(USER.ID));
            if (CharSequenceUtil.isNotBlank(queryDeptId)) {
                userQueryChain.eq(DeptUser::getDeptId, queryDeptId);
            }
            if (CollUtil.isNotEmpty(queryDeptIdList)) {
                userQueryChain.in(DeptUser::getDeptId, queryDeptIdList);

            }
        }
        //查询标签
        if(!StrUtil.hasBlank(userQueryDto.getLabelKey(),userQueryDto.getLabelGroupKey())){
            userQueryChain.leftJoin(USER_LABEL.as("ul"))
                    .on(USER_LABEL.USER_ID.eq(USER.ID))
                    .where(USER_LABEL.LABEL_KEY.eq(userQueryDto.getLabelKey()))
                    .and(USER_LABEL.LABEL_GROUP_KEY.eq(userQueryDto.getLabelGroupKey()))
            ;
        }
        Page<User> pageFlex = userQueryChain.page(new Page<>(userQueryDto.getPageNum(), userQueryDto.getPageSize()));

        List<UserListDto> userDtoList = new ArrayList<>();
        for (User user : pageFlex.getRecords()) {
            UserListDto userDto = new UserListDto();
            userDto.setId(String.valueOf(user.getId()));
            userDto.setParentId(String.valueOf(user.getParentId()));
            userDto.setName(user.getName());
            userDto.setAvatarUrl(user.getAvatarUrl());
            userDto.setStatus(user.getStatus());
            userDto.setPhone(user.getPhone());
            userDto.setEmail(user.getEmail());
            userDto.setTenantId(user.getTenantId());

            //获取部门数据
            List<DeptDto> deptDtoList = localDeptService.queryDeptList(userDto.getId());
            List<String> deptIdList = deptDtoList.stream().map(DeptDto::getId).toList();
            String deptName = deptDtoList.stream().map(DeptDto::getName).collect(Collectors.joining(","));

            userDto.setDeptName(deptName);
            userDto.setDeptIdList(deptIdList);


            userDtoList.add(userDto);
        }

        PageResultDto<UserListDto> pageResultDto = new PageResultDto<>();
        pageResultDto.setTotal(pageFlex.getTotalRow());
        pageResultDto.setRecords(userDtoList);

        return pageResultDto;
    }
}
