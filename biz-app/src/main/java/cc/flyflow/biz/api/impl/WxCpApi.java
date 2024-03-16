package cc.flyflow.biz.api.impl;

import cc.flyflow.biz.utils.WxCpHttpUtil;
import cc.flyflow.common.dto.third.*;
import cn.hutool.core.lang.Dict;
import cc.flyflow.biz.api.ApiStrategy;
import cc.flyflow.common.dto.LoginUrlDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.utils.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 企业微信对接api
 */
@Service
@Slf4j
public class WxCpApi implements ApiStrategy, InitializingBean {


    /**
     * 根据角色id集合获取拥有该角色的用户id集合
     *
     * @param roleIdList 角色id集合
     * @return
     */
    @Override
    public List<String> loadUserIdListByRoleIdList(List<String> roleIdList) {

        String post = WxCpHttpUtil.post(roleIdList, "/user/loadUserIdListByRoleIdList");
        return JsonUtil.parseObject(post, new JsonUtil.TypeReference<R<List<String>>>() {
        }).getData();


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
        String post = WxCpHttpUtil.post(userQueryDto, "/user/queryUserList");
        PageResultDto<UserDto> data = JsonUtil.parseObject(post, new JsonUtil.TypeReference<R<PageResultDto<UserDto>>>() {
        }).getData();
        return data;
    }

    /**
     * 根据用户id查询角色id集合
     *
     * @param userId
     * @return
     */
    @Override
    public List<String> loadRoleIdListByUserId(String userId) {
        String post = WxCpHttpUtil.get( "/user/loadRoleIdListByUserId?userId="+userId);
        return JsonUtil.parseObject(post, new JsonUtil.TypeReference<R<List<String>>>() {
        }).getData();
    }

    /**
     * 获取所有的角色
     *
     * @return
     */
    @Override
    public List<RoleDto> loadAllRole() {
        String post = WxCpHttpUtil.get("/role/all");
        return JsonUtil.parseObject(post, new JsonUtil.TypeReference<R<List<RoleDto>>>() {
        }).getData();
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
        String post = WxCpHttpUtil.post(deptIdList, "/user/loadUserIdListByDeptIdList");
        return JsonUtil.parseObject(post, new JsonUtil.TypeReference<R<List<String>>>() {
        }).getData();
    }

    /**
     * 获取所有的部门
     *
     * @return
     */
    @Override
    public List<DeptDto> loadAllDept(String parentDeptId) {
        String post = WxCpHttpUtil.get("/dept/all?deptId=" + (parentDeptId == null ? "" : parentDeptId));
        return JsonUtil.parseObject(post, new JsonUtil.TypeReference<R<List<DeptDto>>>() {
        }).getData();
    }

    /**
     * 根据部门获取部门下的用户集合
     *
     * @param deptId 部门id
     * @return
     */
    @Override
    public List<UserDto> loadUserByDept(String deptId) {
        String post = WxCpHttpUtil.get("/user/loadUserByDept?deptId=" + deptId);
        return JsonUtil.parseObject(post, new JsonUtil.TypeReference<R<List<UserDto>>>() {
        }).getData();
    }

    /**
     * 获取部门数据
     *
     * @param deptId
     * @return
     */
    @Override
    public DeptDto getDept(String deptId) {
        String post = WxCpHttpUtil.get("/dept/one?deptId=" + deptId);
        return JsonUtil.parseObject(post, new JsonUtil.TypeReference<R<DeptDto>>() {
        }).getData();
    }

    /**
     * 根据用户id获取用户
     *
     * @param userId
     * @return
     */
    @Override
    public UserDto getUser(String userId) {
        String post = WxCpHttpUtil.get("/user/one?userId=" + userId);
        return JsonUtil.parseObject(post, new JsonUtil.TypeReference<R<UserDto>>() {
        }).getData();
    }



    @Override
    public List<UserDto> searchUser(String name) {
        String post = WxCpHttpUtil.get("/user/searchUser?name=" + name);
        return JsonUtil.parseObject(post, new JsonUtil.TypeReference<R<List<UserDto>>>() {
        }).getData();
    }

    /**
     * 查询用户属性
     *
     * @return
     */
    @Override
    public List<UserFieldDto> queryUserFieldList() {
        String post = WxCpHttpUtil.get("/userField/list");
        return JsonUtil.parseObject(post, new JsonUtil.TypeReference<R<List<UserFieldDto>>>() {
        }).getData();
    }

    /**
     * 查询用户属性值
     *
     * @param userId
     * @return
     */
    @Override
    public Map<String, String> queryUserFieldData(String userId) {
        String post = WxCpHttpUtil.get("/userField/data?userId=" + userId);
        return JsonUtil.parseObject(post, new JsonUtil.TypeReference<R<Map<String, String>>>() {
        }).getData();
    }


    /**
     * 重新拉取数据
     */
    @Override
    public void loadRemoteData() {
        WxCpHttpUtil.post(new HashMap<>(), "/base/loadRemoteData");
    }

    /**
     * 获取登录地址
     *
     * @return
     */
    @Override
    public LoginUrlDto getLoginUrl() {
        String s = WxCpHttpUtil.get("/base/getLoginUrl");
        R<LoginUrlDto> r = JsonUtil.parseObject(s, new JsonUtil.TypeReference<R<LoginUrlDto>>() {
        });
        return r.getData();

    }

    /**
     * 获取登录参数
     *
     * @return
     */
    @Override
    public Object getLoginParam(String url) {
        String s = WxCpHttpUtil.post(Dict.create().set("url",url),"/base/getLoginParam");
        R r = JsonUtil.parseObject(s, new JsonUtil.TypeReference<R>() {
        });
        return r.getData();
    }

    /**
     * 发送消息
     *
     * @param messageDto
     */
    @Override
    public void sendMsg(MessageDto messageDto) {

        WxCpHttpUtil.post(messageDto,"/message/send");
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

        String s = WxCpHttpUtil.get("/user/getUserIdByCode?authCode=" + token);
        R<String> r = JsonUtil.parseObject(s, new JsonUtil.TypeReference<R<String>>() {
        });

        return r.getData();
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet("wxcp");
    }
}
