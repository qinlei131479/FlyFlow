package cc.flyflow.biz.api;

import cc.flyflow.biz.service.IMenuService;
import cc.flyflow.common.dto.LoginUrlDto;
import cc.flyflow.common.dto.third.*;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.extra.spring.SpringUtil;

import java.util.ArrayList;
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
     * 策略注册方法
     *
     * @param key
     */
    default void afterPropertiesSet(String key) {
        ApiStrategyFactory.register(key, this);
    }

    /**
     * 获取部门的根节点id
     * @return
     */
    String getDeptRootId();


    /**
     * 根据部门id集合和角色id集合查询人员id集合
     *
     * @param userQueryDto 查询参数
     * @return
     */
    List<UserPropertyDto> queryUserPropertyList(UserQueryDto userQueryDto);

    /**
     * 根据用户id查询角色id集合
     *
     * @param userId
     * @return
     */
    List<String> loadRoleIdListByUserId(String userId);

    /**
     * 根据用户id查询权限id
     * @param userId
     * @return
     */
   default   List<String> loadPermissionIdListByUserId(String userId){
       List<String> strings = ApiStrategyFactory.getStrategy().loadRoleIdListByUserId(userId);
       if(CollUtil.isEmpty(strings)){
           return new ArrayList<>();
       }
       IMenuService menuService = SpringUtil.getBean(IMenuService.class);
       Set<String> data = menuService.listRolePerms(CollUtil.newHashSet(strings)).getData();
       return CollUtil.newArrayList(data);
   }

    /**
     * 根据用户id查询岗位id
     * @param userId
     * @return
     */
    List<String> loadPostIdListByUserId(String userId);

    /**
     * 获取用户的标签id集合
     * @param userId 用户id
     * @return 第一个值是标签组id  第二个是标签id
     */
    List<List<String>> loadLabelIdListByUserId(String userId);


    /**
     * 获取所有的角色
     *
     * @return
     */
    List<RoleDto> loadAllRole();

    /**
     * 获取所有的岗位
     * @return
     */
    List<PostDto> loadAllPost();

    /**
     * 加载所有的标签组
     * @return
     */
    List<LabelGroupDto> loadAllLabelGroup();



    /**
     * 根据父级id获取所有的部门
     * 若父级id为空 则获取所有的部门
     *
     * @param parentDeptId 父级id
     * @return
     */
    List<DeptDto> loadAllDept(String parentDeptId);

    /**
     * 查询上级部门 包含当前查询的部门
     * @param deptId
     * @return
     */
    List<DeptDto> loadParentDept(String deptId);

    /**
     * 获取下级部门列表 包括当前查询的部门
     * @param deptId
     * @return
     */
    List<DeptDto> loadChildDept(String deptId,Integer level,Integer maxLevel);

    /**
     * 批量查询下级部门
     * @param deptIdList
     * @return
     */
    List<DeptDto> batchLoadChildDept(List<String> deptIdList);


    /**
     * 根据用户id获取用户
     *
     * @param userId
     * @param tenantId
     * @return
     */
    UserDto getUser(String userId,String tenantId);

    /**
     * 查询子级的用户id
     * @param userId 用户id
     * @return
     */
    List<String> getChildUserIdList(String userId);

    /**
     * 批量获取用户
     * @param userIdList
     * @return
     */
    Map<String,UserDto> batchGetUser(Set<String> userIdList);

    /**
     * 批量获取部门集合
     *
     * @param deptIdList 部门id集合
     * @return
     */
    List<DeptDto> getDeptList(List<String> deptIdList);



    /**
     * 根据名字或者部门id搜索用户
     *
     * @param name
     * @param deptId
     * @return
     */
    List<UserDto> searchUser(String name, String deptId);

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
    List<UserFieldDto> queryUserFieldList();

    /**
     * 查询用户属性值
     *
     * @return
     */
    Map<String, String> queryUserFieldData(String userId);






    /**
     * 重新拉取数据
     * 现在用来钉钉同步数据使用 其他业务视情况决定是否启用
     */
    void loadRemoteData();

    /**
     * 获取登录地址
     *
     * @return
     */
    LoginUrlDto getLoginUrl();

    /**
     * 获取登录参数
     * 钉钉扫码登录使用
     * 其他业务视情况决定是否启用
     *
     * @return
     */
    Object getLoginParam(Map<String, Object> paramMap);

    /**
     * 获取租户信息
     * @param tenantId
     * @return
     */
    TenantDto getTenant(String tenantId);

    /**
     * 根据手机号查询用户所在的租户
     * @param phone
     * @return
     */
    List<TenantDto> queryUserTenantListByPhone(String phone);

    /**
     * 查询字典类型
     *
     * @param keywords 关键字
     * @param dataType
     * @return
     */
    List<DictTypeDto> queryDictTypeList(String keywords,String dataType);

    /**
     * 查询字典
     * @param keywords 关键字
     * @param typeCode 字典类型编码
     * @return
     */
    List<DictDto> queryDictList(String keywords,String typeCode);

    /**
     * 发送消息
     * 业务行对接消息
     *
     * @param messageDto
     */
    void sendMsg(MessageDto messageDto);
}
