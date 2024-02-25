package com.cxygzl.biz.api.impl;

import com.cxygzl.biz.api.ApiStrategy;
import com.cxygzl.biz.utils.FsHttpUtil;
import com.cxygzl.common.dto.LoginUrlDto;
import com.cxygzl.common.dto.R;
import com.cxygzl.common.dto.third.*;
import com.cxygzl.common.utils.JsonUtil;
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
public class FsApi implements ApiStrategy, InitializingBean {


    /**
     * 根据角色id集合获取拥有该角色的用户id集合
     *
     * @param roleIdList 角色id集合
     * @return
     */
    @Override
    public List<String> loadUserIdListByRoleIdList(List<String> roleIdList) {

        String post = FsHttpUtil.post(roleIdList, "/remote/loadUserIdListByRoleIdList");
        return JsonUtil.parseObject(post, new JsonUtil.TypeReference<R<List<String>>>() {
        }).getData();


    }

    /**
     * 查询用户列表
     *
     * @param userQueryDto
     * @return
     */
    @Override
    public PageResultDto<UserDto> queryUserList(UserQueryDto userQueryDto) {
        String post = FsHttpUtil.post(userQueryDto, "/user/queryUserList");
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
        String post = FsHttpUtil.get( "/remote/loadRoleIdListByUserId?userId="+userId);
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
        String post = FsHttpUtil.get("/remote/loadAllRole");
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
        String post = FsHttpUtil.post(deptIdList, "/remote/loadUserIdListByDeptIdList");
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
        String post = FsHttpUtil.get("/remote/loadAllDept?deptId=" + (parentDeptId == null ? "" : parentDeptId));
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
        String post = FsHttpUtil.get("/remote/loadUserByDept?deptId=" + deptId);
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
        String post = FsHttpUtil.get("/remote/getDept?deptId=" + deptId);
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
        String post = FsHttpUtil.get("/remote/getUser?userId=" + userId);
        return JsonUtil.parseObject(post, new JsonUtil.TypeReference<R<UserDto>>() {
        }).getData();
    }

    /**
     * 根据手机号获取用户
     *
     * @param phone
     * @return
     */
    @Override
    public UserDto getUserByPhone(String phone) {
        String post = FsHttpUtil.get("/remote/getUserByPhone?phone=" + phone);
        return JsonUtil.parseObject(post, new JsonUtil.TypeReference<R<UserDto>>() {
        }).getData();
    }

    @Override
    public List<UserDto> searchUser(String name) {
        String post = FsHttpUtil.get("/remote/searchUser?name=" + name);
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
        String post = FsHttpUtil.get("/remote/queryUserFieldList");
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
        String post = FsHttpUtil.get("/remote/queryUserFieldData?userId=" + userId);
        return JsonUtil.parseObject(post, new JsonUtil.TypeReference<R<Map<String, String>>>() {
        }).getData();
    }

    /**
     * 创建流程
     *
     * @param processDto
     */
    @Override
    public void createProcess(CreateProcessDto processDto) {
        FsHttpUtil.post(processDto, "/remote/createProcess");
    }

    /**
     * 发起流程
     *
     * @param processDto
     */
    @Override
    public void startProcess(StartProcessDto processDto) {
        FsHttpUtil.post(processDto, "/remote/startProcess");

    }

    /**
     * 完成流程实例
     *
     * @param processInstanceParamDto
     */
    @Override
    public void completeProcessInstance(ProcessInstanceParamDto processInstanceParamDto) {
        FsHttpUtil.post(processInstanceParamDto, "/processInstance/complete");
    }

    /**
     * 终止流程
     *
     * @param processInstanceParamDto
     */
    @Override
    public void stopProcessInstance(ProcessInstanceParamDto processInstanceParamDto) {
        FsHttpUtil.post(processInstanceParamDto, "/processInstance/stop");
    }

    /**
     * 添加待办任务
     *
     * @param taskParamDtoList
     */
    @Override
    public void addWaitTask(List<TaskParamDto> taskParamDtoList) {
        FsHttpUtil.post(taskParamDtoList, "/processInstance/addWaitTask");
    }

    /**
     * 处理任务
     *
     * @param taskParamDtoList
     * @param taskType
     */
    @Override
    public void handleTask(List<TaskParamDto> taskParamDtoList, String taskType) {
        FsHttpUtil.post(taskParamDtoList, "/processInstance/handleTask/"+taskType);

    }

    /**
     * 重新拉取数据
     */
    @Override
    public void loadRemoteData() {
        FsHttpUtil.post(new HashMap<>(), "/remote/loadRemoteData");
    }

    /**
     * 获取登录地址
     *
     * @return
     */
    @Override
    public LoginUrlDto getLoginUrl() {
        String s = FsHttpUtil.get("/remote/getLoginUrl");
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
    public Object getLoginParam(Object object) {
        String s = FsHttpUtil.get("/remote/getLoginParam?url="+object);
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

        FsHttpUtil.post(messageDto,"/message/send");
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

        String s = FsHttpUtil.get("/user/getUserIdByCode?authCode=" + token);
        R<String> r = JsonUtil.parseObject(s, new JsonUtil.TypeReference<R<String>>() {
        });

        return r.getData();
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet("fs");
    }
}
