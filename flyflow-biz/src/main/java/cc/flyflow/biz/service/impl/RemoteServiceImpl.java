package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.constants.ProcessInstanceAssignUserRecordStatusEnum;
import cc.flyflow.biz.constants.ProcessInstanceNodeRecordStatusEnum;
import cc.flyflow.biz.constants.ProcessInstanceRecordStatusEnum;
import cc.flyflow.biz.convert.ProcessInstanceAssignUserExceptionRecordConvert;
import cc.flyflow.biz.convert.ProcessInstanceSignContractUserRecordConvert;
import cc.flyflow.biz.entity.*;
import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.biz.local.service.ILocalTenantService;
import cc.flyflow.biz.middle.MessageAsyncHandler;
import cc.flyflow.biz.service.*;
import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategyFactory;
import cc.flyflow.biz.strategy.node.NodeStrategyFactory;
import cc.flyflow.biz.strategy.report.ReportStrategyFactory;
import cc.flyflow.biz.utils.DataUtil;
import cc.flyflow.biz.utils.DeptUtil;
import cc.flyflow.biz.vo.node.NodeFormatUserVo;
import cc.flyflow.common.constants.NodeTypeEnum;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.constants.PeopleRelationDetailBizTypeEnum;
import cc.flyflow.common.constants.TaskTypeEnum;
import cc.flyflow.common.dto.*;
import cc.flyflow.common.dto.ProcessInstanceParamDto;
import cc.flyflow.common.dto.flow.FormItemVO;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.processinstance.BuildDataTitleParamDto;
import cc.flyflow.common.dto.sign_contract.ProcessInstanceSignContractUserRecordDto;
import cc.flyflow.common.dto.sign_contract.SignContractTaskParam;
import cc.flyflow.common.dto.task.ProcessInstanceAssignUserExceptionRecordParamDto;
import cc.flyflow.common.dto.third.*;
import cc.flyflow.common.service.biz.IRemoteService;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.inner.api.utils.NodeUtil;
import cc.flyflow.common.utils.TenantUtil;
import cc.flyflow.inner.api.api.biz.BizApi;
import cc.flyflow.inner.api.dto.request.core.SignContractFinishedParam;
import cc.flyflow.inner.api.entity.BaseEntity;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.expression.*;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

import static cc.flyflow.biz.entity.table.ProcessInstanceRecordTableDef.PROCESS_INSTANCE_RECORD;

@Service
@Slf4j
public class RemoteServiceImpl implements IRemoteService, BizApi {

    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;
    @Resource
    private IProcessInstanceNodeRecordService processNodeRecordService;
    @Resource
    private IProcessInstanceAssignUserRecordService processNodeRecordAssignUserService;
    @Resource
    private IProcessInstanceService processInstanceService;
    @Resource
    private IProcessInstanceCopyService processCopyService;
    @Resource
    private IProcessInstanceUserCopyService processInstanceUserCopyService;
    @Resource
    private IProcessService processService;
    @Resource
    private IProcessGroupService processGroupService;

    @Resource
    private IParamDataService processNodeDataService;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private IProcessInstanceSignContractUserRecordService processInstanceSignContractUserRecordService;

    @Resource
    private IProcessInstanceSignContractRecordService processInstanceSignContractRecordService;

    @Resource
    private ProcessInstanceSignContractUserRecordConvert processInstanceSignContractUserRecordConvert;


    @Resource
    private ICorpCertService corpCertService;

    @Resource
    private IPeopleRelationDetailService peopleRelationDetailService;

    @Resource
    private MessageAsyncHandler asyncHanler;
    @Resource
    private ProcessInstanceAssignUserExceptionRecordConvert processInstanceAssignUserExceptionRecordConvert;
    @Resource
    private IProcessInstanceAssignUserExceptionService processInstanceAssignUserExceptionService;

    @Resource
    private ILocalTenantService localTenantService;
    @Resource
    private IWorkDateService workDateService;

    /**
     * 查询业务关联表的经办人
     *
     * @param bizCode
     * @param userIdList
     * @return
     */
    @Override
    public R<List<String>> queryPeopleRelationBizHandleUserIdList(String bizCode, List<String> userIdList) {
        List<PeopleRelationDetail> list = peopleRelationDetailService.list(QueryWrapper.create().eq(PeopleRelationDetail::getBizCode, bizCode));
        if (list.isEmpty()) {
            return R.success(new ArrayList<>());
        }
        //查询部门id
        Map<String, UserDto> userDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(CollUtil.newHashSet(userIdList), null);
        Set<String> deptIdSet = new LinkedHashSet<>();
        for (Map.Entry<String, UserDto> entry : userDtoMap.entrySet()) {
            deptIdSet.addAll(entry.getValue().getDeptIdList());
        }
        //查询匹配的数据
        List<String> mainCodeList = list.stream().filter(w -> StrUtil.equals(w.getBizType(), PeopleRelationDetailBizTypeEnum.JOIN.getValue()))
                .filter(w -> ((StrUtil.equals(w.getType(), NodeUserTypeEnum.USER.getValue()) && CollUtil.contains(userIdList, w.getTypeId())) || (
                        StrUtil.equals(w.getType(), NodeUserTypeEnum.DEPT.getValue()) && CollUtil.contains(deptIdSet,
                                w.getTypeId())
                ))).map(PeopleRelationDetail::getMainCode).collect(Collectors.toList());

        Set<String> userIdSet = list.stream().filter(w -> StrUtil.equals(w.getBizType(), PeopleRelationDetailBizTypeEnum.HANDLE.getValue()))
                .filter(w -> mainCodeList.contains(w.getMainCode())).map(PeopleRelationDetail::getTypeId).collect(Collectors.toSet());

        return R.success(CollUtil.newArrayList(userIdSet));
    }

