package cc.flyflow.core.utils;

import cc.flyflow.common.dto.*;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.dto.third.MessageDto;
import cc.flyflow.common.dto.third.UserFieldDto;
import cc.flyflow.common.dto.third.UserQueryDto;
import cc.flyflow.common.service.biz.IRemoteService;
import cc.flyflow.common.utils.HttpUtil;
import cn.hutool.extra.spring.SpringUtil;

import java.util.List;
import java.util.Map;

public class BizHttpUtil {








    /**
     * 节点开始事件
     *
     * @param nodeRecordParamDto
     */
    public static void startNodeEvent(ProcessInstanceNodeRecordParamDto nodeRecordParamDto) {

        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);
        R r = remoteService.startNodeEvent(nodeRecordParamDto);
        HttpUtil.checkResult(r);
    }


    /**
     * 节点结束事件
     *
     * @param nodeRecordParamDto
     */
    public static void endNodeEvent(ProcessInstanceNodeRecordParamDto nodeRecordParamDto) {
        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);
        R r = remoteService.endNodeEvent(nodeRecordParamDto);
        HttpUtil.checkResult(r);
    }

    /**
     * 节点取消事件
     *
     * @param nodeRecordParamDto
     */
    public static void cancelNodeEvent(ProcessInstanceNodeRecordParamDto nodeRecordParamDto) {
        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);
        R r = remoteService.cancelNodeEvent(nodeRecordParamDto);
        HttpUtil.checkResult(r);
    }

    /**
     * 查询部门列表
     *
     * @param deptIdList
     * @param tenantId
     */
    public static List<DeptDto> queryDeptList(List<String> deptIdList, String tenantId) {

        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);
        R<List<DeptDto>> listR = remoteService.queryDeptList(deptIdList);
        return listR.getData();
    }


    /**
     * 根据子流程节点的执行id查询对应的子流程流程实例id
     *
     * @param executionId
     * @param tenantId
     */
    public static List<String> querySubProcessInstanceIdByExecutionId(String executionId, String tenantId) {

        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);


        R<List<String>> listR = remoteService.querySubProcessInstanceIdByExecutionId(executionId);
        return listR.getData();
    }

    /**
     * 保存消息
     *
     * @param messageDto
     */
    public static void saveMessage(MessageDto messageDto) {
        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);
        R r = remoteService.saveMessage(messageDto);
        HttpUtil.checkResult(r);
    }

    /**
     * 流程结束事件
     *
     * @param processInstanceParamDto
     */
    public static void processEndEvent(ProcessInstanceParamDto processInstanceParamDto) {
        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);
        R r = remoteService.processEndEvent(processInstanceParamDto);
        HttpUtil.checkResult(r);
    }

    /**
     * 变量更新事件
     *
     * @param processInstanceVariableDto
     */
    public static void variableUpdatedEvent(ProcessInstanceVariableDto processInstanceVariableDto) {


        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);
        R r = remoteService.variableUpdatedEvent(processInstanceVariableDto);
        HttpUtil.checkResult(r);
    }

    /**
     * 流程开始事件
     *
     * @param processInstanceParamDto
     */
    public static void processStartEvent(ProcessInstanceRecordParamDto processInstanceParamDto) {

        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);
        R r = remoteService.processStartEvent(processInstanceParamDto);
        HttpUtil.checkResult(r);
    }

    /**
     * 根据角色id集合查询用户id集合
     *
     * @param roleIdList
     * @param tenantId
     */
    public static R<List<String>> queryUserIdListByRoleIdList(List<String> roleIdList, String tenantId) {

        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);
        return remoteService.queryUserIdListByRoleIdList(roleIdList);
    }

    /**
     * 根据岗位id集合查询用户id集合
     * @param postIdList
     * @param tenantId
     * @return
     */
    public static R<List<String>> queryUserIdListByPostIdList(List<String> postIdList, String tenantId) {

        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);
        return remoteService.queryUserIdListByPostIdList(postIdList);
    }

    /**
     * 根据角色id集合和部门id集合查询用户id集合
     *
     * @param roleIdList  角色id集合
     * @param deptIdList  部门id集合
     * @param postIdList
     * @param labelIdList
     * @param tenantId
     */
    public static R<List<String>> queryUserIdList(List<String> roleIdList,
                                                  List<String> deptIdList,
                                                  List<String> postIdList,
                                                  List<List<String>> labelIdList,
                                                  String tenantId) {

        UserQueryDto userQueryDto = new UserQueryDto();
        userQueryDto.setDeptIdList(deptIdList);
        userQueryDto.setRoleIdList(roleIdList);
        userQueryDto.setPostIdList(postIdList);
        userQueryDto.setLabelIdList(labelIdList);

        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);

        return remoteService.queryUserIdList(userQueryDto);
    }

    /**
     * 根据用户id查询角色id集合
     *
     * @param userId
     * @param tenantId
     */
    public static List<String> loadRoleIdListByUserId(String userId, String tenantId) {

        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);

        return remoteService.loadRoleIdListByUserId(userId).getData();

    }

    /**
     * 根据部门id集合查询所有的用户id集合
     *
     * @param deptIdList
     * @param tenantId
     */
    public static R<List<String>> queryUserIdListByDepIdList(List<String> deptIdList, String tenantId) {

        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);
        return remoteService.queryUserIdListByDepIdList(deptIdList);

    }
    /**
     * 根据标签id集合查询所有的用户id集合
     *
     * @param labelIdList
     * @param tenantId
     */
    public static R<List<String>> queryUserIdListByLabelIdList(List<List<String>> labelIdList, String tenantId) {

        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);
        return remoteService.queryUserIdListByLabelIdList(labelIdList);

    }

    /**
     * 查询上级部门
     *
     * @param deptId
     * @param tenantId
     */
    public static R<List<DeptDto>> queryParentDeptList(String deptId, String tenantId) {

        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);

        return remoteService.queryParentDeptList(deptId);

    }

    /**
     * 查询指定层级的上级部门
     *
     * @param deptId
     * @param tenantId
     */
    public static R<List<DeptDto>> queryParentDeptListAtFixLevel(String deptId, String tenantId,int level) {

        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);

        return remoteService.queryParentDeptListAtFixLevel(deptId,level);

    }
    /**
     * 查询一直到指定层级的上级部门
     *
     * @param deptId
     * @param tenantId
     */
    public static R<List<DeptDto>> queryParentDeptListAtUntilLevel(String deptId, String tenantId,int level) {

        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);

        return remoteService.queryParentDeptListAtUntilLevel(deptId,level);

    }
    /**
     * 查询一直到指定部门的上级部门
     *
     * @param deptId
     * @param tenantId
     */
    public static R<List<DeptDto>> queryParentDeptListAtUntilFixDeptId(String deptId, String tenantId,
                                                                       String targetDeptId) {

        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);

        return remoteService.queryParentDeptListAtUntilFixDeptId(deptId,targetDeptId);

    }

    /**
     * 查询根部门的指定层级的下级部门
     *
     * @param tenantId
     */
    public static R<List<DeptDto>> queryRootDeptChildDeptListAtFixLevel( String tenantId,int level) {

        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);

        return remoteService.queryRootDeptChildDeptListAtFixLevel(level);

    }


    /**
     * 查询指定部门的指定层级的下级部门
     *
     * @param tenantId
     */
    public static R<List<DeptDto>> queryChildDeptListAtFixLevel( String deptId,String tenantId,int level) {

        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);

        return remoteService.queryChildDeptListAtFixLevel(deptId,level);

    }

    /**
     * 查询根部门的一直到指定层级的下级部门
     *
     * @param tenantId
     */
    public static R<List<DeptDto>> queryRootDeptChildDeptListAtUntilLevel( String tenantId,int level) {

        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);

        return remoteService.queryRootDeptChildDeptListAtUntilLevel(level);

    }
    /**
     * 从当前部门id到指定的上级部门id的所以部门id集合
     *
     * @param tenantId
     */
    public static R<List<DeptDto>> queryParentDeptListFromDeptIdToRootLevel( String deptId,String tenantId,int level) {

        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);

        return remoteService.queryParentDeptListFromDeptIdToRootLevel(deptId,level);

    }

    /**
     * 查询指定部门的一直到指定层级的下级部门
     *
     * @param tenantId
     */
    public static R<List<DeptDto>> queryChildDeptListAtUntilLevel(String deptId, String tenantId,int level) {

        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);

        return remoteService.queryChildDeptListAtUntilLevel(deptId,level);

    }

    /**
     * 批量查询子级部门
     *
     * @param deptIdList
     * @param tenantId
     */
    public static R<Map<String, List<DeptDto>>> batchQueryChildDeptList(List<String> deptIdList, String tenantId) {

        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);

        return remoteService.batchQueryChildDeptList(deptIdList);


    }


    /**
     * 查询流程管理员
     *
     * @param flowId   流程id
     * @param tenantId
     */
    public static R<String> queryProcessAdmin(String flowId, String tenantId) {

        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);


        return remoteService.queryProcessAdmin(flowId);

    }

    /**
     * 查询流程设置
     *
     * @param flowId   流程id
     * @param tenantId
     */
    public static R<FlowSettingDto> queryProcessSetting(String flowId, String tenantId) {

        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);


        return remoteService.queryProcessSetting(flowId,tenantId);

    }

    /**
     * 查询流程
     *
     * @param flowId   流程id
     * @param tenantId
     */
    public static R<ProcessDto> queryProcess(String flowId, String tenantId) {

        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);


        return remoteService.queryProcess(flowId);

    }

    /**
     * 查询节点数据
     *
     * @param flowId
     * @param nodeId
     * @param tenantId
     * @return
     */
    public static R<String> queryNodeOriData(String flowId, String nodeId, String tenantId) {


        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);

        return remoteService.getNodeData(flowId, nodeId);
    }

    /**
     * 查询所有的用户信息
     *
     * @param userId
     * @param tenantId
     * @return
     */
    public static R<Map<String, Object>> queryUserInfo(String userId, String tenantId) {


        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);


        return remoteService.queryUserAllInfo(userId);
    }
    /**
     *  查询用户指定层级的上级
     *
     * @param userId
     * @param tenantId
     * @return
     */
    public static R<String> queryParentLeaderIdAtFixLevel(String userId,int level, String tenantId) {


        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);


        return remoteService.queryParentLeaderIdAtFixLevel(userId,level);
    }
    /**
     *  查询用户到指定层级的所有上级
     *
     * @param userId
     * @param tenantId
     * @return
     */
    public static R<List<String>> queryParentLeaderIdUntilFixLevel(String userId,int level, String tenantId) {


        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);


        return remoteService.queryParentLeaderIdUntilFixLevel(userId,level);
    }
    /**
     *  查询用户指定层级的下级
     *
     * @param userId
     * @param tenantId
     * @return
     */
    public static R<List<String>> queryChildIdListAtFixLevel(String userId,int level, String tenantId) {


        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);


        return remoteService.queryChildIdListAtFixLevel(userId,level);
    }
    /**
     *  查询用户到指定层级的所有下级
     *
     * @param userId
     * @param tenantId
     * @return
     */
    public static R<List<String>> queryChildIdListUntilFixLevel(String userId,int level, String tenantId) {


        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);


        return remoteService.queryChildIdListUntilFixLevel(userId,level);
    }

    /**
     * 查询配置的用户属性
     *
     * @return
     */
    public static R<List<UserFieldDto>> queryUseField(String tenantId) {


        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);

        return remoteService.queryUseField();
    }

    /**
     * 节点开始指派用户了
     *
     * @param processInstanceAssignUserRecordParamDto
     * @return
     */
    public static void createTaskEvent(ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto) {
        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);
        R r = remoteService.createTaskEvent(processInstanceAssignUserRecordParamDto);
        HttpUtil.checkResult(r);
    }


    /**
     * 任务完成事件
     *
     * @param processInstanceAssignUserRecordParamDto
     * @return
     */
    public static void taskCompletedEvent(ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto) {



        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);
        R r = remoteService.taskCompletedEvent(processInstanceAssignUserRecordParamDto);
        HttpUtil.checkResult(r);
    }

    /**
     * 任务结束事件
     *
     * @param processInstanceAssignUserRecordParamDto
     * @return
     */
    public static void taskEndEvent(ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto) {


        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);
        R r = remoteService.taskEndEvent(processInstanceAssignUserRecordParamDto);
        HttpUtil.checkResult(r);
    }


    /**
     * 保存抄送数据
     *
     * @param processCopyDto
     * @return
     */
    public static void saveCC(ProcessInstanceCopyDto processCopyDto) {
        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);
        R r = remoteService.saveCC(processCopyDto);
        HttpUtil.checkResult(r);

    }

    /**
     * 保存节点原始数据
     *
     * @param processNodeDataDto
     * @return
     */
    public static void saveNodeOriData(ProcessNodeDataDto processNodeDataDto) {
        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);
        R r = remoteService.saveNodeData(processNodeDataDto);
        HttpUtil.checkResult(r);
    }


    /**
     * 保存执行信息
     *
     * @param processInstanceExecutionDto
     * @return
     */
    public static void saveExecution(ProcessInstanceExecutionDto processInstanceExecutionDto) {
        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);
        R r = remoteService.saveExecution(processInstanceExecutionDto);
        HttpUtil.checkResult(r);
    }


}
