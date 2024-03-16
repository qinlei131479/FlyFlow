package cc.flyflow.biz.api.impl;

import cc.flyflow.biz.utils.ApiHttpUtil;
import cc.flyflow.common.dto.third.*;
import cn.hutool.core.lang.Dict;
import cc.flyflow.biz.api.ApiStrategy;
import cc.flyflow.common.dto.LoginUrlDto;
import cc.flyflow.common.utils.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *  根据配置的地址对接接口实现
 */
@Service
@Slf4j
public class HttpApi implements ApiStrategy, InitializingBean {


    /**
     * 根据角色id集合获取拥有该角色的用户id集合
     *
     * @param roleIdList 角色id集合
     * @return
     */
    @Override
    public List<String> loadUserIdListByRoleIdList(List<String> roleIdList) {
        String post = ApiHttpUtil.post(Dict.create().set("roleIdList",roleIdList), "userIdListByRoleIdList");
        return JsonUtil.parseArray(post,String.class);

    }

    /**
     * 根据部门id集合和角色id集合查询人员id集合
     *
     * @param userQueryDto 查询参数
     * @return
     */
    @Override
    public List<String> queryUserIdListByRoleIdListAndDeptIdList(UserQueryDto userQueryDto) {
        return null;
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
        return JsonUtil.parseObject(post,new JsonUtil.TypeReference<PageResultDto<UserDto>>(){});
    }

    /**
     * 根据用户id查询角色id集合
     *
     * @param userId
     * @return
     */
    @Override
    public List<String> loadRoleIdListByUserId(String userId) {
        String post = ApiHttpUtil.post(Dict.create().set("userId",userId), "roleIdListByUserId");
        return JsonUtil.parseArray(post,String.class);
    }

    /**
     * 获取所有的角色
     *
     * @return
     */
    @Override
    public List<RoleDto> loadAllRole() {
        String post = ApiHttpUtil.post(Dict.create(), "roleAll");
        return JsonUtil.parseArray(post,RoleDto.class);
    }

    /**
     * 根据部门id集合获取该部门下的用户id集合
     * 注意：直属部门，不包括子级及以下部门
     *
     * @param deptIdList 部门id集合
     * @return
     */
    @Override
    public List<String> loadUserIdListByDeptIdList(List<String> deptIdList) {
        String post = ApiHttpUtil.post(Dict.create().set("deptIdList",deptIdList), "userIdListByDeptIdList");
        return JsonUtil.parseArray(post,String.class);
    }

    /**
     * 获取所有的部门
     *
     * @return
     */
    @Override
    public List<DeptDto> loadAllDept(String parentDeptId) {
        String post = ApiHttpUtil.post(Dict.create().set("parentDeptId",parentDeptId), "deptListByParentDeptId");
        return JsonUtil.parseArray(post, DeptDto.class);
    }

    /**
     * 根据部门获取部门下的用户集合
     *
     * @param deptId 部门id
     * @return
     */
    @Override
    public List<UserDto> loadUserByDept(String deptId) {
        String post = ApiHttpUtil.post(Dict.create().set("deptId",deptId), "userListByDeptId");
        return JsonUtil.parseArray(post,UserDto.class);
    }

    /**
     * 根据用户id获取用户
     *
     * @param userId
     * @return
     */
    @Override
    public UserDto getUser(String userId) {
        String post = ApiHttpUtil.post(Dict.create().set("userId",userId), "userById");
        return JsonUtil.parseObject(post,UserDto.class);
    }

    /**
     * 获取部门数据
     *
     * @param deptId
     * @return
     */
    @Override
    public DeptDto getDept(String deptId) {
        String post = ApiHttpUtil.post(Dict.create().set("deptId",deptId), "deptById");
        return JsonUtil.parseObject(post,DeptDto.class);
    }


    @Override
    public List<UserDto> searchUser(String name) {
        String post = ApiHttpUtil.post(Dict.create().set("name",name), "userByName");
        return JsonUtil.parseArray(post,UserDto.class);
    }

    /**
     * 查询用户属性
     *
     * @return
     */
    @Override
    public List<UserFieldDto> queryUserFieldList() {
      return new ArrayList<>();
    }

    /**
     * 查询用户属性值
     *
     * @param userId
     * @return
     */
    @Override
    public Map<String, String> queryUserFieldData(String userId) {
        return new HashMap<>();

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
        LoginUrlDto loginUrlDto=new LoginUrlDto();
        loginUrlDto.setInnerUrl(true);
        loginUrlDto.setUrl("/404");
        return loginUrlDto;
    }

    /**
     * 获取登录参数
     *
     * @return
     */
    @Override
    public Object getLoginParam(String url) {
        return new HashMap<>();
    }

    /**
     * 发送消息
     *
     * @param messageDto
     */
    @Override
    public void sendMsg(MessageDto messageDto) {

    }

    /**
     * 根据token获取用户id
     * 处理登录接口请求的
     *
     * @param token
     * @return
     */
    @Override
    public String getUserIdByToken(String token) {
        String post = ApiHttpUtil.post(Dict.create().set("token",token), "userIdByToken");
        return post;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet("http");
    }
}