    /**
     * 查询业务关联的参与人
     *
     * @param bizCode
     * @param userIdList
     * @return
     */
    @Override
    public R<List<String>> queryPeopleRelationBizJoinUserIdList(String bizCode, List<String> userIdList) {
        List<PeopleRelationDetail> list = peopleRelationDetailService.list(QueryWrapper.create().eq(PeopleRelationDetail::getBizCode, bizCode));
        if (list.isEmpty()) {
            return R.success(new ArrayList<>());
        }

        //查询匹配的数据
        List<String> mainCodeList = list.stream().filter(w -> StrUtil.equals(w.getBizType(),
                        PeopleRelationDetailBizTypeEnum.HANDLE.getValue()))
                .filter(w -> StrUtil.equals(w.getType(), NodeUserTypeEnum.USER.getValue()) && CollUtil.contains(userIdList, w.getTypeId())
                ).map(PeopleRelationDetail::getMainCode).collect(Collectors.toList());

        Set<String> userIdSet = list.stream().filter(w -> StrUtil.equals(w.getBizType(),
                        PeopleRelationDetailBizTypeEnum.JOIN.getValue()))
                .filter(w -> mainCodeList.contains(w.getMainCode()))
                .filter(w -> StrUtil.equals(w.getType(), NodeUserTypeEnum.USER.getValue()))
                .map(PeopleRelationDetail::getTypeId)
                .collect(Collectors.toSet());
        Set<String> deptIdSet = list.stream().filter(w -> StrUtil.equals(w.getBizType(),
                        PeopleRelationDetailBizTypeEnum.JOIN.getValue()))
                .filter(w -> mainCodeList.contains(w.getMainCode()))
                .filter(w -> StrUtil.equals(w.getType(), NodeUserTypeEnum.DEPT.getValue()))
                .map(PeopleRelationDetail::getTypeId)
                .collect(Collectors.toSet());

        if (CollUtil.isNotEmpty(deptIdSet)) {
            List<UserPropertyDto> userPropertyDtos = ApiStrategyFactory.getStrategy().queryUserPropertyList(UserQueryDto.builder().deptIdList(CollUtil.newArrayList(deptIdSet)).build());
            userIdSet.addAll(userPropertyDtos.stream().map(UserPropertyDto::getUserId).collect(Collectors.toSet()));
        }

        return R.success(CollUtil.newArrayList(userIdSet));
    }

    /**
     * 根据用户id查询角色id集合
     *
     * @param userId
     * @return
     */
    @Override
    public R<List<String>> loadRoleIdListByUserId(String userId) {
        List<String> list = ApiStrategyFactory.getStrategy().loadRoleIdListByUserId(userId);
        return R.success(list);
    }

    /**
     * 根据部门id获取部门列表
     *
     * @param deptIdList
     * @return
     */
    @Override
    public R<List<DeptDto>> queryDeptList(List<String> deptIdList) {
        if (CollUtil.isEmpty(deptIdList)) {
            return R.success(new ArrayList<>());
        }
        List<DeptDto> deptList = ApiStrategyFactory.getStrategy().getDeptList(deptIdList);
        return R.success(deptList);
    }

    /**
     * 保存待办任务
     *
     * @param messageDto
     * @return
     */
    @Override
    public R<Object> sendMessage(MessageDto messageDto) {

        asyncHanler.handleMessageToSend(messageDto);


        return R.success();
    }

    /**
     * 添加人员异常记录
     *
     * @param processInstanceAssignUserExceptionRecordParamDto
     * @return
     */
    @Override
    public R<Object> addAssignUserExceptionRecord(ProcessInstanceAssignUserExceptionRecordParamDto processInstanceAssignUserExceptionRecordParamDto) {
        processInstanceAssignUserExceptionService.save(processInstanceAssignUserExceptionRecordConvert.toEntity(processInstanceAssignUserExceptionRecordParamDto));
        return R.success();
    }

    /**
     * 根据角色id集合查询用户id集合
     *
     * @param roleIdList
     * @return
     */
    @Override
    public R<List<UserPropertyDto>> queryUserPropertyListByRoleIdList(List<String> roleIdList) {

        UserQueryDto userQueryDto = UserQueryDto.builder().roleIdList(roleIdList).build();


        List<UserPropertyDto> userPropertyDtos = ApiStrategyFactory.getStrategy().queryUserPropertyList(userQueryDto);


        return R.success(userPropertyDtos);
    }

    /**
     * 根据岗位id集合查询用户id集合
     *
     * @param postIdList
     * @return
     */
    @Override
    public R<List<UserPropertyDto>> queryUserPropertyListByPostIdList(List<String> postIdList) {
        UserQueryDto userQueryDto = UserQueryDto.builder().postIdList(postIdList).build();


        List<UserPropertyDto> userPropertyDtos = ApiStrategyFactory.getStrategy().queryUserPropertyList(userQueryDto);


        return R.success(userPropertyDtos);
    }

    /**
     * 根据用户id查询上级部门列表
     *
     * @param userQueryDto
     * @return
     */
    @Override
    public R<List<UserPropertyDto>> queryUserPropertyList(UserQueryDto userQueryDto) {

        List<UserPropertyDto> userPropertyDtos = ApiStrategyFactory.getStrategy().queryUserPropertyList(userQueryDto);
        return R.success(userPropertyDtos);
    }

