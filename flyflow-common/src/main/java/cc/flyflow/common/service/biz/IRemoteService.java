
package cc.flyflow.common.service.biz;

import cc.flyflow.common.dto.*;
import cc.flyflow.common.dto.ProcessInstanceParamDto;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.processinstance.BuildDataTitleParamDto;
import cc.flyflow.common.dto.sign_contract.ProcessInstanceSignContractUserRecordDto;
import cc.flyflow.common.dto.sign_contract.SignContractTaskParam;
import cc.flyflow.common.dto.task.ProcessInstanceAssignUserExceptionRecordParamDto;
import cc.flyflow.common.dto.third.*;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 远程调用的接口
 */
public interface IRemoteService {
    /**
     * 查询业务关联表的经办人
     *
     * @param bizCode
     * @param userIdList
     * @return
     */
    R<List<String>> queryPeopleRelationBizHandleUserIdList(String bizCode, List<String> userIdList);

    /**
     * 查询业务关联的参与人
     *
     * @param bizCode
     * @param userIdList
     * @return
     */
    R<List<String>> queryPeopleRelationBizJoinUserIdList(String bizCode, List<String> userIdList);

    /**
     * 根据用户id查询角色id集合
     *
     * @param userId
     * @return
     */
    R<List<String>> loadRoleIdListByUserId(String userId);

    /**
     * 根据部门id获取部门列表
     *
     * @param deptIdList
     * @return
     */
    R<List<DeptDto>> queryDeptList(List<String> deptIdList);

    /**
     * 保存待办任务
     *
     * @param messageDto
     * @return
     */
    R<Object> sendMessage(MessageDto messageDto);

    /**
     * 添加人员异常记录
     *
     * @param processInstanceAssignUserExceptionRecordParamDto
     * @return
     */
    R<Object> addAssignUserExceptionRecord(ProcessInstanceAssignUserExceptionRecordParamDto processInstanceAssignUserExceptionRecordParamDto);


    /**
     * 根据角色id集合查询用户id集合
     *
     * @param roleIdList
     * @return
     */
    R<List<UserPropertyDto>> queryUserPropertyListByRoleIdList(List<String> roleIdList);

    /**
     * 根据岗位id集合查询用户id集合
     *
     * @param postIdList
     * @return
     */
    R<List<UserPropertyDto>> queryUserPropertyListByPostIdList(List<String> postIdList);

    /**
     * 根据用户id查询上级部门列表
     *
     * @param userQueryDto
     * @return
     */
    R<List<UserPropertyDto>> queryUserPropertyList(UserQueryDto userQueryDto);

    /**
     * 保存抄送
     *
     * @param copyDto
     * @return
     */
    R<Map<String, String>> saveCC(ProcessInstanceCopyDto copyDto);


    /**
     * 检查是否是所有的父级
     *
     * @param checkParentDto
     * @return
     */
    R<Boolean> checkIsAllParent(CheckParentDto checkParentDto);

    /**
     * 根据部门id集合查询用户id集合
     *
     * @param deptIdList
     * @return
     */
    R<List<UserPropertyDto>> queryUserPropertyListByDeptIdList(List<String> deptIdList);

    /**
     * 检查是否是所有的子级
     *
     * @param checkChildDto
     * @return
     */
    R<Boolean> checkIsAllChild(CheckChildDto checkChildDto);

    /**
     * 获取用户的信息-包括扩展字段
     *
     * @param userId
     * @return
     */
    R<Map<String, Object>> queryUserAllInfo(String userId);
    R<UserDto> queryUserInfo(String userId);

    /**
     * 查询代理人细腻系
     * @param userIdSet
     * @param tenantId
     * @return
     */
    R<Map<String, String>> queryAgentUserMap(Set<String> userIdSet, String tenantId);
    /**
     * 根据子流程节点的执行id查询对应的子流程流程实例id
     *
     * @param executionId 子流程的节点执行id
     * @return
     */
    R<List<String>> querySubProcessInstanceIdByExecutionId(String executionId);

    /**
     * 查询用户属性配置
     *
     * @return
     */
    R<List<UserFieldDto>> queryUseField();


