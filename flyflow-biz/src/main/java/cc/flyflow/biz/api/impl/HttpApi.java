package cc.flyflow.biz.api.impl;

import cc.flyflow.biz.api.ApiStrategy;
import cc.flyflow.biz.utils.ApiHttpUtil;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.LoginUrlDto;
import cc.flyflow.common.dto.PageQueryDto;
import cc.flyflow.common.dto.third.*;
import cc.flyflow.common.utils.JsonUtil;
import cn.hutool.core.lang.Dict;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 根据配置的地址对接接口实现
 */
@Service
@Slf4j
@ConditionalOnProperty(name = "api.ori", havingValue = FlyFlowConstant.AppPlatformClass.HTTP, matchIfMissing = false)
public class HttpApi implements ApiStrategy, InitializingBean {
    @Value("${login.captcha}")
    private Boolean captcha;

    /**
     * 初始化数据
     */
    @Override
    public void initData() {

    }

    /**
     * 获取部门的根节点id
     *
     * @return
     */
    @Override
    public String getDeptRootId() {
        String post = ApiHttpUtil.post(Dict.create(), "getDeptRootId");
        return post;
    }

    /**
     * 账号密码登录（若自动登录，就不用对接该接口）
     *
     * @param password 密码
     * @param account  账号
     * @return 用户id
     */
    @Override
    public String loginWeb(String password, String account) {
        String post = ApiHttpUtil.post(Dict.create().set("account", account).set("password", password), "login");
        return post;
    }

    /**
     * 根据部门id集合和角色id集合查询人员id集合
     *
     * @param userQueryDto 查询参数
     * @return
     */
    @Override
    public List<UserPropertyDto> queryUserPropertyList(UserQueryDto userQueryDto) {
        String post = ApiHttpUtil.post(userQueryDto, "userIdListByRoleIdListAndDeptIdList");
        return JsonUtil.parseArray(post, UserPropertyDto.class);
    }

    /**
     * 查询用户列表
     *
     * @param userQueryDto
     * @return
     */
    @Override
    public PageResultDto<UserDto> queryUserList(UserQueryDto userQueryDto) {
        String post = ApiHttpUtil.post(userQueryDto, "userList");
        return JsonUtil.parseObject(post, new JsonUtil.TypeReference<PageResultDto<UserDto>>() {
        });
    }

    /**
     * 根据用户id查询角色id集合
     *
     * @param userId
     * @return
     */
    @Override
    public List<String> loadRoleIdListByUserId(String userId) {
        String post = ApiHttpUtil.post(Dict.create().set("userId", userId), "roleIdListByUserId");
        return JsonUtil.parseArray(post, String.class);
    }

    /**
     * 根据用户id查询岗位id
     *
     * @param userId
     * @return
     */
    @Override
    public List<String> loadPostIdListByUserId(String userId) {
        String post = ApiHttpUtil.post(Dict.create().set("userId", userId), "postIdListByUserId");
        return JsonUtil.parseArray(post, String.class);
    }

    /**
     * 获取用户的标签id集合
     *
     * @param userId 用户id
     * @return 第一个值是标签组id  第二个是标签id
     */
    @Override
    public List<List<String>> loadLabelIdListByUserId(String userId) {
        String post = ApiHttpUtil.post(Dict.create().set("userId", userId), "labelIdListByUserId");
        return JsonUtil.parseObject(post,new JsonUtil.TypeReference<List<List<String>>>(){});
    }

    /**
     * 获取所有的角色
     *
     * @return
     */
    @Override
    public List<RoleDto> loadAllRole() {
        String post = ApiHttpUtil.post(Dict.create(), "roleAll");
        return JsonUtil.parseArray(post, RoleDto.class);
    }

    /**
     * 获取所有的岗位
     *
     * @return
     */
    @Override
    public List<PostDto> loadAllPost() {
        String post = ApiHttpUtil.post(Dict.create(), "postAll");
        return JsonUtil.parseArray(post, PostDto.class);
    }

    /**
     * 加载所有的标签组
     *
     * @return
     */
    @Override
    public List<LabelGroupDto> loadAllLabelGroup() {
        return Collections.emptyList();
    }

    /**
     * 获取所有的部门
     *
     * @return
     */
    @Override
    public List<DeptDto> loadAllDept(String parentDeptId) {
        String post = ApiHttpUtil.post(Dict.create().set("parentDeptId", parentDeptId), "deptListByParentDeptId");
        return JsonUtil.parseArray(post, DeptDto.class);
    }

    /**
     * 查询上级部门 包含当前查询的部门
     *
     * @param deptId
     * @return
     */
    @Override
    public List<DeptDto> loadParentDept(String deptId) {
        return Collections.emptyList();
    }

    /**
     * 获取下级部门列表 包括当前查询的部门
     *
     * @param deptId
     * @return
     */
    @Override
    public List<DeptDto> loadChildDept(String deptId,Integer level,Integer maxLevel) {
        return Collections.emptyList();
    }