    /**
     * 保存抄送
     *
     * @param copyDto
     * @return
     */
    @Transactional
    @Override
    public R<Map<String, String>> saveCC(ProcessInstanceCopyDto copyDto) {
        String processInstanceId = copyDto.getProcessInstanceId();

        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceIdWithoutLargeData(processInstanceId);

        //批量保存抄送
        List<ProcessInstanceCopy> processInstanceCopyList = new ArrayList<>();
        for (String uid : copyDto.getUserIdList()) {
            ProcessInstanceCopy processInstanceCopy = BeanUtil.copyProperties(copyDto, ProcessInstanceCopy.class);
            processInstanceCopy.setGroupId(processInstanceRecord.getGroupId());
            processInstanceCopy.setGroupName(processInstanceRecord.getGroupName());
            processInstanceCopy.setProcessName(processInstanceRecord.getName());
            processInstanceCopy.setStartTime(processInstanceRecord.getCreateTime());
            processInstanceCopy.setUserId(uid);
            processInstanceCopyList.add(processInstanceCopy);
        }
        processCopyService.saveBatch(processInstanceCopyList, 50);

        //抄送的用户id相关集合
        Map<String, String> collect = processInstanceCopyList.stream().collect(Collectors.toMap(ProcessInstanceCopy::getUserId, BaseEntity::getId));

        //查询出当前流程实例中有过抄送的用户
        List<ProcessInstanceUserCopy> existUserCopyList = processInstanceUserCopyService

                .list(QueryWrapper.create().in(ProcessInstanceUserCopy::getUserId, copyDto.getUserIdList())
                        .eq(ProcessInstanceUserCopy::getProcessInstanceId, copyDto.getProcessInstanceId()));
        List<String> existUserIdList =
                existUserCopyList.stream().map(ProcessInstanceUserCopy::getUserId).collect(Collectors.toList());

        //以流程为维度 插入用户是否收到抄送了
        List<ProcessInstanceUserCopy> processInstanceUserCopyList = new ArrayList<>();
        for (String s : copyDto.getUserIdList()) {
            if (existUserIdList.contains(s)) {
                continue;
            }
            ProcessInstanceUserCopy processInstanceUserCopy = BeanUtil.copyProperties(copyDto, ProcessInstanceUserCopy.class);
            processInstanceUserCopy.setGroupId(processInstanceRecord.getGroupId());
            processInstanceUserCopy.setGroupName(processInstanceRecord.getGroupName());
            processInstanceUserCopy.setProcessName(processInstanceRecord.getName());
            processInstanceUserCopy.setUserId(s);
            processInstanceUserCopyList.add(processInstanceUserCopy);

        }
        if (CollUtil.isNotEmpty(processInstanceUserCopyList)) {
            processInstanceUserCopyService.saveBatch(processInstanceUserCopyList, 50);
        }


        return R.success(collect);
    }

    /**
     * 检查是否是所有的父级
     *
     * @param checkParentDto
     * @return
     */
    @Override
    public R<Boolean> checkIsAllParent(CheckParentDto checkParentDto) {

        String parentId = checkParentDto.getParentId();
        List<String> deptIdList = checkParentDto.getDeptIdList();
        //查询子级包括自己

        List<DeptDto> deptList = ApiStrategyFactory.getStrategy().loadChildDept(parentId, null, null);

        List<String> childrenDeptIdList = deptList.stream().map(DeptDto::getId).collect(Collectors.toList());
        childrenDeptIdList.remove(parentId);

        List<String> remainIdList = CollUtil.removeAny(deptIdList, ArrayUtil.toArray(childrenDeptIdList, String.class));

        return R.success(remainIdList.isEmpty());
    }

    /**
     * 根据部门id集合查询用户id集合
     *
     * @param deptIdList
     * @return
     */
    @Override
    public R<List<UserPropertyDto>> queryUserPropertyListByDeptIdList(List<String> deptIdList) {

        UserQueryDto userQueryDto = UserQueryDto.builder().deptIdList(deptIdList).build();


        List<UserPropertyDto> userPropertyDtos = ApiStrategyFactory.getStrategy().queryUserPropertyList(userQueryDto);

        return R.success(userPropertyDtos);
    }

    /**
     * 检查是否是所有的子级
     *
     * @param checkChildDto
     * @return
     */
    @Override
    public R<Boolean> checkIsAllChild(CheckChildDto checkChildDto) {
        String childId = checkChildDto.getChildId();
        List<String> deptIdList = checkChildDto.getDeptIdList();
        //查询父级包括自己

//        List<DeptDto> allDept = ApiStrategyFactory.getStrategy().loadAllDept(null);
//        List<DeptDto> parentDeptList = DeptUtil.selectParentByDept(childId, allDept);
        List<DeptDto> parentDeptList = ApiStrategyFactory.getStrategy().loadParentDept(childId, null);


        List<String> parentDeptIdList = parentDeptList.stream().map(DeptDto::getId).collect(Collectors.toList());
        parentDeptIdList.remove(childId);

        List<String> remainIdList = CollUtil.removeAny(deptIdList, ArrayUtil.toArray(parentDeptIdList, String.class));

        return R.success(remainIdList.isEmpty());
    }

    /**
     * 获取用户的信息-包括扩展字段
     *
     * @param userId
     * @return
     */
    @Override
    public R<Map<String, Object>> queryUserAllInfo(String userId) {

        UserDto user = ApiStrategyFactory.getStrategy().getUser(String.valueOf(userId), null);


        Map<String, Object> map = BeanUtil.beanToMap(user, "id", "name", "deptIdList", "parentId", "status");

        Map<String, String> fieldMap = ApiStrategyFactory.getStrategy().queryUserFieldData(String.valueOf(userId));

        map.putAll(fieldMap);

        return R.success(map);
    }

    @Override
    public R<UserDto> queryUserInfo(String userId) {
        UserDto user = ApiStrategyFactory.getStrategy().getUser(String.valueOf(userId), null);
        return R.success(user);
    }

    /**
     * 查询代理人细腻系
     *
     * @param userIdSet
     * @param tenantId
     * @return
     */
    @Override
    public R<Map<String, String>> queryAgentUserMap(Set<String> userIdSet, String tenantId) {
        Map<String, String> userMap = ApiStrategyFactory.getStrategy().queryAgentUserMap(userIdSet, tenantId);
        return R.success(userMap);
    }