    /**
     * 查询上级部门
     *
     * @param deptId
     * @return
     */
    R<List<DeptDto>> queryParentDeptList(String deptId);

    /**
     * 查询指定的上级部门
     *
     * @param deptId 起点部门id
     * @param level  指定层级
     * @return
     */
    R<List<DeptDto>> queryParentDeptListAtFixLevel(String deptId, int level);

    /**
     * 查询指定层级的直属领导
     *
     * @param userId
     * @param level
     * @return
     */
    R<String> queryParentLeaderIdAtFixLevel(String userId, int level);

    /**
     * 根据标签id集合查询用户id集合
     *
     * @param labelIdList
     * @return
     */
    R<List<UserPropertyDto>> queryUserPropertyListByLabelIdList(List<List<String>> labelIdList);

    /**
     * 查询到指定层级的所有直属领导
     *
     * @param userId
     * @param level
     * @return
     */
    R<List<String>> queryParentLeaderIdUntilFixLevel(String userId, int level);

    /**
     * 查询指定子级人员
     *
     * @param userId
     * @param level
     * @return
     */
    R<List<String>> queryChildIdListAtFixLevel(String userId, int level);

    /**
     * 查询子级人员 直到指定层级
     *
     * @param userId
     * @param level
     * @return
     */
    R<List<String>> queryChildIdListUntilFixLevel(String userId, int level);

    /**
     * 查询上级部门  直到level
     *
     * @param deptId
     * @param level
     * @return
     */
    R<List<DeptDto>> queryParentDeptListAtUntilLevel(String deptId, int level);

    /**
     * 从指定部门id到根节点的指定层级的部门id集合
     *
     * @param deptId
     * @param level
     * @return
     */
    R<List<DeptDto>> queryParentDeptListFromDeptIdToRootLevel(String deptId, int level);

    /**
     * 从当前部门id到指定的上级部门id的所以部门id集合
     *
     * @param deptId
     * @param targetDeptId
     * @return
     */
    R<List<DeptDto>> queryParentDeptListAtUntilFixDeptId(String deptId, String targetDeptId);

    /**
     * 从指定部门向上找到根部门倒数的层级
     *
     * @param deptId
     * @param level
     * @return
     */
    R<DeptDto> queryParentDeptListAtRootDescFixLevel(String deptId, int level);

    /**
     * 查询指定部门的下级部门id
     *
     * @param deptId 起点部门id
     * @param level  层级
     * @return
     */
    R<List<DeptDto>> queryChildDeptListAtFixLevel(String deptId, int level);

    /**
     * 查询根节点 子级的指定层级部门
     *
     * @param level
     * @return
     */
    R<List<DeptDto>> queryRootDeptChildDeptListAtFixLevel(int level);

    /**
     * 查询指定部门的下级部门id，所有《=level的都包含
     *
     * @param deptId
     * @param level
     * @return
     */
    R<List<DeptDto>> queryChildDeptListAtUntilLevel(String deptId, int level);

    /**
     * 查询根部门的下级部门id，所有《=level的都包含
     *
     * @param level
     * @return
     */
    R<List<DeptDto>> queryRootDeptChildDeptListAtUntilLevel(int level);

    /**
     * 批量获取用户信息
     *
     * @param userIdList
     * @return
     */
    R<Map<String, UserDto>> batchQueryUserList(List<String> userIdList);


    /**
     * 批量获取部门的下级部门
     *
     * @param deptIdList 部门id集合
     * @return
     */
    R<Map<String, List<DeptDto>>> batchQueryChildDeptList(List<String> deptIdList);


    /**
     * 开始节点事件
     *
     * @param recordParamDto
     * @return
     */
    R<Object> startNodeEvent(ProcessInstanceNodeRecordParamDto recordParamDto);


    /**
     * 流程创建了
     *
     * @param processInstanceRecordParamDto
     * @return
     */
    R<Object> processStartEvent(ProcessInstanceRecordParamDto processInstanceRecordParamDto);

    /**
     * 激活流程实例
     *
     * @param processInstanceId
     * @return
     */
    R<Object> activeProcessInstanceId(String processInstanceId);

    /**
     * 挂起流程实例
     *
     * @param processInstanceId
     * @return
     */
    R<Object> suspendProcessInstanceId(String processInstanceId);

