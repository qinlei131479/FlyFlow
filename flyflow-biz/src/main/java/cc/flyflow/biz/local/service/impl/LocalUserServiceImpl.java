package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.entity.*;
import cc.flyflow.biz.local.mapper.UserMapper;
import cc.flyflow.biz.local.service.*;
import cc.flyflow.biz.service.IFileService;
import cc.flyflow.biz.service.ITenantClearService;
import cc.flyflow.biz.utils.PinYinUtil;
import cc.flyflow.biz.vo.UserBizVO;
import cc.flyflow.common.constants.FormTypeEnum;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.dto.third.PageResultDto;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.dto.third.UserQueryDto;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.base.MPJBaseServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户表 服务实现类
 * </p>
 *
 * @author xiaoge
 * @since 2023-05-05
 */
@Service
public class LocalUserServiceImpl extends MPJBaseServiceImpl<UserMapper, User> implements ILocalUserService , ITenantClearService {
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

    /**
     * 清理租户数据
     */
    @Override
    public void clearTenant() {
        this.lambdaUpdate().remove();
    }
    @PostConstruct
    public void init() {

        //设置默认头像和密码

        ILocalTenantService tenantService = SpringUtil.getBean(ILocalTenantService.class);
        List<Tenant> tenantList = tenantService.lambdaQuery().list();
        for (Tenant tenant : tenantList) {
            TenantUtil.put(tenant.getTenantId());
            try {
                List<User> userList = this.lambdaQuery().and(w -> w.isNull(User::getPassword).or().isNull(User::getAvatarUrl)).list();
                for (User user : userList) {
                    if (StrUtil.isBlank(user.getAvatarUrl())) {

                        IFileService fileService = SpringUtil.getBean(IFileService.class);
                        String url = fileService.generateUserNameAvatar(user.getName()).getData();
                        user.setAvatarUrl(url);
                    }
                    if (StrUtil.isBlank(user.getPassword())) {
                        user.setPassword(SecureUtil.md5("123456"));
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
        String pwd = SecureUtil.md5(user.getPassword());
        this.lambdaUpdate().set(User::getPassword, pwd).eq(User::getId, user.getId()).update(new User());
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
        this.lambdaUpdate().set(User::getStatus, user.getStatus()).eq(User::getId, user.getId()).update(new User());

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
        if(StrUtil.isBlank(password)){
            password="123456";
        }

        String tenantId = userBizVO.getTenantId();
        String phone = userBizVO.getPhone();
        Long count = this.lambdaQuery()
                .eq(User::getPhone, phone)
                .eq(StrUtil.isNotBlank(tenantId), User::getTenantId, tenantId)
                .count();
        if (count > 0) {
            return R.fail(StrUtil.format("手机号[{}]已注册", phone));
        }
        List<String> deptIdList = userBizVO.getDeptIdList();
        if (CollUtil.isEmpty(deptIdList)) {
            return R.fail("请选择部门");
        }
        userBizVO.setPy(PinYinUtil.getFirstPinYin(userBizVO.getName()));
        userBizVO.setPinyin(PinYinUtil.getAllPinyin(userBizVO.getName()));

        String pwd = SecureUtil.md5(password);
        userBizVO.setPassword(pwd);

        //没有头像 默认生成一个头像
        if(StrUtil.isBlank(userBizVO.getAvatarUrl())){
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
        List<UserField> userFieldList = userFieldService.lambdaQuery()
                .eq(StrUtil.isNotBlank(tenantId), UserField::getTenantId, tenantId)
                .list();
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
        Long count = this.lambdaQuery().eq(User::getPhone, phone).ne(User::getId, userId).count();
        if (count > 0) {
            return R.fail(StrUtil.format("手机号[{}]已注册", phone));
        }

        userBizVO.setPy(PinYinUtil.getFirstPinYin(userBizVO.getName()));
        userBizVO.setPinyin(PinYinUtil.getAllPinyin(userBizVO.getName()));
        this.updateById(userBizVO);
        //处理部门
        deptUserService.lambdaUpdate().eq(DeptUser::getUserId, userId).remove();
        for (String s : deptIdList) {
            DeptUser deptUser = new DeptUser();
            deptUser.setUserId(String.valueOf(userId));
            deptUser.setDeptId(s);
            deptUserService.save(deptUser);
        }

        //删除所有的扩展字段
        LambdaQueryWrapper<UserFieldData> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserFieldData::getUserId, userId);
        userFieldDataService.remove(queryWrapper);

        //额外的字段
        Map<String, Object> fieldData = userBizVO.getFieldData();
        List<UserField> userFieldList = userFieldService.lambdaQuery().list();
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
        userRoleService.lambdaUpdate().eq(UserRole::getUserId, userId).remove();


        //保存角色
        List<String> roleIds = userBizVO.getRoleIds();
        for (String roleId : roleIds) {
            UserRole entity = new UserRole();

            entity.setUserId(String.valueOf(userId));
            entity.setRoleId(roleId);

            userRoleService.save(entity);

        }

        userPostService.lambdaUpdate().eq(UserPost::getUserId, userId).remove();

        //保存岗位
        List<String> postIds = userBizVO.getPostIds();
        for (String postId : postIds) {
            UserPost entity = new UserPost();

            entity.setUserId(String.valueOf(userBizVO.getId()));
            entity.setPostId(postId);

            userPostService.save(entity);

        }
        //处理标签
        userLabelService.lambdaUpdate().eq(UserLabel::getUserId, userId).remove();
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
        MPJLambdaWrapper<User> lambdaQueryWrapper = new MPJLambdaWrapper<User>()
                .selectAll(User.class)

                .like(StrUtil.isNotBlank(userListQueryVO.getName()), User::getName, userListQueryVO.getName())
                .eq(userListQueryVO.getStatus() != null, User::getStatus, userListQueryVO.getStatus())
                .and(StrUtil.isNotBlank(userListQueryVO.getKeywords()),
                        k -> k.like(User::getName, userListQueryVO.getKeywords()).or().like(User::getPhone,
                                userListQueryVO.getKeywords())
                )
                .orderByDesc(User::getStatus)
                .orderByDesc(User::getCreateTime);

        if (StrUtil.isNotBlank(queryVODeptId) || CollUtil.isNotEmpty(queryVODeptIdList)) {
            lambdaQueryWrapper.leftJoin(DeptUser.class, DeptUser::getUserId, User::getId);
            if (StrUtil.isNotBlank(queryVODeptId)) {
                lambdaQueryWrapper.eq(DeptUser::getDeptId, queryVODeptId);
            }
            if (CollUtil.isNotEmpty(queryVODeptIdList)) {
                lambdaQueryWrapper.in(DeptUser::getDeptId, queryVODeptIdList);
            }
        }


        Page<UserBizVO> objectPage = this.selectJoinListPage(new Page<>(userListQueryVO.getPageNum(),
                userListQueryVO.getPageSize()), UserBizVO.class, lambdaQueryWrapper);
        List<UserBizVO> records = objectPage.getRecords();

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
            List<DeptDto> deptDtoList = deptUserService.queryDeptList(userDto.getId());
            List<String> deptIdList = deptDtoList.stream().map(DeptDto::getId).collect(Collectors.toList());
            String deptName = deptDtoList.stream().map(DeptDto::getName).collect(Collectors.joining(","));

            userDto.setDeptName(deptName);
            userDto.setDeptIdList(deptIdList);


            userDtoList.add(userDto);
        }

        PageResultDto<UserDto> pageResultDto = new PageResultDto<>();
        pageResultDto.setTotal(objectPage.getTotal());
        pageResultDto.setRecords(userDtoList);

        return pageResultDto;
    }
}