    /**
     * 根据子流程节点的执行id查询对应的子流程流程实例id
     *
     * @param executionId 子流程的节点执行id
     * @return
     */
    @Override
    public R<List<String>> querySubProcessInstanceIdByExecutionId(String executionId) {
        List<ProcessInstanceRecord> list = processInstanceRecordService

                .list(QueryWrapper.create().select(PROCESS_INSTANCE_RECORD.DEFAULT_COLUMNS).eq(ProcessInstanceRecord::getTenantId, TenantUtil.get())
                        .eq(ProcessInstanceRecord::getParentProcessNodeExecutionId, executionId));
        List<String> collect = list.stream().map(ProcessInstanceRecord::getProcessInstanceId).collect(Collectors.toList());
        return R.success(collect);
    }

    /**
     * 查询用户属性配置
     *
     * @return
     */
    @Override
    public R<List<UserFieldDto>> queryUseField() {
        List<UserFieldDto> userFieldList = ApiStrategyFactory.getStrategy().queryUserFieldList();
        return R.success(userFieldList);
    }


    /**
     * 查询上级部门
     *
     * @param deptId
     * @return
     */
    @Override
    public R<List<DeptDto>> queryParentDeptList(String deptId) {

//        List<DeptDto> allDept = ApiStrategyFactory.getStrategy().loadAllDept(null);
//        List<DeptDto> deptList = DeptUtil.selectParentByDept(deptId, allDept);
        List<DeptDto> deptList = ApiStrategyFactory.getStrategy().loadParentDept(deptId, null);

        return R.success(deptList);
    }

    /**
     * 查询指定的上级部门
     *
     * @param deptId 起点部门id
     * @param level  指定层级
     * @return
     */
    @Override
    public R<List<DeptDto>> queryParentDeptListAtFixLevel(String deptId, int level) {
//        List<DeptDto> allDept = ApiStrategyFactory.getStrategy().loadAllDept(null);
//        List<DeptDto> deptList1 = DeptUtil.selectParentByDept(deptId, allDept);

        List<DeptDto> deptList = ApiStrategyFactory.getStrategy().loadParentDept(deptId, null);


        if (deptList.size() >= level) {
            DeptDto deptDto = deptList.get(level - 1);
            return R.success(CollUtil.newArrayList(deptDto));
        }
        return R.success(new ArrayList<>());
    }

    /**
     * 查询指定层级的直属领导
     *
     * @param userId
     * @param level
     * @return
     */
    @Override
    public R<String> queryParentLeaderIdAtFixLevel(String userId, int level) {
        String userParentUserId = DataUtil.getUserParentLeaderIdAtFixLevel(userId, level, 1);
        return R.success(userParentUserId);
    }

    /**
     * 根据标签id集合查询用户id集合
     *
     * @param labelIdList
     * @return
     */
    @Override
    public R<List<UserPropertyDto>> queryUserPropertyListByLabelIdList(List<List<String>> labelIdList) {
        UserQueryDto userQueryDto = new UserQueryDto();
        userQueryDto.setLabelIdList(labelIdList);
        List<UserPropertyDto> userPropertyDtos = ApiStrategyFactory.getStrategy().queryUserPropertyList(userQueryDto);
        return R.success(userPropertyDtos);
    }

    /**
     * 查询到指定层级的所有直属领导
     *
     * @param userId
     * @param level
     * @return
     */
    @Override
    public R<List<String>> queryParentLeaderIdUntilFixLevel(String userId, int level) {
        Set<String> list = DataUtil.getUserParentLeaderIdUntilFixLevel(userId, level, 1);
        return R.success(CollUtil.newArrayList(list));
    }

    /**
     * 查询指定子级人员
     *
     * @param userId
     * @param level
     * @return
     */
    @Override
    public R<List<String>> queryChildIdListAtFixLevel(String userId, int level) {
        List<String> userChildIdAtFixLevel = DataUtil.getUserChildIdAtFixLevel(userId, level, 1);
        return R.success(userChildIdAtFixLevel);
    }

    /**
     * 查询子级人员 直到指定层级
     *
     * @param userId
     * @param level
     * @return
     */
    @Override
    public R<List<String>> queryChildIdListUntilFixLevel(String userId, int level) {
        Set<String> userChildIdUntilFixLevel = DataUtil.getUserChildIdUntilFixLevel(userId, level, 1);
        return R.success(CollUtil.newArrayList(userChildIdUntilFixLevel));
    }

    /**
     * 查询上级部门  直到level
     *
     * @param deptId
     * @param level
     * @return
     */
    @Override
    public R<List<DeptDto>> queryParentDeptListAtUntilLevel(String deptId, int level) {
//        List<DeptDto> allDept = ApiStrategyFactory.getStrategy().loadAllDept(null);
//        List<DeptDto> deptDtoList = DeptUtil.selectParentByDept(deptId, allDept);

        List<DeptDto> deptList = ApiStrategyFactory.getStrategy().loadParentDept(deptId, null);


        int index = 1;
        List<DeptDto> deptIdList = new ArrayList<>();
        for (DeptDto deptDto : deptList) {
            if (level < index) {
                break;
            }
            deptIdList.add(deptDto);
            index++;
        }


        return R.success(deptIdList);
    }

    /**
     * 从指定部门id到根节点的指定层级的部门id集合
     *
     * @param deptId
     * @param level
     * @return
     */
    @Override
    public R<List<DeptDto>> queryParentDeptListFromDeptIdToRootLevel(String deptId, int level) {
//        List<DeptDto> allDept = ApiStrategyFactory.getStrategy().loadAllDept(null);
//        //查询上级所有的部门
//        List<DeptDto> deptDtoList = DeptUtil.selectParentByDept(deptId, allDept);


        List<DeptDto> deptDtoList = ApiStrategyFactory.getStrategy().loadParentDept(deptId, null);

        if (deptDtoList.size() < level) {
            return R.success(new ArrayList<>());
        }

        List<DeptDto> sub = CollUtil.sub(deptDtoList, 0, deptDtoList.size() - level + 1);
//        CollUtil.reverse(sub);

        return R.success(sub);
    }

