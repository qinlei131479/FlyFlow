package cc.flyflow.biz.api.impl;

import cc.flyflow.biz.api.ApiStrategy;
import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.utils.ApiHttpUtil;
import cc.flyflow.biz.utils.ThreadLocalBizUtil;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.StatusEnum;
import cc.flyflow.common.dto.LoginUrlDto;
import cc.flyflow.common.dto.third.*;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.TenantUtil;
import cn.dev33.satoken.stp.SaLoginModel;
import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.util.StrUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/10/21 17:29
 */
@ConditionalOnProperty(name = "api.ori", havingValue = FlyFlowConstant.AppPlatformClass.JEE_SITE, matchIfMissing = false)
@Component
@Slf4j
public class JeesiteApi implements ApiStrategy, InitializingBean {
    /**
     * 初始化数据,主要是针对钉钉 企微 和飞书 项目启动的时候初始化数据库数据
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
        String s = ApiHttpUtil.get(null, "/dept/getDeptRootId");
       return s;
    }

    /**
     * 根据部门id集合和角色id集合查询人员id集合
     *
     * @param userQueryDto 查询参数
     * @return
     */
    @Override
    public List<UserPropertyDto> queryUserPropertyList(UserQueryDto userQueryDto) {
        String s = ApiHttpUtil.post(userQueryDto
                , "/user/queryUserPropertyList");
        List<UserPropertyDto> responseDTO = JsonUtil.parseObject(s, new JsonUtil.TypeReference<List<UserPropertyDto>>() {
        });
        return responseDTO;
    }

    /**
     * 根据用户id查询角色id集合
     *
     * @param userId
     * @return
     */
    @Override
    public List<String> loadRoleIdListByUserId(String userId) {
        String s = ApiHttpUtil.get(Dict.create()
                        .set("userId",userId)
                , "/role/loadRoleIdListByUserId");
        List<String> list = JsonUtil.parseObject(s, new JsonUtil.TypeReference<List<String>>() {
        });
        return list;
    }

    /**
     * 根据用户id查询权限id
     *
     * @param userId
     * @return
     */
    @Override
    public List<String> loadPermissionIdListByUserId(String userId) {
        String s = ApiHttpUtil.get(Dict.create()
                        .set("userId",userId)
                , "/role/loadPermissionIdListByUserId");
        List<String> list = JsonUtil.parseObject(s, new JsonUtil.TypeReference<List<String>>() {
        });
        return list;
    }

    /**
     * 查询所有的权限
     *
     * @return
     */
    @Override
    public List<String> loadAllPermissionIdList() {
        String s = ApiHttpUtil.get(Dict.create()
                        .set("tenantId",TenantUtil.get())
                , "/role/loadAllPermissionIdList");
        List<String> list = JsonUtil.parseObject(s, new JsonUtil.TypeReference<List<String>>() {
        });
        return list;
    }

    /**
     * 根据用户id查询岗位id
     *
     * @param userId
     * @return
     */
    @Override
    public List<String> loadPostIdListByUserId(String userId) {
        String s = ApiHttpUtil.get(Dict.create()
                        .set("userId",userId)
                , "/post/loadPostIdListByUserId");
        List<String> list = JsonUtil.parseObject(s, new JsonUtil.TypeReference<List<String>>() {
        });
        return list;
    }

    /**
     * 获取用户的标签id集合
     *
     * @param userId 用户id
     * @return 第一个值是标签组id  第二个是标签id
     */
    @Override
    public List<List<String>> loadLabelIdListByUserId(String userId) {
        return Collections.emptyList();
    }

    /**
     * 获取所有的角色
     *
     * @return
     */
    @Override
    public List<RoleDto> loadAllRole() {
        String s = ApiHttpUtil.get(Dict.create()
                , "/role/loadAllRole");
        List<RoleDto> roleDtoList = JsonUtil.parseObject(s, new JsonUtil.TypeReference<List<RoleDto>>() {
        });
        return roleDtoList;
    }