    /**
     * 完成节点事件
     *
     * @param recordParamDto
     * @return
     */
    R<Object> endNodeEvent(ProcessInstanceNodeRecordParamDto recordParamDto);

    /**
     * 节点取消
     *
     * @param recordParamDto
     * @return
     */
    R<Object> cancelNodeEvent(ProcessInstanceNodeRecordParamDto recordParamDto);

    /**
     * 开始设置执行人
     *
     * @param processInstanceAssignUserRecordParamDto
     * @return
     */
    R<Object> createTaskEvent(ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto);

    /**
     * 添加一个取消的任务--主要场景是节点审批人和发起人一致 不处理 但是要显示
     *
     * @param processInstanceAssignUserRecordParamDto
     * @return
     */
    R<Object> addCanceledTask(ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto);

    /**
     * 任务结束事件
     *
     * @param processInstanceAssignUserRecordParamDto
     * @return
     */
    R<Object> taskCompletedEvent(ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto);

    /**
     * 任务结束
     *
     * @param processInstanceAssignUserRecordParamDto
     * @return
     */
    R<Object> taskEndEvent(ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto);


    /**
     * 实例结束
     *
     * @param processInstanceParamDto
     * @return
     */
    R<Object> processEndEvent(ProcessInstanceParamDto processInstanceParamDto);

    /**
     * 变量修改了事件
     *
     * @param processInstanceVariableDto 流程实例变量对象
     * @return
     */
    R<Object> variableUpdatedEvent(ProcessInstanceVariableDto processInstanceVariableDto);


    /**
     * 查询流程管理员
     *
     * @param flowId
     * @return
     */
    R<String> queryProcessAdmin(String flowId);

    /**
     * 查询流程管理员
     *
     * @param flowId
     * @return
     */
    R<NodeUser> queryProcessAdminNodeUser(String flowId);

    /**
     * 查询流程设置
     *
     * @param flowId
     * @param tenantId
     * @return
     */
    R<FlowSettingDto> queryProcessSetting(String flowId, String tenantId);

    /**
     * 查询流程数据
     *
     * @param flowId
     * @return
     */
    R<ProcessDto> queryProcess(String flowId);

    /**
     * 保存流程节点数据
     *
     * @param paramDataDto
     * @return
     */
    R<Object> saveParamData(ParamDataDto paramDataDto);

    /**
     * 根据条件组key查询 所有内容
     *
     * @param paramGroupKey
     * @param tenantId
     * @return
     */
    R<List<ParamDataDto>> queryParamListByGroupKey(String paramGroupKey, String tenantId);

    /***
     * 获取节点数据
     * @param flowId
     * @param nodeId
     * @param tenantId
     * @return
     */
    R<String> getParamValue(String flowId, String nodeId, String tenantId);


    /**
     * 查询执行人id --审批节点策略里用到了
     *
     * @param assignUserParamDto
     * @return
     */
    R<List<String>> queryAssignUserIdList(AssignUserParamDto assignUserParamDto);

    /**
     * 查询所有的租户id
     *
     * @return
     */
    R<List<String>> queryAllTenantIdList();

    /**
     * 根据当前日期计算多少个工作日之后的日期
     *
     * @param day
     * @return
     */
    R<Date> getDueDateFromNow(int day, Date startDate);

    /**
     * 构建数据标题
     *
     * @param buildDataTitleParamDto
     * @return
     */
    R<String> buildProcessInstanceDataTitle(BuildDataTitleParamDto buildDataTitleParamDto);

    /**
     * 保存用户签署记录
     * @param processInstanceSignContractUserRecordDtoList
     * @return
     */
    R<Object> saveSignContractUserRecordList(List<ProcessInstanceSignContractUserRecordDto> processInstanceSignContractUserRecordDtoList);

    /**
     * 记录签署合同任务数据 并返回签署类型
     * @param signContractTaskParam
     * @return
     */
    R<String> saveSignContractTaskDataAndReturnSealType(SignContractTaskParam signContractTaskParam);

    /**
     * 根据印章类型 查询印章管理员
     */
    R<String> querySealAdministrator(String sealType);

}