    /**
     * 从当前部门id到指定的上级部门id的所以部门id集合
     *
     * @param deptId
     * @param targetDeptId
     * @return
     */
    @Override
    public R<List<DeptDto>> queryParentDeptListAtUntilFixDeptId(String deptId, String targetDeptId) {
//        List<DeptDto> allDept = ApiStrategyFactory.getStrategy().loadAllDept(null);
//        List<DeptDto> deptDtoList = DeptUtil.selectParentByDept(deptId, allDept);

        List<DeptDto> deptDtoList = ApiStrategyFactory.getStrategy().loadParentDept(deptId, null);

        //判断是否在上级部门列表里
        boolean anyMatch = deptDtoList.stream().anyMatch(w -> StrUtil.equals(w.getId(), targetDeptId));
        if (!anyMatch) {
            return R.success(new ArrayList<>());
        }


        List<DeptDto> dtoArrayList = new ArrayList<>();
        for (DeptDto deptDto : deptDtoList) {

            dtoArrayList.add(deptDto);
            if (StrUtil.equals(targetDeptId, deptDto.getId())) {
                break;
            }
        }


        return R.success(dtoArrayList);
    }

    /**
     * 从指定部门向上找到根部门倒数的层级
     *
     * @param deptId
     * @param level
     * @return
     */
    @Override
    public R<DeptDto> queryParentDeptListAtRootDescFixLevel(String deptId, int level) {
//        List<DeptDto> allDept = ApiStrategyFactory.getStrategy().loadAllDept(null);
//
//        List<DeptDto> deptDtoList = DeptUtil.selectParentByDept(deptId, allDept);

        List<DeptDto> deptDtoList = ApiStrategyFactory.getStrategy().loadParentDept(deptId, null);


        if (deptDtoList.size() >= level) {
            DeptDto deptDto = deptDtoList.get(deptDtoList.size() - level);
            return R.success(deptDto);
        }

        return R.success(null);
    }

    /**
     * 查询指定部门的下级部门id
     *
     * @param deptId 起点部门id
     * @param level  层级
     * @return
     */
    @Override
    public R<List<DeptDto>> queryChildDeptListAtFixLevel(String deptId, int level) {
//        List<DeptDto> allDept = ApiStrategyFactory.getStrategy().loadAllDept(null);
//
//
//        Map<String, Integer> map = DeptUtil.markLevel(allDept, deptId, 1);
//
//        List<DeptDto> deptDtoList = new ArrayList<>();
//        for (Map.Entry<String, Integer> entry : map.entrySet()) {
//            if (entry.getValue() == level) {
//                DeptDto deptDto = allDept.stream().filter(w -> w.getId().equals(entry.getKey())).findFirst().get();
//                deptDtoList.add(deptDto);
//            }
//        }

        List<DeptDto> deptDtos = ApiStrategyFactory.getStrategy().loadChildDept(deptId, level, null);


        return R.success(deptDtos);
    }

    /**
     * 查询根节点 子级的指定层级部门
     *
     * @param level
     * @return
     */
    @Override
    public R<List<DeptDto>> queryRootDeptChildDeptListAtFixLevel(int level) {
        String rootId = ApiStrategyFactory.getStrategy().getDeptRootId();


        return queryChildDeptListAtFixLevel(rootId, level);
    }

    /**
     * 查询指定部门的下级部门id，所有《=level的都包含
     *
     * @param deptId
     * @param level
     * @return
     */
    @Override
    public R<List<DeptDto>> queryChildDeptListAtUntilLevel(String deptId, int level) {
//        List<DeptDto> allDept = ApiStrategyFactory.getStrategy().loadAllDept(null);
//
//        Map<String, Integer> map = DeptUtil.markLevel(allDept, deptId, 1);

        List<DeptDto> deptDtos = ApiStrategyFactory.getStrategy().loadChildDept(deptId, null, level);


//        List<DeptDto> deptDtoList = new ArrayList<>();
//        for (Map.Entry<String, Integer> entry : map.entrySet()) {
//            if (entry.getValue() <= level) {
//                DeptDto deptDto =
//                        allDept.stream().filter(w -> w.getId().equals(entry.getKey())).findFirst().orElse(null);
//                if (deptDto != null) {
//                    deptDtoList.add(deptDto);
//                }
//            }
//        }


        return R.success(deptDtos);
    }

    /**
     * 查询根部门的下级部门id，所有《=level的都包含
     *
     * @param level
     * @return
     */
    @Override
    public R<List<DeptDto>> queryRootDeptChildDeptListAtUntilLevel(int level) {
        String rootId = ApiStrategyFactory.getStrategy().getDeptRootId();


        return queryChildDeptListAtUntilLevel(rootId, level);
    }

    /**
     * 批量获取用户信息
     *
     * @param userIdList
     * @return
     */
    @Override
    public R<Map<String, UserDto>> batchQueryUserList(List<String> userIdList) {
        if (CollUtil.isEmpty(userIdList)) {
            return R.success(new HashMap<>());
        }
        Map<String, UserDto> stringUserDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(CollUtil.newHashSet(userIdList), null);
        return R.success(stringUserDtoMap);
    }

    /**
     * 批量获取部门的下级部门
     *
     * @param deptIdList 部门id集合
     * @return
     */
    @Override
    public R<Map<String, List<DeptDto>>> batchQueryChildDeptList(List<String> deptIdList) {
        Map<String, List<DeptDto>> map = new HashMap<>();
        if (CollUtil.isEmpty(deptIdList)) {
            return R.success(map);
        }

        List<DeptDto> deptList = ApiStrategyFactory.getStrategy().batchLoadChildDept(deptIdList);


        for (String deptId : deptIdList) {
            List<DeptDto> list = DeptUtil.selectChildrenByDept(deptId, deptList);

//            List<DeptDto> deptList = ApiStrategyFactory.getStrategy().loadChildDept(deptId,null,null);

            map.put(deptId, list);
        }

        return R.success(map);
    }

