package cc.flyflow.flowable.utils;

import cc.flyflow.inner.api.api.biz.BizApi;
import cc.flyflow.inner.api.api.cert.CorpCertApi;
import cc.flyflow.inner.api.api.contract.ContractApi;
import cc.flyflow.inner.api.api.contract.ContractNodeUserApi;
import cc.flyflow.inner.api.api.upms.WorkDateApi;
import cc.flyflow.inner.api.dto.ProcessInstanceSignContractUserRecordDto;
import cc.flyflow.inner.api.dto.request.AssignUserParamDto;
import cc.flyflow.inner.api.dto.request.contract.SignContractTaskParam;
import cc.flyflow.inner.api.dto.request.core.SignContractFinishedParam;
import cc.flyflow.inner.api.utils.HttpUtil;
import cc.flyflow.outer.api.dto.*;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.processinstance.BuildDataTitleParamDto;
import cc.flyflow.outer.api.dto.task.ProcessInstanceAssignUserExceptionRecordParamDto;
import cc.flyflow.outer.api.dto.third.*;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class BizHttpUtil {


    private static boolean addTenantIdToThreadLocal(String tenantId) {
        String s = TenantUtil.get();
        if (CharSequenceUtil.equals(s, TenantUtil.getDefaultTenantId()) && CharSequenceUtil.isNotBlank(tenantId)) {
            TenantUtil.put(tenantId);
            return true;
        }
        return false;
    }


    /**
     * 查询执行人id --审批节点策略里用到了
     *
     * @param assignUserParamDto
     * @return
     */
    public static List<String> queryAssignUserIdList(AssignUserParamDto assignUserParamDto, String tenantId) {

        return TenantUtil.setAndReverse(tenantId, () -> {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);
            R<List<String>> r = remoteService.queryAssignUserIdList(assignUserParamDto);
            HttpUtil.checkResult(r);
            return r.getData();
        });

    }


    /**
     * 节点开始事件
     *
     * @param nodeRecordParamDto
     * @param tenantId
     */
    public static void startNodeEvent(ProcessInstanceNodeRecordParamDto nodeRecordParamDto, String tenantId) {
        TenantUtil.setAndReverse(tenantId, () -> {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);
            R<Object> r = remoteService.startNodeEvent(nodeRecordParamDto);
            HttpUtil.checkResult(r);
        });

    }


    /**
     * 节点结束事件
     *
     * @param nodeRecordParamDto
     * @param tenantId
     */
    public static void endNodeEvent(ProcessInstanceNodeRecordParamDto nodeRecordParamDto, String tenantId) {


        TenantUtil.setAndReverse(tenantId, () -> {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);
            R<Object> r = remoteService.endNodeEvent(nodeRecordParamDto);
            HttpUtil.checkResult(r);
        });

    }

    /**
     * 节点取消事件
     *
     * @param nodeRecordParamDto
     * @param tenantId
     */
    public static void cancelNodeEvent(ProcessInstanceNodeRecordParamDto nodeRecordParamDto, String tenantId) {
        TenantUtil.setAndReverse(tenantId, () -> {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);
            R<Object> r = remoteService.cancelNodeEvent(nodeRecordParamDto);
            HttpUtil.checkResult(r);
        });
    }


    /**
     * 根据子流程节点的节点唯一id查询对应的子流程流程实例id
     *
     * @param nodeUniqueId
     * @param tenantId
     */
    public static List<String> querySubProcessInstanceIdByNodeUniqueId(String nodeUniqueId, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);


            R<List<String>> listR = remoteService.querySubProcessInstanceIdByNodeUniqueId(nodeUniqueId);
            return listR.getData();
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 发送消息
     *
     * @param messageDto
     * @param tenantId
     */
    public static void sendMessage(MessageDto messageDto, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);
            R<Object> r = remoteService.sendMessage(messageDto);
            HttpUtil.checkResult(r);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 流程结束事件
     *
     * @param processInstanceParamDto
     * @param tenantId
     */
    public static void processEndEvent(ProcessInstanceParamDto processInstanceParamDto, String tenantId) {

        String s = TenantUtil.get();

        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            TenantUtil.put(tenantId);
            BizApi remoteService = SpringUtil.getBean(BizApi.class);
            R<Object> r = remoteService.processEndEvent(processInstanceParamDto);
            HttpUtil.checkResult(r);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
            TenantUtil.put(s);

        }
    }

    /**
     * 变量更新事件
     *
     * @param processInstanceVariableDto
     * @param tenantId
     */
    public static void variableUpdatedEvent(ProcessInstanceVariableDto processInstanceVariableDto, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {

            BizApi remoteService = SpringUtil.getBean(BizApi.class);
            R<Object> r = remoteService.variableUpdatedEvent(processInstanceVariableDto);
            HttpUtil.checkResult(r);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }


    /**
     * 激活流程实例
     *
     * @param processInstanceId
     * @param tenantId
     */
    public static void activeProcessInstanceId(String processInstanceId, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);
            R<Object> r = remoteService.activeProcessInstanceId(processInstanceId);
            HttpUtil.checkResult(r);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 挂起流程实例
     *
     * @param processInstanceId
     * @param tenantId
     */
    public static void suspendProcessInstanceId(String processInstanceId, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);
            R<Object> r = remoteService.suspendProcessInstanceId(processInstanceId);
            HttpUtil.checkResult(r);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 流程开始事件
     *
     * @param processInstanceParamDto
     * @param tenantId
     */
    public static void processStartEvent(ProcessInstanceRecordParamDto processInstanceParamDto, String tenantId) {

        TenantUtil.setAndReverse(tenantId, () -> {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);
            R<Object> r = remoteService.processStartEvent(processInstanceParamDto);
            HttpUtil.checkResult(r);
        });


    }

    /**
     * 根据角色id集合查询用户id集合
     *
     * @param roleIdList
     * @param tenantId
     */
    public static R<List<UserPropertyDto>> queryUserPropertyListByRoleIdList(List<String> roleIdList, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);
            return remoteService.queryUserPropertyListByRoleIdList(roleIdList);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 根据岗位id集合查询用户id集合
     *
     * @param postIdList
     * @param tenantId
     * @return
     */
    public static R<List<UserPropertyDto>> queryUserPropertyListByPostIdList(List<String> postIdList, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);
            return remoteService.queryUserPropertyListByPostIdList(postIdList);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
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
    public static R<List<UserPropertyDto>> queryUserPropertyList(List<String> roleIdList,
                                                                 List<String> deptIdList,
                                                                 List<String> postIdList,
                                                                 List<List<String>> labelIdList,
                                                                 String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            UserQueryDto userQueryDto = new UserQueryDto();
            userQueryDto.setDeptIdList(deptIdList);
            userQueryDto.setRoleIdList(roleIdList);
            userQueryDto.setPostIdList(postIdList);
            userQueryDto.setLabelIdList(labelIdList);

            BizApi remoteService = SpringUtil.getBean(BizApi.class);

            return remoteService.queryUserPropertyList(userQueryDto);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 根据用户id查询角色id集合
     *
     * @param userId
     * @param tenantId
     */
    public static List<String> loadRoleIdListByUserId(String userId, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);

            return remoteService.loadRoleIdListByUserId(userId).getData();
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }

    }

    /**
     * 获取用户的岗位id集合
     * @param userId
     * @param tenantId
     * @return
     */
    public static List<String> loadPostIdListByUserId(String userId, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);

            return remoteService.loadPostIdListByUserId(userId).getData();
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }

    }

    /**
     * 查询用户所任部门主管的部门id集合
     * @param userId
     * @param tenantId
     * @return
     */
    public static List<String> loadDeptIdOfLeaderListByUserId(String userId, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);

            return remoteService.loadDeptIdOfLeaderListByUserId(userId).getData();
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }

    }

    /**
     * 根据部门id集合查询所有的用户id集合
     *
     * @param deptIdList
     * @param tenantId
     */
    public static R<List<UserPropertyDto>> queryUserPropertyListByDeptIdList(List<String> deptIdList, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);
            return remoteService.queryUserPropertyListByDeptIdList(deptIdList);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }

    }

    /**
     * 根据标签id集合查询所有的用户id集合
     *
     * @param labelIdList
     * @param tenantId
     */
    public static R<List<UserPropertyDto>> queryUserPropertyListByLabelIdList(List<List<String>> labelIdList, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);
            return remoteService.queryUserPropertyListByLabelIdList(labelIdList);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }

    }

    /**
     * 查询上级部门
     *
     * @param deptId
     * @param tenantId
     */
    public static R<List<DeptDto>> queryParentDeptList(String deptId, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);

            return remoteService.queryParentDeptList(deptId);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 查询指定层级的上级部门
     *
     * @param deptId
     * @param tenantId
     */
    public static R<List<DeptDto>> queryParentDeptListAtFixLevel(String deptId, String tenantId, int level) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);

            return remoteService.queryParentDeptListAtFixLevel(deptId, level);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }

    }

    /**
     * 查询一直到指定层级的上级部门
     *
     * @param deptId
     * @param tenantId
     */
    public static R<List<DeptDto>> queryParentDeptListAtUntilLevel(String deptId, String tenantId, int level) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);

            return remoteService.queryParentDeptListAtUntilLevel(deptId, level);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }

    }

    /**
     * 查询一直到指定部门的上级部门
     *
     * @param deptId
     * @param tenantId
     */
    public static R<List<DeptDto>> queryParentDeptListAtUntilFixDeptId(String deptId, String tenantId,
                                                                       String targetDeptId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);

            return remoteService.queryParentDeptListAtUntilFixDeptId(deptId, targetDeptId);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 查询根部门的指定层级的下级部门
     *
     * @param tenantId
     */
    public static R<List<DeptDto>> queryRootDeptChildDeptListAtFixLevel(String tenantId, int level) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);

            return remoteService.queryRootDeptChildDeptListAtFixLevel(level);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 从发起人向上查询一直到根部门倒数的层级部门
     *
     * @param tenantId
     */
    public static R<DeptDto> queryParentDeptListAtRootDescFixLevel(String tenantId, String deptId,
                                                                   int level) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);

            return remoteService.queryParentDeptListAtRootDescFixLevel(deptId, level);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }


    /**
     * 查询指定部门的指定层级的下级部门
     *
     * @param tenantId
     */
    public static R<List<DeptDto>> queryChildDeptListAtFixLevel(String deptId, String tenantId, int level) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);

            return remoteService.queryChildDeptListAtFixLevel(deptId, level);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }

    }

    /**
     * 查询根部门的一直到指定层级的下级部门
     *
     * @param tenantId
     */
    public static R<List<DeptDto>> queryRootDeptChildDeptListAtUntilLevel(String tenantId, int level) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);

            return remoteService.queryRootDeptChildDeptListAtUntilLevel(level);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }

    }

    /**
     * 从当前部门id到指定的上级部门id的所以部门id集合
     *
     * @param tenantId
     */
    public static R<List<DeptDto>> queryParentDeptListFromDeptIdToRootLevel(String deptId, String tenantId, int level) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);

            return remoteService.queryParentDeptListFromDeptIdToRootLevel(deptId, level);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }

    }

    /**
     * 查询指定部门的一直到指定层级的下级部门
     *
     * @param tenantId
     */
    public static R<List<DeptDto>> queryChildDeptListAtUntilLevel(String deptId, String tenantId, int level) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);

            return remoteService.queryChildDeptListAtUntilLevel(deptId, level);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }

    }

    /**
     * 批量查询子级部门
     *
     * @param deptIdList
     * @param tenantId
     */
    public static R<Map<String, List<DeptDto>>> batchQueryChildDeptList(List<String> deptIdList, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);

            return remoteService.batchQueryChildDeptList(deptIdList);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }

    }


    /**
     * 查询流程管理员
     *
     * @param flowId   流程id
     * @param tenantId
     */
    public static R<String> queryProcessAdmin(String flowId, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);


            return remoteService.queryProcessAdmin(flowId);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }

    }

    /**
     * 查询流程管理员
     *
     * @param flowId   流程id
     * @param tenantId
     */
    public static R<NodeUser> queryProcessAdminNodeUser(String flowId, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);


            return remoteService.queryProcessAdminNodeUser(flowId);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }

    }

    /**
     * 查询印章管理员
     *
     * @param sealType
     * @param tenantId
     * @return
     */
    public static String querySealAdministrator(String sealType, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            CorpCertApi remoteService = SpringUtil.getBean(CorpCertApi.class);


            return remoteService.queryAdminIdBySealType(sealType).getData();
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }

    }

    /**
     * 保存用户签署记录
     *
     * @param processInstanceSignContractUserRecordDtoList
     * @return
     */
    public static void saveSignContractUserRecordList(List<ProcessInstanceSignContractUserRecordDto> processInstanceSignContractUserRecordDtoList, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            ContractNodeUserApi remoteService = SpringUtil.getBean(ContractNodeUserApi.class);


            remoteService.saveSignContractUserRecordList(processInstanceSignContractUserRecordDtoList);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }

    }

    /**
     * 记录签署合同任务数据 并返回签署类型
     *
     * @param signContractTaskParam
     * @return
     */
    public static String saveSignContractTaskDataAndReturnSealType(SignContractTaskParam signContractTaskParam, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            ContractNodeUserApi contractNodeUserApi = SpringUtil.getBean(ContractNodeUserApi.class);
            return contractNodeUserApi.saveSignContractTaskDataAndReturnSealType(signContractTaskParam).getData();
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 合同签署完成事件通知
     *
     * @param param
     * @param tenantId
     */
    public static void signContractFinishedEvent(SignContractFinishedParam param, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            ContractApi bizApi = SpringUtil.getBean(ContractApi.class);
            bizApi.signContractFinishedEvent(param);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 查询流程设置
     *
     * @param flowId   流程id
     * @param tenantId
     */
    public static R<FlowSettingDto> queryProcessSetting(String flowId, String tenantId) {
        String s = TenantUtil.get();
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            TenantUtil.put(tenantId);
            BizApi remoteService = SpringUtil.getBean(BizApi.class);


            return remoteService.queryProcessSetting(flowId, tenantId);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
            TenantUtil.put(s);

        }

    }

    /**
     * 批量获取用户信息
     *
     * @param userIdList
     * @param tenantId
     * @return
     */
    public static R<Map<String, UserDto>> batchQueryUserList(List<String> userIdList, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);


            return remoteService.batchQueryUserList(userIdList);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 查询流程
     *
     * @param flowId   流程id
     * @param tenantId
     */
    public static R<ProcessDto> queryProcess(String flowId, String tenantId) {
        return TenantUtil.setAndReverse(tenantId, () -> {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);
            return remoteService.queryProcess(flowId);
        });


    }

    /**
     * 查询节点数据
     *
     * @param paramGroupKey
     * @param paramKey
     * @param tenantId
     * @return
     */
    public static R<String> queryParamValue(String paramGroupKey, String paramKey, String tenantId) {

        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);

            return remoteService.getParamValue(paramGroupKey, paramKey, tenantId);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 获取结束日期，只包含工作日
     *
     * @param day 几天之后
     * @return
     */
    public static Date getDueDateOnlyWorkDate(int day, String tenantId, Date startDate) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            WorkDateApi remoteService = SpringUtil.getBean(WorkDateApi.class);


            return remoteService.getDueDateFromNow(day, startDate).getData();
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 构建数据标题
     *
     * @param buildDataTitleParamDto
     * @return
     */
    public static String buildProcessInstanceDataTitle(BuildDataTitleParamDto buildDataTitleParamDto, String tenantId) {

        return TenantUtil.setAndReverse(tenantId, () -> {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);
            return remoteService.buildProcessInstanceDataTitle(buildDataTitleParamDto).getData();
        });


    }


    /**
     * 查询所有的用户信息
     *
     * @param userId
     * @param tenantId
     * @return
     */
    public static R<Map<String, Object>> queryUserAllInfo(String userId, String tenantId) {

        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);


            return remoteService.queryUserAllInfo(userId);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 查询代理人信息
     *
     * @param userIdSet
     * @param tenantId
     * @return
     */
    public static Map<String, String> queryAgentUserMap(Set<String> userIdSet, String tenantId) {

        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);


            return remoteService.queryAgentUserMap(userIdSet, tenantId).getData();
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 查询用户信息
     *
     * @param userId
     * @param tenantId
     * @return
     */
    public static UserDto queryUserInfo(String userId, String tenantId) {

        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);


            return remoteService.queryUserInfo(userId).getData();
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 查询用户指定层级的上级
     *
     * @param userId
     * @param tenantId
     * @return
     */
    public static R<String> queryParentLeaderIdAtFixLevel(String userId, int level, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {

            BizApi remoteService = SpringUtil.getBean(BizApi.class);


            return remoteService.queryParentLeaderIdAtFixLevel(userId, level);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 查询用户到指定层级的所有上级
     *
     * @param userId
     * @param tenantId
     * @return
     */
    public static R<List<String>> queryParentLeaderIdUntilFixLevel(String userId, int level, String tenantId) {

        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);


            return remoteService.queryParentLeaderIdUntilFixLevel(userId, level);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 查询用户指定层级的下级
     *
     * @param userId
     * @param tenantId
     * @return
     */
    public static R<List<String>> queryChildIdListAtFixLevel(String userId, int level, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {

            BizApi remoteService = SpringUtil.getBean(BizApi.class);


            return remoteService.queryChildIdListAtFixLevel(userId, level);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 查询用户到指定层级的所有下级
     *
     * @param userId
     * @param tenantId
     * @return
     */
    public static R<List<String>> queryChildIdListUntilFixLevel(String userId, int level, String tenantId) {

        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);


            return remoteService.queryChildIdListUntilFixLevel(userId, level);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 查询配置的用户属性
     *
     * @return
     */
    public static R<List<UserFieldDto>> queryUseField(String tenantId) {

        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);

            return remoteService.queryUseField();
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 节点开始指派用户了
     *
     * @param processInstanceAssignUserRecordParamDto
     * @param tenantId
     * @return
     */
    public static void createTaskEvent(ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);
            R<Object> r = remoteService.createTaskEvent(processInstanceAssignUserRecordParamDto);
            HttpUtil.checkResult(r);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 添加一个取消的任务--主要场景是节点审批人和发起人一致 不处理 但是要显示
     *
     * @param processInstanceAssignUserRecordParamDto
     * @param tenantId
     * @return
     */
    public static void addCanceledTask(ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);
            R<Object> r = remoteService.addCanceledTask(processInstanceAssignUserRecordParamDto);
            HttpUtil.checkResult(r);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 添加人员异常记录
     *
     * @param processInstanceAssignUserExceptionRecordParamDto
     * @param tenantId
     */
    public static void addAssignUserExceptionRecord(ProcessInstanceAssignUserExceptionRecordParamDto processInstanceAssignUserExceptionRecordParamDto, String tenantId) {
        TenantUtil.setAndReverse(tenantId, () -> {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);
            R<Object> r = remoteService.addAssignUserExceptionRecord(processInstanceAssignUserExceptionRecordParamDto);
            HttpUtil.checkResult(r);
        });
    }


    /**
     * 任务完成事件
     *
     * @param processInstanceAssignUserRecordParamDto
     * @param tenantId
     * @return
     */
    public static void taskCompletedEvent(ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto, String tenantId) {

        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);
            R<Object> r = remoteService.taskCompletedEvent(processInstanceAssignUserRecordParamDto);
            HttpUtil.checkResult(r);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 任务结束事件
     *
     * @param processInstanceAssignUserRecordParamDto
     * @param tenantId
     * @return
     */
    public static void taskEndEvent(ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto,
                                    String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {

            BizApi remoteService = SpringUtil.getBean(BizApi.class);
            R<Object> r = remoteService.taskEndEvent(processInstanceAssignUserRecordParamDto);
            HttpUtil.checkResult(r);
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }


    /**
     * 保存抄送数据
     *
     * @param processCopyDto
     * @param tenantId
     * @return
     */
    public static Map<String, String> saveCC(ProcessInstanceCopyDto processCopyDto, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);
            R<Map<String, String>> r = remoteService.saveCC(processCopyDto);
            HttpUtil.checkResult(r);
            return r.getData();
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }

    }

    /**
     * 保存临时数据
     *
     * @param paramDataDto
     * @param tenantId
     * @return
     */
    public static void saveParamData(ParamDataDto paramDataDto, String tenantId) {
        TenantUtil.setAndReverse(tenantId, () -> {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);
            R<Object> r = remoteService.saveParamData(paramDataDto);
            HttpUtil.checkResult(r);
        });

    }

    /**
     * 根据条件组key查询 所有内容
     *
     * @param paramGroupKey
     * @return
     */
    public static List<ParamDataDto> queryParamListByGroupKey(String paramGroupKey, String tenantId) {
        boolean b = addTenantIdToThreadLocal(tenantId);
        try {
            BizApi remoteService = SpringUtil.getBean(BizApi.class);
            R<List<ParamDataDto>> r = remoteService.queryParamListByGroupKey(paramGroupKey, tenantId);
            HttpUtil.checkResult(r);
            return r.getData();
        } finally {
            if (b) {
                TenantUtil.clear();
            }
        }
    }


}
