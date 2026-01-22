package cc.flyflow.inner.api.strategy;


import cc.flyflow.inner.api.api.CacheApi;
import cc.flyflow.inner.api.api.upms.*;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.*;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.cache.CacheUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.log.StaticLog;

import java.util.List;
import java.util.Map;
import java.util.Set;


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
    default R<Object> loadRemoteUser(String phone) {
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

        UserApi combinationGroupService = SpringUtil.getBean(UserApi.class);

        return combinationGroupService.queryUserListByDeptIdListAndRoleIdList(userQueryDto.getDeptIdList(),
                userQueryDto.getRoleIdList(), userQueryDto.getPostIdList(), userQueryDto.getLabelIdList());
    }

    /**
     * 根据用户id查询角色code集合
     *
     * @param userId
     * @return 角色编码集合
     */
    default List<String> loadRoleIdListByUserId(String userId) {

        UserApi userRoleService = SpringUtil.getBean(UserApi.class);

        return userRoleService.loadRoleIdListByUserId(userId);
    }

    /**
     * 根据用户id查询权限id
     *
     * @param userId
     * @return
     */
    default List<String> loadPermissionIdListByUserId(String userId) {
        UserApi userRoleService = SpringUtil.getBean(UserApi.class);
        return userRoleService.loadPermissionIdListByUserId(userId);
    }

    /**
     * 查询所有的权限
     *
     * @return
     */
    default List<String> loadAllPermissionIdList() {
        UserApi userApi = SpringUtil.getBean(UserApi.class);


        return userApi.loadAllPermissionIdList();
    }

    /**
     * 根据用户id查询岗位id
     *
     * @param userId
     * @return
     */
    default List<String> loadPostIdListByUserId(String userId) {
        UserApi userApi = SpringUtil.getBean(UserApi.class);

        return userApi.loadPostIdListByUserId(userId);
    }

    /**
     * 根据用户id查询所任部门主管的部门id集合
     * @param userId
     * @return
     */
    default List<String> loadDeptIdOfLeaderListByUserId(String userId) {
        UserApi userApi = SpringUtil.getBean(UserApi.class);

        return userApi.loadDeptIdOfLeaderListByUserId(userId);
    }

    /**
     * 获取用户的标签id集合
     *
     * @param userId 用户id
     * @return 第一个值是标签组id  第二个是标签id
     */
    default List<List<String>> loadLabelIdListByUserId(String userId) {
        UserApi userApi = SpringUtil.getBean(UserApi.class);

        return userApi.loadLabelIdListByUserId(userId);
    }


    /**
     * 获取所有的角色
     *
     * @return
     */
    default List<RoleDto> loadAllRole() {
        RoleApi roleApi = SpringUtil.getBean(RoleApi.class);


        return roleApi.loadAllRole();
    }

    /**
     * 获取所有的岗位
     *
     * @return
     */
    default List<PostDto> loadAllPost() {
        PostApi postApi = SpringUtil.getBean(PostApi.class);


        return postApi.loadAllPost();
    }

    /**
     * 加载所有的标签组
     *
     * @return
     */
    default List<LabelGroupDto> loadAllLabelGroup() {

        LabelGroupApi bean = SpringUtil.getBean(LabelGroupApi.class);
        return bean.loadAllLabelGroup();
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
        DeptApi bean = SpringUtil.getBean(DeptApi.class);


        return bean.loadAllDept(parentDeptId, tenantId);
    }

    /**
     * 查询上级部门 包含当前查询的部门
     *
     * @param deptId
     * @param tenantId
     * @return
     */
    default List<DeptDto> loadParentDept(String deptId, String tenantId) {
        DeptApi bean = SpringUtil.getBean(DeptApi.class);
        return bean.loadParentDept(deptId, tenantId);

    }

    /**
     * 获取下级部门列表 包括当前查询的部门
     *
     * @param deptId
     * @return
     */
    default List<DeptDto> loadChildDept(String deptId, Integer level, Integer maxLevel) {
        DeptApi bean = SpringUtil.getBean(DeptApi.class);

        return bean.loadChildDept(deptId, level, maxLevel);
    }

    /**
     * 批量查询下级部门
     *
     * @param deptIdList
     * @return
     */
    default List<DeptDto> batchLoadChildDept(List<String> deptIdList) {

        DeptApi bean = SpringUtil.getBean(DeptApi.class);

        return bean.batchLoadChildDept(deptIdList);
    }


    /**
     * 根据用户id获取用户
     *
     * @param userId
     * @param tenantId
     * @return
     */
    default UserDto getUser(String userId, String tenantId) {

        CacheApi cacheApi = SpringUtil.getBean(CacheApi.class);

        //放在缓存里 线程相关的
        String cacheKey = StrUtil.format("user_cache_{}_{}_{}", userId, StrUtil.blankToDefault(tenantId, TenantUtil.get()),Thread.currentThread().getId());
        Object o = cacheApi.get(cacheKey);
        if (o != null) {
            return (UserDto) o;
        }

        UserApi bean = SpringUtil.getBean(UserApi.class);

        UserDto userDto = bean.getUser(userId, tenantId);
        cacheApi.put(cacheKey,userDto);
        return userDto;


    }

    /**
     * 查询子级的用户id
     *
     * @param userId 用户id
     * @return
     */
    default List<String> getChildUserIdList(String userId) {
        UserApi bean = SpringUtil.getBean(UserApi.class);

        return bean.getChildUserIdList(userId);
    }

    /**
     * 批量获取用户
     *
     * @param userIdList
     * @param tenantId
     * @return
     */
    default Map<String, UserDto> batchGetUser(Set<String> userIdList, String tenantId) {

        UserApi bean = SpringUtil.getBean(UserApi.class);

        return bean.batchGetUser(userIdList, tenantId);
    }

    /**
     * 批量获取部门集合
     *
     * @param deptIdList 部门id集合
     * @return
     */
    default List<DeptDto> getDeptList(List<String> deptIdList) {
        DeptApi bean = SpringUtil.getBean(DeptApi.class);

        return bean.getDeptList(deptIdList);
    }


    /**
     * 根据名字或者部门id搜索用户
     *
     * @param name
     * @param deptId
     * @return
     */
    default List<UserDto> searchUser(String name, String deptId) {
        UserApi bean = SpringUtil.getBean(UserApi.class);

        return bean.searchUser(name, deptId);

    }


    /**
     * 查询用户属性
     *
     * @return
     */
    default List<UserFieldDto> queryUserFieldList() {
        UserFieldApi bean = SpringUtil.getBean(UserFieldApi.class);

        return bean.queryUserFieldList();
    }

    /**
     * 查询用户属性值
     *
     * @return
     */
    default Map<String, String> queryUserFieldData(String userId) {

        UserFieldApi bean = SpringUtil.getBean(UserFieldApi.class);

        return bean.queryUserFieldData(userId);
    }


    /**
     * 重新拉取数据
     * 现在用来钉钉同步数据使用 其他业务视情况决定是否启用
     */
    default void loadRemoteData() {

    }


    /**
     * 获取租户信息
     *
     * @param tenantId
     * @return
     */
    default TenantDto getTenant(String tenantId) {
        TenantApi bean = SpringUtil.getBean(TenantApi.class);


        return bean.getTenant(tenantId);

    }

    /**
     * 根据手机号查询用户所在的租户
     *
     * @param phone
     * @return
     */
    default List<TenantDto> queryUserTenantListByPhone(String phone) {
        TenantApi bean = SpringUtil.getBean(TenantApi.class);

        return bean.queryByPhone(phone);

    }

    /**
     * 查询字典类型
     *
     * @param keywords 关键字
     * @param dataType
     * @return
     */
    default List<DictTypeDto> queryDictTypeList(String keywords, String dataType) {
        DictTypeApi bean = SpringUtil.getBean(DictTypeApi.class);

        return bean.queryDictTypeList(keywords, dataType);
    }

    /**
     * 查询字典
     *
     * @param keywords 关键字
     * @param typeCode 字典类型编码
     * @return
     */
    default List<DictDto> queryDictList(String keywords, String typeCode) {
        DictApi bean = SpringUtil.getBean(DictApi.class);

        return bean.queryDictList(keywords, typeCode);
    }

    /**
     * 发送消息
     * 业务行对接消息
     *
     * @param messageDto
     */
    void sendMsg(MessageDto messageDto);


    /**
     * 获取代理人数据
     *
     * @param userIdSet
     * @param tenantId
     * @return key是被代理人  value是代理人
     */
    default Map<String, String> queryAgentUserMap(Set<String> userIdSet, String tenantId) {

        AgentUserApi bean = SpringUtil.getBean(AgentUserApi.class);

        return bean.queryAgentUserMap(userIdSet, tenantId);
    }

}