    /**
     * 开始节点事件
     *
     * @param recordParamDto
     * @return
     */
    @Override
    public R<Object> startNodeEvent(ProcessInstanceNodeRecordParamDto recordParamDto) {
        return processNodeRecordService.startNodeEvent(recordParamDto);
    }


    /**
     * 流程创建了
     *
     * @param processInstanceRecordParamDto
     * @return
     */
    @Override
    public R<Object> processStartEvent(ProcessInstanceRecordParamDto processInstanceRecordParamDto) {
        ProcessInstanceRecord entity = BeanUtil.copyProperties(processInstanceRecordParamDto,
                ProcessInstanceRecord.class);


        String flowId = processInstanceRecordParamDto.getFlowId();
        Process process = processService.getByFlowIdContainDeleted(flowId);
        String processInstanceId = processInstanceRecordParamDto.getProcessInstanceId();

        ProcessGroup processGroup = processGroupService.getById(process.getGroupId());


        entity.setLogo(process.getLogo());
        entity.setUserId(processInstanceRecordParamDto.getUserId());
        entity.setFlowId(flowId);
        entity.setProcessInstanceId(processInstanceId);
        entity.setProcessInstanceBizKey(processInstanceRecordParamDto.getProcessInstanceBizKey());
        entity.setProcessInstanceBizCode(processInstanceRecordParamDto.getProcessInstanceBizCode());
        entity.setGroupId(processGroup.getId());
        entity.setGroupName(processGroup.getGroupName());
        entity.setStatus(ProcessInstanceRecordStatusEnum.JXZ.getValue());
        String processStr = process.getProcess();
        Node node = JsonUtil.parseObject(processStr, Node.class);
        NodeUtil.addEndNode(node);
        entity.setProcess(JsonUtil.toJSONString(node));
        entity.setSuspend(false);

        processInstanceRecordService.save(entity);


        //保存数据到数据库
        {

            String formItems = process.getFormItems();
            List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItems, FormItemVO.class);

            ReportStrategyFactory.saveDataToDb(formItemVOList, entity, process.getUniqueId(),
                    JsonUtil.parseObject(processInstanceRecordParamDto.getFormData(),
                            new JsonUtil.TypeReference<Map<String, Object>>() {
                            })
            );


        }