    /**
     * 批量查询下级部门
     *
     * @param deptIdList
     * @return
     */
    @Override
    public List<DeptDto> batchLoadChildDept(List<String> deptIdList) {
        return Collections.emptyList();
    }

    /**
     * 根据部门获取部门下的用户集合
     *
     * @param deptId 部门id
     * @return
     */
    @Override
    public List<UserDto> loadUserByDept(String deptId) {
        String post = ApiHttpUtil.post(Dict.create().set("deptId", deptId), "userListByDeptId");
        return JsonUtil.parseArray(post, UserDto.class);
    }

    /**
     * 根据用户id获取用户
     *
     * @param userId
     * @param tenantId
     * @return
     */
    @Override
    public UserDto getUser(String userId, String tenantId) {
        String post = ApiHttpUtil.post(Dict.create().set("userId", userId), "userById");
        return JsonUtil.parseObject(post, UserDto.class);
    }

    /**
     * 查询子级的用户id
     *
     * @param userId 用户id
     * @return
     */
    @Override
    public List<String> getChildUserIdList(String userId) {
        return Collections.emptyList();
    }

    /**
     * 批量获取用户
     *
     * @param userIdList
     * @return
     */
    @Override
    public Map<String, UserDto> batchGetUser(Set<String> userIdList) {
        String post = ApiHttpUtil.post(Dict.create().set("userIdList", userIdList), "userByIdList");
        return JsonUtil.parseObject(post, new JsonUtil.TypeReference<Map<String,UserDto>>(){});
    }



    /**
     * 批量获取部门集合
     *
     * @param deptIdList 部门id集合
     * @return
     */
    @Override
    public List<DeptDto> getDeptList(List<String> deptIdList) {
        String post = ApiHttpUtil.post(Dict.create().set("deptIdList", deptIdList), "batchGetDept");
        return JsonUtil.parseArray(post, DeptDto.class);
    }

    @Override
    public List<UserDto> searchUser(String name) {
        String post = ApiHttpUtil.post(Dict.create().set("name", name), "userByName");
        return JsonUtil.parseArray(post, UserDto.class);
    }

    /**
     * 查询用户属性
     *
     * @return
     */
    @Override
    public List<UserFieldDto> queryUserFieldList() {
        String post = ApiHttpUtil.post(new HashMap<>(), "userFieldList");
        return JsonUtil.parseArray(post, UserFieldDto.class);
    }

    /**
     * 查询用户属性值
     *
     * @param userId
     * @return
     */
    @Override
    public Map<String, String> queryUserFieldData(String userId) {
        String post = ApiHttpUtil.post(Dict.create().set("userId", userId), "userFieldData");
        return JsonUtil.parseObject(post, new JsonUtil.TypeReference<Map<String, String>>() {
        });

    }


    /**
     * 重新拉取数据
     */
    @Override
    public void loadRemoteData() {

    }

    /**
     * 获取登录地址
     *
     * @return
     */
    @Override
    public LoginUrlDto getLoginUrl() {
        LoginUrlDto loginUrlDto = new LoginUrlDto();
        loginUrlDto.setInnerUrl(true);
        loginUrlDto.setUrl("/aplogin");
        loginUrlDto.setCaptcha(captcha);
        return loginUrlDto;
    }

    /**
     * 获取登录参数
     *
     * @return
     */
    @Override
    public Object getLoginParam(Map<String, Object> paramMap) {
        return new HashMap<>();
    }

    /**
     * 获取租户信息
     *
     * @param tenantId
     * @return
     */
    @Override
    public TenantDto getTenant(String tenantId) {
        return null;
    }

    /**
     * 根据手机号查询用户所在的租户
     *
     * @param phone
     * @return
     */
    @Override
    public List<TenantDto> queryUserTenantListByPhone(String phone) {
        return Collections.emptyList();
    }

    /**
     * 查询字典类型
     *
     * @param keywords 关键字
     * @param dataType
     * @return
     */
    @Override
    public List<DictTypeDto> queryDictTypeList(String keywords, String dataType) {
        return Collections.emptyList();
    }

    /**
     * 查询字典
     *
     * @param keywords 关键字
     * @param typeCode 字典类型编码
     * @return
     */
    @Override
    public List<DictDto> queryDictList(String keywords, String typeCode) {
        return Collections.emptyList();
    }

    /**
     * 分页查询租户列表
     *
     * @param pageQueryDto
     * @return
     */
    @Override
    public PageResultDto<TenantDto> queryTenantList(PageQueryDto pageQueryDto) {
        return null;
    }

    /**
     * 发送消息
     *
     * @param messageDto
     */
    @Override
    public void sendMsg(MessageDto messageDto) {
         ApiHttpUtil.post(messageDto, "messageNotify");

    }

    /**
     * 根据token获取用户id
     * 处理自动登录接口请求的
     * 若账号密码登录，不需要对接该接口
     *
     * @param token
     * @return
     */
    @Override
    public String getUserIdByToken(String token) {
        String post = ApiHttpUtil.post(Dict.create().set("token", token), "userIdByToken");
        return post;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AppPlatformClass.HTTP);
    }
}
