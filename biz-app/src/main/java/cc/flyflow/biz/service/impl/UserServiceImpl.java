package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.entity.*;
import cc.flyflow.biz.mapper.UserMapper;
import cc.flyflow.biz.service.*;
import cc.flyflow.biz.utils.PinYinUtil;
import cc.flyflow.biz.vo.UserBizVO;
import cc.flyflow.biz.vo.UserListQueryVO;
import cc.flyflow.biz.vo.third.UserDtoExtension;
import cc.flyflow.common.constants.FormTypeEnum;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.PageResultDto;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.dto.third.UserQueryDto;
import cc.flyflow.common.utils.AvatarUtil;
import cc.flyflow.common.utils.JsonUtil;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.base.MPJBaseServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.File;
import java.util.*;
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
public class UserServiceImpl extends MPJBaseServiceImpl<UserMapper, User> implements IUserService {
    @Resource
    private IUserFieldDataService userFieldDataService;
    @Resource
    private IUserFieldService userFieldService;
    @Lazy
    @Resource
    private IRoleService roleService;
    @Resource
    private IUserRoleService userRoleService;
    @Resource
    private IMenuService menuService;


    @Value("${role.allPermission}")
    private Boolean allPermission;

    @PostConstruct
    public void init(){

        List<User> userList = this.lambdaQuery().isNull(User::getAvatarUrl).list();
        for (User user : userList) {
            File file = AvatarUtil.generateImg(user.getName());
            IFileService fileService = SpringUtil.getBean(IFileService.class);
            String url = fileService.save(FileUtil.readBytes(file), file.getName()).getData();
            file.delete();
            user.setAvatarUrl(url);
            this.updateById(user);
        }

    }

    /**
     * 修改密码
     *
     * @param user
     * @return
     */
    @Override
    public R password(User user) {

        this.lambdaUpdate().set(User::getPassword, user.getPassword()).eq(User::getId, user.getId()).update(new User());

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
     * 获取当前用户详细信息
     *
     * @return
     */
    @Override
    public R getCurrentUserDetail() {
        String userId = StpUtil.getLoginIdAsString();

        //User user = this.getById(userId);
        UserDto user = ApiStrategyFactory.getStrategy().getUser(userId);


        UserDtoExtension userDtoExtension = BeanUtil.copyProperties(user, UserDtoExtension.class);

        Set<String> roleKeySet = null;
        if (allPermission) {
            roleKeySet = roleService.list().stream().map(w -> w.getKey()).collect(Collectors.toSet());
        } else {
            roleKeySet = roleService.queryRoleKeyByUserId(userId).getData();
        }


        userDtoExtension.setRoles(roleKeySet);
        if (CollUtil.isNotEmpty(roleKeySet)) {
            userDtoExtension.setPerms(menuService.listRolePerms(roleKeySet).getData());

        } else {
            userDtoExtension.setPerms(new HashSet<>());
        }


        return R.success(userDtoExtension);
    }

    /**
     * 创建用户
     *
     * @param userBizVO
     * @return
     */
    @Override
    public R createUser(UserBizVO userBizVO) {

        String phone = userBizVO.getPhone();
        Long count = this.lambdaQuery().eq(User::getPhone, phone).count();
        if (count > 0) {
            return R.fail(StrUtil.format("手机号[{}]已注册", phone));
        }

        userBizVO.setPy(PinYinUtil.getFirstPinYin(userBizVO.getName()));
        userBizVO.setPinyin(PinYinUtil.getAllPinyin(userBizVO.getName()));
        userBizVO.setPassword("123456");
        this.save(userBizVO);

        //额外的字段
        Map<String, Object> fieldData = userBizVO.getFieldData();
        List<UserField> userFieldList = userFieldService.lambdaQuery().list();
        for (UserField userField : userFieldList) {
            String key = userField.getKey();
            String str = MapUtil.getStr(fieldData, key);
            if (StrUtil.isBlank(str)) {
                continue;
            }

            if (StrUtil.equals(userField.getType(), FormTypeEnum.MULTI_SELECT.getType())) {
                List list = MapUtil.get(fieldData, key, List.class);
                str = JsonUtil.toJSONString(list);
            }
            UserFieldData userFieldData = new UserFieldData();

            userFieldData.setUserId(userBizVO.getId());

            userFieldData.setData(str);
            userFieldData.setKey(key);
            userFieldDataService.save(userFieldData);

        }

        //保存角色
        List<String> roleIds = userBizVO.getRoleIds();
        for (String roleId : roleIds) {
            UserRole entity = new UserRole();

            entity.setUserId(String.valueOf(userBizVO.getId()));
            entity.setRoleId(roleId);

            userRoleService.save(entity);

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

        if (userBizVO.getParentId() != null) {
            if (userBizVO.getParentId().longValue() == userBizVO.getId().longValue()) {
                return R.fail("直属领导不能是用户自己");
            }
        }


        String phone = userBizVO.getPhone();
        Long count = this.lambdaQuery().eq(User::getPhone, phone).ne(User::getId, userBizVO.getId()).count();
        if (count > 0) {
            return R.fail(StrUtil.format("手机号[{}]已注册", phone));
        }

        userBizVO.setPy(PinYinUtil.getFirstPinYin(userBizVO.getName()));
        userBizVO.setPinyin(PinYinUtil.getAllPinyin(userBizVO.getName()));
        this.updateById(userBizVO);

        //删除所有的扩展字段
        LambdaQueryWrapper<UserFieldData> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserFieldData::getUserId, userBizVO.getId());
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

            if (StrUtil.equals(userField.getType(), FormTypeEnum.MULTI_SELECT.getType())) {
                List list = MapUtil.get(fieldData, key, List.class);
                str = JsonUtil.toJSONString(list);
            }
            UserFieldData userFieldData = new UserFieldData();

            userFieldData.setUserId(userBizVO.getId());

            userFieldData.setData(str);
            userFieldData.setKey(key);
            userFieldDataService.save(userFieldData);

        }
        //先删除用户角色
        LambdaQueryWrapper<UserRole> objectLambdaQueryWrapper = new LambdaQueryWrapper<>();
        userRoleService.remove(objectLambdaQueryWrapper.eq(UserRole::getUserId, userBizVO.getId()));
        //保存角色
        List<String> roleIds = userBizVO.getRoleIds();
        for (String roleId : roleIds) {
            UserRole entity = new UserRole();

            entity.setUserId(String.valueOf(userBizVO.getId()));
            entity.setRoleId(roleId);

            userRoleService.save(entity);

        }


        return R.success();
    }