        return R.success();
    }

    /**
     * 激活流程实例
     *
     * @param processInstanceId
     * @return
     */
    @Override
    public R<Object> activeProcessInstanceId(String processInstanceId) {
        processInstanceRecordService.activeProcessInstanceId(processInstanceId);
        return R.success();
    }

    /**
     * 挂起流程实例
     *
     * @param processInstanceId
     * @return
     */
    @Override
    public R<Object> suspendProcessInstanceId(String processInstanceId) {
        processInstanceRecordService.suspendProcessInstanceId(processInstanceId);
        return R.success();
    }

    /**
     * 完成节点事件
     *
     * @param recordParamDto
     * @return
     */
    @Override
    public R<Object> endNodeEvent(ProcessInstanceNodeRecordParamDto recordParamDto) {

        log.info("节点结束了：{}", JsonUtil.toJSONString(recordParamDto));

        //处理任务
        ProcessInstanceNodeRecord processInstanceNodeRecord = processNodeRecordService.getOne(QueryWrapper.create()
                .eq(ProcessInstanceNodeRecord::getProcessInstanceId, recordParamDto.getProcessInstanceId())
                .eq(ProcessInstanceNodeRecord::getStatus, ProcessInstanceNodeRecordStatusEnum.JXZ.getValue())
                .eq(ProcessInstanceNodeRecord::getNodeId, recordParamDto.getNodeId())
                .eq(ProcessInstanceNodeRecord::getTenantId, recordParamDto.getTenantId())
                .eq(ProcessInstanceNodeRecord::getExecutionId, recordParamDto.getExecutionId())
        );
        if (processInstanceNodeRecord != null) {
            TenantManager.withoutTenantCondition(() -> {
                //修改任务执行人员的状态
                processNodeRecordAssignUserService.updateChain()
                        .set(ProcessInstanceAssignUserRecord::getStatus, ProcessInstanceAssignUserRecordStatusEnum.WCL.getValue())
                        .set(ProcessInstanceAssignUserRecord::getTaskType, TaskTypeEnum.CANCEL.getValue())
                        .eq(ProcessInstanceAssignUserRecord::getProcessInstanceId, recordParamDto.getProcessInstanceId())
                        .eq(ProcessInstanceAssignUserRecord::getStatus, ProcessInstanceAssignUserRecordStatusEnum.JXZ.getValue())
                        .eq(ProcessInstanceAssignUserRecord::getNodeId, recordParamDto.getNodeId())
                        .eq(ProcessInstanceAssignUserRecord::getProcessTenantId, recordParamDto.getTenantId())
                        .eq(ProcessInstanceAssignUserRecord::getParentExecutionId, processInstanceNodeRecord.getExecutionId())
                        .update();
            });
        }
        return processNodeRecordService.endNodeEvent(recordParamDto);
    }

    /**
     * 节点取消
     *
     * @param recordParamDto
     * @return
     */
    @Transactional
    @Override
    public R<Object>    cancelNodeEvent(ProcessInstanceNodeRecordParamDto recordParamDto) {


        //处理任务
        List<ProcessInstanceNodeRecord> processInstanceNodeRecordList = processNodeRecordService

                .list(QueryWrapper.create().eq(ProcessInstanceNodeRecord::getProcessInstanceId, recordParamDto.getProcessInstanceId())
                        .eq(ProcessInstanceNodeRecord::getStatus, ProcessInstanceNodeRecordStatusEnum.JXZ.getValue())
                        .eq(ProcessInstanceNodeRecord::getNodeId, recordParamDto.getNodeId())
                        .eq(ProcessInstanceNodeRecord::getTenantId, recordParamDto.getTenantId())
                        .eq(ProcessInstanceNodeRecord::getExecutionId, recordParamDto.getExecutionId()));
        if (processInstanceNodeRecordList.size() > 1) {
            log.error("当前节点有多个进行中的，请查看:{}", JsonUtil.toJSONString(processInstanceNodeRecordList));
        }
        if (CollUtil.isNotEmpty(processInstanceNodeRecordList)) {
            Set<String> executionIdSet = processInstanceNodeRecordList.stream().map(ProcessInstanceNodeRecord::getExecutionId).collect(Collectors.toSet());
            //相关的用户任务置为已撤销

            TenantManager.withoutTenantCondition(() -> {
                processNodeRecordAssignUserService.updateChain()
                        .set(ProcessInstanceAssignUserRecord::getStatus, ProcessInstanceAssignUserRecordStatusEnum.WCL.getValue())
                        .set(ProcessInstanceAssignUserRecord::getTaskType, TaskTypeEnum.CANCEL.getValue())
                        .eq(ProcessInstanceAssignUserRecord::getProcessInstanceId, recordParamDto.getProcessInstanceId())
                        .eq(ProcessInstanceAssignUserRecord::getStatus, ProcessInstanceAssignUserRecordStatusEnum.JXZ.getValue())
                        .eq(ProcessInstanceAssignUserRecord::getNodeId, recordParamDto.getNodeId())
                        .eq(ProcessInstanceAssignUserRecord::getProcessTenantId, recordParamDto.getTenantId())
                        .in(ProcessInstanceAssignUserRecord::getParentExecutionId, executionIdSet)
                        .update();
                ;
            });


        }

        processNodeRecordService.cancelNodeEvent(recordParamDto);

        return R.success();
    }

    /**
     * 开始设置执行人
     *
     * @param processInstanceAssignUserRecordParamDto
     * @return
     */
    @Override
    public R<Object> createTaskEvent(ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto) {
        return processNodeRecordAssignUserService.createTaskEvent(processInstanceAssignUserRecordParamDto);
    }

    /**
     * 添加一个取消的任务--主要场景是节点审批人和发起人一致 不处理 但是要显示
     *
     * @param processInstanceAssignUserRecordParamDto
     * @return
     */
    @Override
    public R<Object> addCanceledTask(ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto) {
        return processNodeRecordAssignUserService.addCanceledTask(processInstanceAssignUserRecordParamDto);

    }

    /**
     * 任务结束事件
     *
     * @param processInstanceAssignUserRecordParamDto
     * @return
     */
    @Override
    public R<Object> taskCompletedEvent(ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto) {
        return processNodeRecordAssignUserService.taskCompletedEvent(processInstanceAssignUserRecordParamDto);
    }

    /**
     * 任务结束
     *
     * @param processInstanceAssignUserRecordParamDto
     * @return
     */
    @Override
    public R<Object> taskEndEvent(ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto) {
        return processNodeRecordAssignUserService.taskEndEvent(processInstanceAssignUserRecordParamDto);
    }


    /**
     * 实例结束
     *
     * @param processInstanceParamDto
     * @return
     */
    @Override
    public R<Object> processEndEvent(ProcessInstanceParamDto processInstanceParamDto) {
        return processInstanceService.processEndEvent(processInstanceParamDto);
    }

    /**
     * 变量修改了事件
     *
     * @param processInstanceVariableDto 流程实例变量对象
     * @return
     */
    @Override
    public R<Object> variableUpdatedEvent(ProcessInstanceVariableDto processInstanceVariableDto) {
        return processInstanceService.variableUpdatedEvent(processInstanceVariableDto);
    }

    /**
     * 查询流程管理员
     *
     * @param flowId
     * @return
     */
    @Override
    public R<String> queryProcessAdmin(String flowId) {
        Process process = processService.getByFlowId(flowId);
        return R.success(process.getAdminId());
    }

    /**
     * 查询流程管理员
     *
     * @param flowId
     * @return
     */
    @Override
    public R<NodeUser> queryProcessAdminNodeUser(String flowId) {
        Process process = processService.getByFlowId(flowId);
        NodeUser nodeUser = JsonUtil.parseArray(process.getAdmin(), NodeUser.class).get(0);
        return R.success(nodeUser);
    }

    /**
     * 查询流程设置
     *
     * @param flowId
     * @param tenantId
     * @return
     */
    @Override
    public R<FlowSettingDto> queryProcessSetting(String flowId, String tenantId) {
        Process process = processService.getByFlowId(flowId);
        FlowSettingDto flowSettingDto = process.getSettings();

        if (flowSettingDto == null) {
            return R.fail("该流程没有设置");
        }
        return R.success(flowSettingDto);
    }

    /**
     * 查询流程数据
     *
     * @param flowId
     * @return
     */
    @Override
    public R<ProcessDto> queryProcess(String flowId) {
        Process process = processService.getByFlowId(flowId);

        return R.success(BeanUtil.copyProperties(process, ProcessDto.class));
    }

    /**
     * 保存流程节点数据
     *
     * @param paramDataDto
     * @return
     */
    @Override
    public R<Object> saveParamData(ParamDataDto paramDataDto) {
        return processNodeDataService.saveParamData(paramDataDto);
    }

    /**
     * 根据条件组key查询 所有内容
     *
     * @param paramGroupKey
     * @param tenantId
     * @return
     */
    @Override
    public R<List<ParamDataDto>> queryParamListByGroupKey(String paramGroupKey, String tenantId) {
        return processNodeDataService.queryByGroupKey(paramGroupKey, tenantId);
    }

    /***
     * 获取节点数据
     * @param paramGroupKey
     * @param paramKey
     * @param tenantId
     * @return
     */
    @Override
    public R<String> getParamValue(String paramGroupKey, String paramKey, String tenantId) {
        return processNodeDataService.getParamValue(paramGroupKey, paramKey, StrUtil.blankToDefault(tenantId, TenantUtil.get()));
    }


    /**
     * 查询执行人id --审批节点策略里用到了
     *
     * @param assignUserParamDto
     * @return
     */
    @Override
    public R<List<String>> queryAssignUserIdList(AssignUserParamDto assignUserParamDto) {


        List<String> userIdList = new ArrayList<>();

        ApprovalNodeAssignedTypeStrategy strategy =
                ApprovalNodeAssignedTypeStrategyFactory.getStrategy(assignUserParamDto.getType());
        if (strategy != null) {
            List<NodeUser> nodeUserList = strategy.handle(assignUserParamDto.getNode(), assignUserParamDto.getProcessInstanceId(),
                    assignUserParamDto.getParamMap(), assignUserParamDto.getFlowId(), TenantUtil.get(), TenantUtil.get());

            List<NodeFormatUserVo> nodeFormatUserVos = NodeStrategyFactory.getStrategy(NodeTypeEnum.APPROVAL.getValue()).buildBatchUser(nodeUserList,
                    false, TenantUtil.get(), true);
            List<String> collect = nodeFormatUserVos.stream().map(NodeFormatUserVo::getId).collect(Collectors.toList());
            userIdList.addAll(collect);


        }
        return R.success(userIdList);
    }

    /**
     * 查询所有的租户id
     *
     * @return
     */
    @Override
    public R<List<String>> queryAllTenantIdList() {
        return localTenantService.queryAllTenantIdList();
    }

    /**
     * 根据当前日期计算多少个工作日之后的日期
     *
     * @param day
     * @return
     */
    @Override
    public R<Date> getDueDateFromNow(int day, Date startDate) {
        return workDateService.getDueDateFromNow(day, startDate);
    }

    /**
     * 构建数据标题
     *
     * @param buildDataTitleParamDto
     * @return
     */
    @Override
    public R<String> buildProcessInstanceDataTitle(BuildDataTitleParamDto buildDataTitleParamDto) {
        Process process = processService.getByFlowId(buildDataTitleParamDto.getFlowId());
        Map<String, Object> variables = buildDataTitleParamDto.getVariables();
        String tenantId = buildDataTitleParamDto.getTenantId();
        String startUserId = buildDataTitleParamDto.getStartUserId();

        FlowSettingDto settings = process.getSettings();
        FlowSettingDto.DataTileConfig dataTileConfig = settings.getDataTileConfig();
        if (dataTileConfig == null) {
            return R.success(process.getName());
        }
        String dataTitle = dataTileConfig.getDataContent();
        if (StrUtil.isBlank(dataTitle)) {
            return R.success(process.getName());
        }
        //表单
        String formItems = process.getFormItems();
        List<FormItemVO> formItemVOS = JsonUtil.parseArray(formItems, FormItemVO.class);
        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(startUserId, tenantId);


        //变量
        cn.hutool.core.lang.Dict params = Dict.create()
                .set("starterName", userDto.getName())
                .set("processName", process.getName())
                .set("startTime", DateUtil.formatDateTime(new Date()))
                .set("startDate", DateUtil.formatDate(new Date()));
        for (FormItemVO formItemVO : formItemVOS) {
            Object o = variables.get(formItemVO.getId());
            if (o == null) {
                params.set(StrUtil.format("FORM{}", formItemVO.getId()), "");
            }else{
                String s = FormStrategyFactory.getStrategy(formItemVO.getType()).printShow(formItemVO, o);
                params.set(StrUtil.format("FORM{}", formItemVO.getId()), s);

            }
        }

        ExpressionParser parser = new SpelExpressionParser();

        StandardEvaluationContext context = new StandardEvaluationContext(params);
        context.addPropertyAccessor(new PropertyAccessor() {
            @Override
            public boolean canRead(EvaluationContext context, Object target, String name) throws AccessException {
                return true;
            }

            @Override
            public TypedValue read(EvaluationContext context, Object target, String name) throws AccessException {
                Map<?, ?> map = (Map<?, ?>) target;
                Object value = map.get(name);
                return new TypedValue(value);
            }

            @Override
            public boolean canWrite(EvaluationContext context, Object target, String name) throws AccessException {
                return false;
            }

            @Override
            public void write(EvaluationContext context, Object target, String name, Object newValue) throws AccessException {

            }

            @Override
            public Class<?>[] getSpecificTargetClasses() {
                return new Class[]{Map.class};
            }
        });
        ParserContext parserContext = new ParserContext() {
            @Override
            public boolean isTemplate() {
                return true;
            }

            @Override
            public String getExpressionPrefix() {
                return "${";
            }

            @Override
            public String getExpressionSuffix() {
                return "}";
            }
        };

        String value = (String) parser.parseExpression(dataTitle, parserContext).getValue(context);
        return R.success(value);
    }

    /**
     * 保存用户签署记录
     *
     * @param processInstanceSignContractUserRecordDtoList
     * @return
     */
    @Override
    public R<Object> saveSignContractUserRecordList(List<ProcessInstanceSignContractUserRecordDto> processInstanceSignContractUserRecordDtoList) {

        List<ProcessInstanceSignContractUserRecord> dbList = processInstanceSignContractUserRecordConvert.toDbList(processInstanceSignContractUserRecordDtoList);

        processInstanceSignContractUserRecordService.saveBatch(dbList);
        return R.success();
    }

    /**
     * 记录签署合同任务数据 并返回签署类型
     *
     * @param signContractTaskParam
     * @return
     */
    @Override
    public R<String> saveSignContractTaskDataAndReturnSealType(SignContractTaskParam signContractTaskParam) {
        return processInstanceSignContractUserRecordService.saveSignContractTaskDataAndReturnSealType(signContractTaskParam);
    }

    /**
     * 根据印章类型 查询印章管理员
     *
     * @param sealType
     */
    @Override
    public R<String> querySealAdministrator(String sealType) {

       return  corpCertService.queryAdminIdBySealType(sealType);
    }

    /**
     * 合同签署完成事件通知
     *
     * @param param
     * @return
     */
    @Override
    public R<Object> signContractFinishedEvent(SignContractFinishedParam param) {
        return processInstanceSignContractRecordService.signContractFinishedEvent(param);
    }
}