    /**
     * 获取所有的岗位
     *
     * @return
     */
    @Override
    public List<PostDto> loadAllPost() {
        String s = ApiHttpUtil.get(Dict.create()
                , "/post/loadAllPost");
        List<PostDto> responseDTO = JsonUtil.parseObject(s, new JsonUtil.TypeReference<List<PostDto>>() {
        });
        return responseDTO;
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
     * 根据父级id获取所有的部门
     * 若父级id为空 则获取所有的部门
     *
     * @param parentDeptId 父级id
     * @param tenantId
     * @return
     */
    @Override
    public List<DeptDto> loadAllDept(String parentDeptId, String tenantId) {
        String s = ApiHttpUtil.get(Dict.create()
                        .set("parentDeptId",parentDeptId)
                , "/dept/loadAllDept");
        List<DeptDto> deptDtoList = JsonUtil.parseObject(s, new JsonUtil.TypeReference<List<DeptDto>>() {
        });
        return deptDtoList;
    }

    /**
     * 查询上级部门 包含当前查询的部门
     *
     * @param deptId
     * @param tenantId
     * @return
     */
    @Override
    public List<DeptDto> loadParentDept(String deptId, String tenantId) {
        String s = ApiHttpUtil.get(Dict.create()
                        .set("deptId",deptId)
                , "/dept/loadParentDept");
        List<DeptDto> deptDtoList = JsonUtil.parseObject(s, new JsonUtil.TypeReference<List<DeptDto>>() {
        });
        return deptDtoList;
    }

    /**
     * 获取下级部门列表 包括当前查询的部门
     *
     * @param deptId
     * @param level
     * @param maxLevel
     * @return
     */
    @Override
    public List<DeptDto> loadChildDept(String deptId, Integer level, Integer maxLevel) {
        String s = ApiHttpUtil.get(Dict.create()
                        .set("deptId",deptId)
                        .set("level",level)
                        .set("maxLevel",maxLevel)
                , "/dept/loadChildDept");
        List<DeptDto> deptDtoList = JsonUtil.parseObject(s, new JsonUtil.TypeReference<List<DeptDto>>() {
        });
        return deptDtoList;
    }

    /**
     * 批量查询下级部门
     *
     * @param deptIdList
     * @return
     */
    @Override
    public List<DeptDto> batchLoadChildDept(List<String> deptIdList) {
        String s = ApiHttpUtil.post(deptIdList
                , "/dept/batchLoadChildDept");
        List<DeptDto> responseDTO = JsonUtil.parseObject(s, new JsonUtil.TypeReference<List<DeptDto>>() {
        });
        return responseDTO;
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
        String s = ApiHttpUtil.get(Dict.create()
                .set("tenantId",tenantId)
                .set("userId",userId)
                , "/user/getUser");
        UserDto userDto = JsonUtil.parseObject(s, new JsonUtil.TypeReference<UserDto>() {
        });
        return userDto;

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
     * @param tenantId
     * @return
     */
    @Override
    public Map<String, UserDto> batchGetUser(Set<String> userIdList, String tenantId) {
        String s = ApiHttpUtil.post(userIdList
                , "/user/batchGetUser");
        Map<String, UserDto> userDtoMap = JsonUtil.parseObject(s, new JsonUtil.TypeReference<Map<String, UserDto>>() {
        });
        return userDtoMap;
    }

    /**
     * 批量获取部门集合
     *
     * @param deptIdList 部门id集合
     * @return
     */
    @Override
    public List<DeptDto> getDeptList(List<String> deptIdList) {
        String s = ApiHttpUtil.post(deptIdList
                , "/dept/getDeptList");
        List<DeptDto> deptDtos = JsonUtil.parseObject(s,
                new JsonUtil.TypeReference<List<DeptDto>>() {
        });
        return deptDtos;
    }

    /**
     * 根据名字或者部门id搜索用户
     *
     * @param name
     * @param deptId
     * @return
     */
    @Override
    public List<UserDto> searchUser(String name, String deptId) {
        String s = ApiHttpUtil.get(Dict.create()
                        .set("name",name)
                        .set("deptId",deptId)
                , "/user/searchUser");
        List<UserDto> responseDTO = JsonUtil.parseObject(s,
                new JsonUtil.TypeReference<List<UserDto>>() {
        });
        return responseDTO;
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
        return null;
    }

    /**
     * 查询用户属性
     *
     * @return
     */
    @Override
    public List<UserFieldDto> queryUserFieldList() {
        return Collections.emptyList();
    }

    /**
     * 查询用户属性值
     *
     * @param userId
     * @return
     */
    @Override
    public Map<String, String> queryUserFieldData(String userId) {
        return Collections.emptyMap();
    }

    /**
     * 重新拉取数据
     * 现在用来钉钉同步数据使用 其他业务视情况决定是否启用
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
        return null;
    }

    /**
     * 获取登录参数
     * 钉钉扫码登录使用
     * 其他业务视情况决定是否启用
     *
     * @param paramMap
     * @return
     */
    @Override
    public Object getLoginParam(Map<String, Object> paramMap) {
        return null;
    }

    /**
     * 获取租户信息
     *
     * @param tenantId
     * @return
     */
    @Override
    public TenantDto getTenant(String tenantId) {
        TenantDto tenantDto = new TenantDto();
        tenantDto.setTenantId(tenantId);
        tenantDto.setName("JeeSite租户");
        tenantDto.setStatus(StatusEnum.ENABLE.getValue().intValue());
//        tenantDto.setAdminId();
//        tenantDto.setAdminName();
//        tenantDto.setAdminPhone();
//        tenantDto.setCreateTime();
//        tenantDto.setUpdateTime();

        return tenantDto;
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
        String s = ApiHttpUtil.get(Dict.create().set("keywords",keywords).set("dataType",dataType), "/dict/queryDictTypeList");
        List<DictTypeDto> dictTypeDtoList = JsonUtil.parseObject(s,
                new JsonUtil.TypeReference<List<DictTypeDto>>() {
        });
        return dictTypeDtoList;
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
        String s = ApiHttpUtil.get(Dict.create().set("keywords",keywords).set("typeCode",typeCode), "/dict/queryDictList");
        List<DictDto> responseDTO = JsonUtil.parseObject(s,
                new JsonUtil.TypeReference<List<DictDto>>() {
                });
        return responseDTO;
    }

    /**
     * 发送消息
     * 业务行对接消息
     *
     * @param messageDto
     */
    @Override
    public void sendMsg(MessageDto messageDto) {

    }

    /**
     * 处理不同的登录
     *
     * @param request
     * @param response
     * @param handler
     */
    @Override
    public boolean handleLoginInterceptor(HttpServletRequest request, HttpServletResponse response, Object handler) {
        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();
        String tokenValue = tokenInfo.getTokenValue();
        String currentUserId = request.getHeader(FlyFlowConstant.UserAuthType.HEADER_USER_ID_KEY);

        if(StrUtil.isBlank(currentUserId)){
            loginError(response, "token无效");
            return false;
        }

        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(currentUserId, TenantUtil.get());
        if (userDto == null || userDto.getStatus() != StatusEnum.ENABLE.getValue().intValue()) {
            log.info("已登录 未查询到用户 地址:{}", request.getServletPath());
            //退出登录
            loginError(response, "通过登录的用户id未查询到数据库相对应的用户");
            return false;
        }
        //每次登录下 自动过期 为了鉴权用
        SaLoginModel loginModel = new SaLoginModel();
        loginModel.setToken(tokenValue);
        loginModel.setTimeout(5);
        StpUtil.login(currentUserId, loginModel);
        ThreadLocalBizUtil.putUserId(currentUserId);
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
    @Override
    public void handleLoginInterceptorAfterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception e) {
         StpUtil.logout();
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AppPlatformClass.JEE_SITE);
    }
}