    /**
     * 用户管理 查询用户列表
     *
     * @param userListQueryVO
     * @return
     */
    @Override
    public R queryList(UserListQueryVO userListQueryVO) {

        UserQueryDto userQueryDto = new UserQueryDto();
        userQueryDto.setDeptId(userListQueryVO.getDeptId());
        userQueryDto.setKeywords(userListQueryVO.getKeywords());
        userQueryDto.setStatus(userListQueryVO.getStatus());
        userQueryDto.setName(userListQueryVO.getName());
        userQueryDto.setDepIdList(userListQueryVO.getDepIdList());
        userQueryDto.setPageNum(userListQueryVO.getPageNum());
        userQueryDto.setPageSize(userListQueryVO.getPageSize());

        PageResultDto<UserDto> resultDto = ApiStrategyFactory.getStrategy().queryUserList(userQueryDto);
        return R.success(resultDto);

    }

    /**
     * 查询本地数据库用户列表
     *
     * @param userListQueryVO 查询参数
     * @return
     */
    @Override
    public PageResultDto<UserDto> queryLocalList(UserQueryDto userListQueryVO) {
        MPJLambdaWrapper<User> lambdaQueryWrapper = new MPJLambdaWrapper<User>()
                .selectAll(User.class)
                .selectAs(Dept::getName, UserBizVO::getDeptName)
                .leftJoin(Dept.class, Dept::getId, User::getDeptId)
                .like(StrUtil.isNotBlank(userListQueryVO.getName()), User::getName, userListQueryVO.getName())
                .in(CollUtil.isNotEmpty(userListQueryVO.getDepIdList()), User::getDeptId, userListQueryVO.getDepIdList())
                .eq(userListQueryVO.getDeptId() != null, User::getDeptId, userListQueryVO.getDeptId())
                .eq(userListQueryVO.getStatus() != null, User::getStatus, userListQueryVO.getStatus())
                .and(StrUtil.isNotBlank(userListQueryVO.getKeywords()),
                        k -> k.like(User::getName, userListQueryVO.getKeywords()).or().like(User::getPhone,
                                userListQueryVO.getKeywords())
                )
                .orderByDesc(User::getCreateTime);


        Page<UserBizVO> objectPage = this.selectJoinListPage(new Page<>(userListQueryVO.getPageNum(),
                userListQueryVO.getPageSize()), UserBizVO.class, lambdaQueryWrapper);
        List<UserBizVO> records = objectPage.getRecords();

        List<UserDto> userDtoList=new ArrayList<>();
        for (UserBizVO record : records) {
            UserDto userDto = new UserDto();
            userDto.setId(String.valueOf(record.getId()));
            userDto.setParentId(String.valueOf(record.getParentId()));
            userDto.setName(record.getName());
            userDto.setAvatarUrl(record.getAvatarUrl());
            userDto.setDeptId(String.valueOf(record.getDeptId()));
            userDto.setStatus(record.getStatus());
            userDto.setPhone(record.getPhone());
            userDto.setDeptName(record.getDeptName());


            userDtoList.add(userDto);
        }

        PageResultDto<UserDto> pageResultDto=new PageResultDto<>();
        pageResultDto.setTotal(objectPage.getTotal());
        pageResultDto.setRecords(userDtoList);

        return pageResultDto;
    }
}
