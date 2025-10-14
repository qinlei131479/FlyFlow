package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.constants.ProcessInstanceRecordStatusEnum;
import cc.flyflow.biz.entity.*;
import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.biz.local.service.ILocalUserService;
import cc.flyflow.biz.service.*;
import cc.flyflow.biz.utils.CoreHttpUtil;
import cc.flyflow.biz.utils.UserUtil;
import cc.flyflow.biz.vo.FormGroupVo;
import cc.flyflow.biz.vo.ProcessDataQueryVO;
import cc.flyflow.biz.vo.ProcessInstanceCopyVo;
import cc.flyflow.biz.vo.ProcessInstanceRecordVO;
import cc.flyflow.common.constants.*;
import cc.flyflow.common.dto.*;
import cc.flyflow.common.dto.flow.FormItemVO;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.node.parent.SuperUserRootNode;
import cc.flyflow.common.dto.task.QueryFinishedTaskParamDto;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.dto.third.PageResultDto;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.dto.third.UserPropertyDto;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.TenantUtil;
import cc.flyflow.common.utils.ThreadLocalUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

import static cc.flyflow.biz.entity.table.DeptUserTableDef.DEPT_USER;
import static cc.flyflow.biz.entity.table.ProcessFormTableDef.PROCESS_FORM;
import static cc.flyflow.biz.entity.table.ProcessInstanceRecordTableDef.PROCESS_INSTANCE_RECORD;
import static cc.flyflow.biz.entity.table.UserLabelTableDef.USER_LABEL;
import static cc.flyflow.biz.entity.table.UserPostTableDef.USER_POST;
import static cc.flyflow.biz.entity.table.UserRoleTableDef.USER_ROLE;
import static cc.flyflow.biz.entity.table.UserTableDef.USER;

@Service
@Slf4j
public class CombinationGroupServiceImpl implements ICombinationGroupService {
    @Resource
    private IProcessGroupService processGroupService;

    @Resource
    private ILocalUserService userService;

    @Resource
    private IProcessMainService processMainService;

    @Resource
    private IProcessService processService;

    @Resource
    private IProcessStarterService processStarterService;
    @Resource
    private IProcessSubProcessService processSubProcessService;


    @Resource
    private Executor executor;

    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;

    @Resource
    private IProcessFormService processFormService;


    @Resource
    private IParamDataService processNodeDataService;
    @Resource
    private IProcessInstanceCopyService processCopyService;

    /**
     * 根据部门id集合和角色id集合 获取用户列表
     *
     * @param deptIdList  部门id集合
     * @param roleIdList  角色key集合
     * @param postIdList
     * @param labelIdList
     * @return
     */
    @Override
    public R<List<UserPropertyDto>> queryUserListByDeptIdListAndRoleIdList(List<String> deptIdList, List<String> roleIdList, List<String> postIdList, List<List<String>> labelIdList) {


        QueryWrapper queryWrapper = QueryWrapper.create().select(USER.ID.as(UserPropertyDto::getUserId), USER.NAME.as(UserPropertyDto::getUserName))
                .from(USER.as("u"));
        if (CollUtil.isNotEmpty(deptIdList)) {
            queryWrapper.select(DEPT_USER.DEPT_ID.as(UserPropertyDto::getDeptId))
                    .innerJoin(DEPT_USER.as("du")).on(DEPT_USER.USER_ID.eq(USER.ID))
                    .where(DEPT_USER.DEPT_ID.in(deptIdList));
        }
        if (CollUtil.isNotEmpty(roleIdList)) {

            queryWrapper.select(USER_ROLE.ROLE_ID.as(UserPropertyDto::getRoleId))
                    .innerJoin(USER_ROLE.as("ur")).on(USER_ROLE.USER_ID.eq(USER.ID))
                    .where(USER_ROLE.ROLE_ID.in(roleIdList));
        }
        if (CollUtil.isNotEmpty(postIdList)) {

            queryWrapper.select(USER_POST
                            .POST_ID.as(UserPropertyDto::getPostId))
                    .innerJoin(USER_POST.as("up")).on(USER_POST.USER_ID.eq(USER.ID))
                    .where(USER_POST.POST_ID.in(postIdList));
        }
        if (CollUtil.isNotEmpty(labelIdList)) {
            Set<String> collect =
                    labelIdList.stream().map(w -> StrUtil.format("{}{}{}", w.get(0), StringPool.PIPE, w.get(1))).collect(Collectors.toSet());

            queryWrapper.select(USER_LABEL
                                    .LABEL_KEY.as(UserPropertyDto::getLabelId),
                            USER_LABEL
                                    .LABEL_GROUP_KEY.as(UserPropertyDto::getLabelGroupId)
                    )
                    .innerJoin(USER_LABEL.as("ul")).on(USER_LABEL.USER_ID.eq(USER.ID))
                    .where(USER_LABEL.QUERY_LABEL_KEY.in(collect));
        }
        List<UserPropertyDto> userPropertyDtos = userService.listAs(queryWrapper, UserPropertyDto.class);
        return R.success(userPropertyDtos);
    }

    /**
     * 查询表单组包含流程
     *
     * @param hidden
     * @return 表单组数据
     */
    @Override
    public R<List<FormGroupVo>> listGroupWithProcess(Boolean hidden) {

        List<FormGroupVo> formGroupVos = new LinkedList<>();

        List<ProcessGroup> processGroupList = processGroupService
                .list(QueryWrapper.create().eq(ProcessGroup::getTenantId, TenantUtil.get())
                        .orderBy(ProcessGroup::getSort, false));

        processGroupList.forEach(group -> {
            FormGroupVo formGroupVo = FormGroupVo.builder()
                    .id((group.getId()))
                    .name(group.getGroupName())
                    .items(new LinkedList<>())
                    .build();
            formGroupVos.add(formGroupVo);

            List<Process> processList = processService
                    .list(QueryWrapper.create().select(Process::getStop,
                                    Process::getFlowId,
                                    Process::getRangeShow,
                                    Process::getUniqueId,
                                    Process::getName,
                                    Process::getLogo,
                                    Process::getUpdateTime,
                                    Process::getRemark,
                                    Process::getId
                            ).eq(Process::getGroupId, group.getId())
                            .eq(Process::getTenantId, TenantUtil.get())
                            .eq(Process::getHidden, YesNoEnum.convertFromBoolean(hidden), hidden != null)
                            .eq(Process::getStop, YesNoEnum.NO.getValue())
                            .orderBy(Process::getSort, true).orderBy(Process::getCreateTime, false));

            processList.forEach(process -> {


                formGroupVo.getItems().add(FormGroupVo.FlowVo.builder()
                        .flowId(process.getFlowId())
                        .rangeShow(process.getRangeShow())
                        .name(process.getName())
                        .logo(process.getLogo())
                        .remark(process.getRemark())
                        .stop(process.getStop())
                        .uniqueId(process.getUniqueId())
                        .updated(process.getUpdateTime())
                        .build());
            });
        });
        return R.success(formGroupVos);
    }

    /**
     * 查询流程组和主流程
     *
     * @return
     */
    @Override
    public R<List<FormGroupVo>> listGroupWithProcessMain() {

        List<FormGroupVo> formGroupVos = new LinkedList<>();

        List<ProcessGroup> processGroupList = processGroupService

                .list(QueryWrapper.create().eq(ProcessGroup::getTenantId, TenantUtil.get())
                        .orderBy(ProcessGroup::getSort, false));

        processGroupList.forEach(group -> {
            FormGroupVo formGroupVo = FormGroupVo.builder()
                    .id((group.getId()))
                    .name(group.getGroupName())
                    .items(new LinkedList<>())
                    .build();
            formGroupVos.add(formGroupVo);

            List<ProcessMain> processMainList = processMainService
                    .list(QueryWrapper.create().eq(ProcessMain::getTenantId, TenantUtil.get())
                            .eq(ProcessMain::getGroupId, group.getId())
                            .eq(ProcessMain::getTenantId, TenantUtil.get())
                            .orderBy(ProcessMain::getSort, true).orderBy(ProcessMain::getCreateTime, false));

            processMainList.forEach(processMain -> {

                List<Process> processList = processService

                        .list(QueryWrapper.create().select(Process::getStop,
                                        Process::getSettings,
                                        Process::getFlowId,
                                        Process::getUniqueId,
                                        Process::getRemark,
                                        Process::getId
                                ).eq(Process::getUniqueId, processMain.getUniqueId())
                                .eq(Process::getTenantId, TenantUtil.get())
                                .eq(Process::getHidden
                                        , YesNoEnum.NO.getValue()).orderBy(Process::getUpdateTime, false));
                Process process = null;
                {
                    process = processList.stream().filter(w -> !w.getStop()).findAny().orElse(null);
                    if (process == null) {
                        process = processList.get(0);
                    }
                }

                FlowSettingDto flowSettingDto = process.getSettings();

                Boolean reportEnable = false;

                if (flowSettingDto != null) {
                    FlowSettingDto.Report report = flowSettingDto.getReport();


                    if (report != null) {
                        reportEnable = report.getEnable();
                    }

                } else {
                    log.info("流程设置为空:{}", process.getFlowId());
                }

                formGroupVo.getItems().add(FormGroupVo.FlowVo.builder()
                        .flowId(process.getFlowId())
                        .uniqueId(process.getUniqueId())
                        .rangeShow(processMain.getRangeShow())
                        .name(processMain.getName())
                        .remark(process.getRemark())
                        .logo(processMain.getLogo())
                        .reportEnable(reportEnable)
                        .stop(process.getStop())
                        .uniqueId(processMain.getUniqueId())
                        .updated(processMain.getUpdateTime())
                        .build());
            });
        });
        return R.success(formGroupVos);
    }

    /**
     * 搜索流程
     *
     * @param word 关键词
     * @return
     */
    @Override
    public R<List<FormGroupVo.FlowVo>> searchFlowList(String word) {

        List<ProcessMain> processMainList = processMainService
                .list(QueryWrapper.create().eq(ProcessMain::getTenantId, TenantUtil.get())
                        .like(ProcessMain::getName, word)
                        .orderBy(ProcessMain::getSort, true).orderBy(ProcessMain::getCreateTime, false));

        List<FormGroupVo.FlowVo> flowVoList = new ArrayList<>();


        for (ProcessMain processMain : processMainList) {

            List<Process> processList = processService

                    .list(QueryWrapper.create().
                            select(Process::getStop,
                                    Process::getSettings,
                                    Process::getFlowId,
                                    Process::getUniqueId,
                                    Process::getRemark,
                                    Process::getId
                            )
                            .eq(Process::getUniqueId, processMain.getUniqueId())
                            .eq(Process::getTenantId, TenantUtil.get())
                            .eq(Process::getHidden
                                    , YesNoEnum.NO.getValue()).orderBy(Process::getUpdateTime, false));

            Process process = null;
            {
                process = processList.stream().filter(w -> !w.getStop()).findAny().orElse(null);
                if (process == null) {
                    process = processList.get(0);
                }
            }

            FlowSettingDto flowSettingDto = process.getSettings();

            Boolean reportEnable = false;

            if (flowSettingDto != null) {
                FlowSettingDto.Report report = flowSettingDto.getReport();


                if (report != null) {
                    reportEnable = report.getEnable();
                }

            } else {
                log.info("流程设置为空:{}", process.getFlowId());
            }

            FormGroupVo.FlowVo flowVo = FormGroupVo.FlowVo.builder()
                    .flowId(process.getFlowId())
                    .uniqueId(process.getUniqueId())
                    .rangeShow(processMain.getRangeShow())
                    .name(processMain.getName())
                    .remark(process.getRemark())
                    .logo(processMain.getLogo())
                    .reportEnable(reportEnable)
                    .stop(process.getStop())
                    .uniqueId(processMain.getUniqueId())
                    .updated(processMain.getUpdateTime())
                    .build();

            flowVoList.add(flowVo);
        }

        return R.success(flowVoList);
    }

    /**
     * 查询所有我可以发起的表单组
     *
     * @return
     */
    @Override
    public R<List<FormGroupVo>> listCurrentUserStartGroup() {


        String userId = UserUtil.getCurrentUserId();

        UserDto user = ApiStrategyFactory.getStrategy().getUser(userId, null);

        List<FormGroupVo> formGroupVos = new LinkedList<>();

        List<ProcessGroup> processGroupList = processGroupService
                .list(QueryWrapper.create().eq(ProcessGroup::getTenantId, TenantUtil.get())
                        .orderBy(ProcessGroup::getSort, false));

        processGroupList.forEach(group -> {
            FormGroupVo formGroupVo = FormGroupVo.builder()
                    .id((group.getId()))
                    .name(group.getGroupName())
                    .items(new LinkedList<>())
                    .build();
            formGroupVos.add(formGroupVo);

            List<Process> processList = processService

                    .list(QueryWrapper.create().
                            select(Process::getStop,
                                    Process::getSettings,
                                    Process::getFlowId,
                                    Process::getUniqueId,
                                    Process::getName,
                                    Process::getLogo,
                                    Process::getUpdateTime,
                                    Process::getRemark,
                                    Process::getId
                            )
                            .eq(Process::getTenantId, TenantUtil.get())
                            .eq(Process::getGroupId, group.getId())
                            .eq(Process::getHidden, YesNoEnum.NO.getValue())
                            .eq(Process::getStop, YesNoEnum.NO.getValue())
                            .orderBy(Process::getSort, true)
                            .orderBy(Process::getCreateTime, false));

            Map<String, Boolean> existMap = new ConcurrentHashMap<>();

            if (!processList.isEmpty()) {
                List<String> idList = processList.stream().map(BaseEntity::getId).collect(Collectors.toList());
                //查询发起人集合
                List<ProcessStarter> processStarterList = processStarterService
                        .list(QueryWrapper.create().eq(ProcessStarter::getTenantId, TenantUtil.get())
                                .in(ProcessStarter::getProcessId, idList));
                Map<String, List<ProcessStarter>> groupmap = processStarterList.stream().collect(Collectors.groupingBy(ProcessStarter::getProcessId));


                List<CompletableFuture> completableFutureList = new ArrayList<>(processList.size());
                for (Process process : processList) {

                    CompletableFuture<Boolean> future = CompletableFuture.supplyAsync(() -> {


                        try {

                            //判断是否只能主流程发起
                            FlowSettingDto flowSettingDto = process.getSettings();


                            if (flowSettingDto.getOnlyAutoInitiate()) {
                                existMap.put(process.getId(), false);
                                return true;
                            }


                            List<ProcessStarter> processStarters = groupmap.get(process.getId());
                            if (processStarters == null) {
                                existMap.put(process.getId(), true);
                                return true;
                            }
                            boolean match =
                                    processStarters.stream().anyMatch(w -> w.getTypeId().equals(userId) && w.getType().equals(NodeUserTypeEnum.USER.getValue()));
                            if (match) {
                                existMap.put(process.getId(), true);
                                return true;

                            }
                            Set<String> deptIdSet = new HashSet<>();

                            //需要查询包含子级的部门id
                            List<String> queryChildrenDeptIdList = new ArrayList<>();
                            for (ProcessStarter processStarter : processStarters) {
                                if (processStarter.getType().equals(NodeUserTypeEnum.DEPT.getValue())) {
                                    deptIdSet.add(processStarter.getTypeId());
                                    //包含下级
                                    if (processStarter.getContainChildrenDept()) {
                                        queryChildrenDeptIdList.add(processStarter.getTypeId());

                                    }
                                }
                            }


                            List<DeptDto> deptList = ApiStrategyFactory.getStrategy().batchLoadChildDept(queryChildrenDeptIdList);


                            deptIdSet.addAll(deptList.stream().map(DeptDto::getId).collect(Collectors.toSet()));


                            //判断部门交集
                            List<String> userDeptIdList = user.getDeptIdList();
                            existMap.put(process.getId(), !CollUtil.intersection(userDeptIdList, deptIdSet).isEmpty());

                            return true;
                        } catch (Exception e) {
                            log.error("ERROR", e);
                            existMap.put(process.getId(), false);

                            return false;
                        }

                    }, executor);
                    completableFutureList.add(future);

                }
                CompletableFuture.allOf(ArrayUtil.toArray(completableFutureList, CompletableFuture.class)).join();

            }


            processList.forEach(process -> {

                log.debug("existMap:{}  process:{}", JsonUtil.toJSONString(existMap), JsonUtil.toJSONString(process));

                if (!existMap.get(process.getId())) {
                    return;
                }

                formGroupVo.getItems().add(FormGroupVo.FlowVo.builder()
                        .flowId(process.getFlowId())
                        .uniqueId(process.getUniqueId())
                        .name(process.getName())
                        .logo(process.getLogo())
                        .remark(process.getRemark())
                        .stop(process.getStop())
                        .updated(process.getUpdateTime())
                        .build());
            });
        });
        return R.success(formGroupVos);
    }

    /**
     * 删除主流程
     *
     * @param uniqueId
     * @return
     */
    @Transactional
    @Override
    public R deleteProcessMain(String uniqueId) {

        List<Process> processList = processService

                .list(QueryWrapper.create().
                        select(Process::getStop,
                                Process::getFlowId,
                                Process::getUniqueId,
                                Process::getName,
                                Process::getLogo,
                                Process::getUpdateTime,
                                Process::getRemark,
                                Process::getId
                        )
                        .eq(Process::getUniqueId, uniqueId));
        if (CollUtil.isEmpty(processList)) {
            return R.fail("未查询到要删除的流程");
        }
        List<String> flowIdList = processList.stream().map(Process::getFlowId).collect(Collectors.toList());

        //判断是否是其他流程的子流程
        List<ProcessSubProcess> processSubProcessList = processSubProcessService.list(QueryWrapper.create().in(ProcessSubProcess::getSubFlowId, flowIdList));

        if (CollUtil.isNotEmpty(processSubProcessList)) {
            List<String> list = processSubProcessList.stream().map(ProcessSubProcess::getFlowId).collect(Collectors.toList());
            List<Process> notHiddenList = processService.queryChain()
                    .in(Process::getFlowId, list)
                    .eq(Process::getHidden, false)
                    .list();
            if(CollUtil.isNotEmpty(notHiddenList)){
                Process process = notHiddenList.get(0);
                return R.fail(CharSequenceUtil.format("当前流程是流程【{}】的子流程，删除之后流程【{}】无法正常运行，请先修改", process.getName(), process.getName()));

            }

        }
        processMainService

                .remove(QueryWrapper.create().eq(ProcessMain::getUniqueId, uniqueId)
                        .eq(ProcessMain::getTenantId, TenantUtil.get()));
        processService.updateChain().set(Process::getHidden, true)
                .eq(Process::getHidden, YesNoEnum.NO.getValue())
                .eq(Process::getUniqueId, uniqueId)
                .eq(Process::getTenantId, TenantUtil.get())
                .update();
        return R.success();
    }

    /**
     * 递归删除
     * @param flowIdSet
     * @return
     */
//    private List<String> getSubFlowId(List<String> flowIdSet){
//
//        List<String> list=new ArrayList<>();
//
//        List<ProcessSubProcess> processSubProcessList = processSubProcessService.lambdaQuery()
//                .eq(ProcessSubProcess::getTenantId, TenantUtil.get())
//                .in(ProcessSubProcess::getFlowId, flowIdSet)
//                .list();
//
//        List<String> collect = processSubProcessList.stream().map(ProcessSubProcess::getSubFlowId).collect(Collectors.toList());
//        if(!collect.isEmpty()){
//            list.addAll(collect);
//            List<String> subFlowId = getSubFlowId(collect);
//            list.addAll(subFlowId);
//        }
//
//        return list;
//    }

    /**
     * 清理所有流程
     *
     * @param uniqueId 流程唯一id
     * @return
     */
    @Transactional
    @Override
    public R clear(String uniqueId) {

        String tenantId = TenantUtil.get();
        List<Process> processList = processService

                .list(QueryWrapper.create().
                        select(Process::getStop,
                                Process::getFlowId,
                                Process::getUniqueId,
                                Process::getName,
                                Process::getLogo,
                                Process::getUpdateTime,
                                Process::getRemark,
                                Process::getId
                        )
                        .eq(Process::getUniqueId, uniqueId)
                        .eq(Process::getTenantId, tenantId));
        if (CollUtil.isEmpty(processList)) {
            return R.success();
        }
        List<String> flowIdList = processList.stream().map(Process::getFlowId).collect(Collectors.toList());



        List<String> processIdList = processList.stream().map(Process::getId).collect(Collectors.toList());


        String userId = UserUtil.getCurrentUserId();
        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(userId, tenantId);


        //清理flowable
        ClearProcessParamDto clearProcessParamDto = new ClearProcessParamDto();
        clearProcessParamDto.setFlowIdList(flowIdList);
        clearProcessParamDto.setUserId(userId);
        clearProcessParamDto.setUserName(userDto.getName());


        R r = CoreHttpUtil.clearProcess(clearProcessParamDto);
        if (!r.isOk()) {
            throw new RuntimeException("清理流程失败");
        }
        Map<String, IProcessClearService> serviceMap = SpringUtil.getBeansOfType(IProcessClearService.class);
        for (Map.Entry<String, IProcessClearService> entry : serviceMap.entrySet()) {
            entry.getValue().clearProcess(uniqueId, flowIdList, processIdList, tenantId, null);
        }

        return R.success();
    }

    /**
     * 删除流程实例
     *
     * @param processInstanceId
     * @return
     */
    @Transactional
    @Override
    public R deleteProcessInstance(String processInstanceId) {
        String tenantId = TenantUtil.get();


        String userId = UserUtil.getCurrentUserId();
        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(userId, tenantId);


        //清理flowable
        ClearProcessParamDto clearProcessParamDto = new ClearProcessParamDto();
        clearProcessParamDto.setFlowIdList(null);
        clearProcessParamDto.setUserId(userId);
        clearProcessParamDto.setUserName(userDto.getName());
        clearProcessParamDto.setProcessInstanceIdList(CollUtil.newArrayList(processInstanceId));


        R r = CoreHttpUtil.clearProcess(clearProcessParamDto);
        if (!r.isOk()) {
            throw new RuntimeException("清理流程失败");
        }
        Map<String, IProcessClearService> serviceMap = SpringUtil.getBeansOfType(IProcessClearService.class);
        for (Map.Entry<String, IProcessClearService> entry : serviceMap.entrySet()) {
            entry.getValue().clearProcess(null, null, null, tenantId, CollUtil.newArrayList(processInstanceId));
        }

        return R.success();
    }

    /**
     * 查询当前登录用户的待办任务
     *
     * @param pageVO
     * @return
     */
    @Override
    public R queryTodoTaskList(TodoTaskQueryParamDto pageVO) {

        pageVO.setAssign(UserUtil.getCurrentUserId());

        R<cc.flyflow.common.dto.third.PageResultDto<TaskDto>> r = CoreHttpUtil.queryTodoTask(pageVO);


        cc.flyflow.common.dto.third.PageResultDto<TaskDto> pageResultDto = r.getData();
        List<TaskDto> records = pageResultDto.getRecords();
        if (CollUtil.isEmpty(records)) {
            return R.success(pageResultDto);

        }


        Set<String> processInstanceIdSet = records.stream().map(TaskDto::getProcessInstanceId).collect(Collectors.toSet());

        //流程实例记录


        List<ProcessInstanceRecord> processInstanceRecordList = TenantManager.withoutTenantCondition(() -> {
            return processInstanceRecordService

                    .list(QueryWrapper.create().select(PROCESS_INSTANCE_RECORD.DEFAULT_COLUMNS).in(ProcessInstanceRecord::getProcessInstanceId, processInstanceIdSet))
                    ;
        });


        //流程配置
        Set<String> flowIdSet = processInstanceRecordList.stream().map(ProcessInstanceRecord::getFlowId).collect(Collectors.toSet());
        Set<String> tenantIdSet = processInstanceRecordList.stream().map(ProcessInstanceRecord::getTenantId).collect(Collectors.toSet());


        List<ProcessForm> processFormList = new ArrayList<>();
        if (StrUtil.equals(ThreadLocalUtil.getRequestFrom(), RequestFromEnum.H5.getValue())) {
//查询表单
            processFormList = TenantManager.withoutTenantCondition(() -> {
                return processFormService.queryChain()
                        .select(PROCESS_FORM.ALL_COLUMNS)
                        .in(ProcessForm::getFlowId, flowIdSet)
                        .in(ProcessForm::getTenantId, tenantIdSet)
                        .le(ProcessForm::getSortIndex, 5)
                        .orderBy(ProcessForm::getRequired, false)
                        .orderBy(ProcessForm::getSortIndex, true)
                        .list();
            });

        }

        for (TaskDto record : records) {


            ProcessInstanceRecord processInstanceRecord = processInstanceRecordList.stream().filter(w -> StrUtil.equals(w.getProcessInstanceId(),
                    record.getProcessInstanceId())).findAny().orElse(null);
            String nodeId = record.getNodeId();
            if (processInstanceRecord != null) {

                record.setProcessName(processInstanceRecord.getName());


                UserDto startUser = ApiStrategyFactory.getStrategy().getUser(processInstanceRecord.getUserId(), processInstanceRecord.getTenantId());

                record.setRootUserId(processInstanceRecord.getUserId());
                record.setGroupName(processInstanceRecord.getGroupName());
                record.setRootUserName(startUser.getName());
                record.setRootUserAvatarUrl(startUser.getAvatarUrl());
                record.setStartTime(processInstanceRecord.getCreateTime());
                record.setStartTimeShow(cc.flyflow.common.utils.DateUtil.dateShow(processInstanceRecord.getCreateTime()));
                record.setProcessInstanceBizCode(processInstanceRecord.getProcessInstanceBizCode());


            }


            //进行中  查询谁在处理
            List<TaskDto> taskDtoList = CoreHttpUtil.queryTaskAssignee(null, record.getProcessInstanceId(), null,
                    null, false).getData();


            if (StrUtil.equals(ThreadLocalUtil.getRequestFrom(), RequestFromEnum.H5.getValue())) {
                //待办任务  查询当前流程中 都有谁在处理任务
                if (!taskDtoList.isEmpty()) {
                    //正则处理人
                    Set<String> taskAssign =
                            taskDtoList.stream().map(TaskDto::getAssign).filter(StrUtil::isNotBlank).collect(Collectors.toSet());
                    if (CollUtil.isNotEmpty(taskAssign)) {
                        //待办任务 肯定有当前登录人
                        UserDto userDto1 = ApiStrategyFactory.getStrategy().getUser(UserUtil.getCurrentUserId(), TenantUtil.get());
                        if (taskAssign.size() == 1) {
                            record.setTaskAssignShow(userDto1.getName());
                        } else {
                            String format = StrUtil.format("{}等{}人", userDto1.getName(), taskAssign.size());
                            record.setTaskAssignShow(format);
                        }
                    }

                }
            }

            {
                //节点下是否有人员
                record.setContainTaskAssigneeOfCurrentNode(false);

                if (!taskDtoList.isEmpty()) {
                    //当前节点处理人
                    Set<String> taskAssign =
                            taskDtoList.stream().filter(w->StrUtil.equals(w.getNodeId(),nodeId)).map(TaskDto::getAssign).filter(StrUtil::isNotBlank).collect(Collectors.toSet());
                    if (CollUtil.isNotEmpty(taskAssign)) {
                        //有人员
                        record.setContainTaskAssigneeOfCurrentNode(true);
                    }

                }
            }


            //只有H5请求才在列表显示表单数据
            if (StrUtil.equals(ThreadLocalUtil.getRequestFrom(), RequestFromEnum.H5.getValue())) {
                //是否是子流程发起任务
                Map<String, Object> paramMap = record.getParamMap();


                ProcessForm processForm = processFormList.stream().filter(w -> StrUtil.equals(w.getFlowId(), record.getFlowId())).findFirst().orElse(null);
                List<FormItemVO> collect = processFormList.stream().filter(w -> StrUtil.equals(w.getFlowId(), record.getFlowId()))
                        .map(ProcessForm::getContent).collect(Collectors.toList());
                if (CollUtil.isNotEmpty(collect)) {
                    List<Dict> formValueShowList = getFormValueShowList(collect, record.getFlowId(), record.getNodeId(), paramMap, processForm.getTenantId());

                    record.setFormValueShowList(formValueShowList);
                }
            }

        }


        return R.success(pageResultDto);
    }

    /**
     * 查询已办任务
     *
     * @param pageVO
     * @return
     */
    @Override
    public R queryFinishedTaskList(QueryFinishedTaskParamDto pageVO) {
        pageVO.setCurrentUserId(UserUtil.getCurrentUserId());

        R<cc.flyflow.common.dto.third.PageResultDto<TaskDto>> r = CoreHttpUtil.queryCompletedTask(pageVO);


        PageResultDto<TaskDto> pageResultDto = r.getData();
        List<TaskDto> records = pageResultDto.getRecords();
        if (CollUtil.isEmpty(records)) {
            return R.success(pageResultDto);

        }


        Set<String> processInstanceIdSet = records.stream().map(TaskDto::getProcessInstanceId).collect(Collectors.toSet());

        //流程实例记录
        List<ProcessInstanceRecord> processInstanceRecordList = TenantManager.withoutTenantCondition(() -> {
            return processInstanceRecordService.list(QueryWrapper.create().select(PROCESS_INSTANCE_RECORD.DEFAULT_COLUMNS).in(ProcessInstanceRecord::getProcessInstanceId,
                    processInstanceIdSet));
        });

        List<UserDto> startUserList = new ArrayList<>();
        {
            for (ProcessInstanceRecord processInstanceRecord : processInstanceRecordList) {
                UserDto userDto = ApiStrategyFactory.getStrategy().getUser(processInstanceRecord.getUserId(), processInstanceRecord.getTenantId());
                if (userDto != null) {
                    startUserList.add(userDto);
                }
            }
        }
        //流程配置
        Set<String> flowIdSet = processInstanceRecordList.stream().map(ProcessInstanceRecord::getFlowId).collect(Collectors.toSet());
        Set<String> processInstanceTenantIdSet = processInstanceRecordList.stream().map(BaseEntity::getTenantId).collect(Collectors.toSet());


        List<ProcessForm> processFormList = new ArrayList<>();
        if (StrUtil.equals(ThreadLocalUtil.getRequestFrom(), RequestFromEnum.H5.getValue())) {
//查询表单
            processFormList =
                    TenantManager.withoutTenantCondition(() -> {
                        return processFormService.queryChain()
                                .select(PROCESS_FORM.ALL_COLUMNS)

                                .in(ProcessForm::getFlowId, flowIdSet)
                                .in(ProcessForm::getTenantId, processInstanceTenantIdSet)
                                .le(ProcessForm::getSortIndex, 5)
                                .orderBy(ProcessForm::getRequired, false)
                                .orderBy(ProcessForm::getSortIndex, true)
                                .list();
                    });

        }

        for (TaskDto record : records) {

            ProcessInstanceRecord processInstanceRecord = processInstanceRecordList.stream().filter(w -> StrUtil.equals(w.getProcessInstanceId(),
                    record.getProcessInstanceId())).findAny().orElse(null);

            if (processInstanceRecord != null) {

                record.setProcessName(processInstanceRecord.getName());


                UserDto startUser = startUserList.stream().filter(w -> w.getId()
                        .equals(processInstanceRecord.getUserId())).findAny().orElse(null);
                record.setRootUserId(processInstanceRecord.getUserId());
                record.setGroupName(processInstanceRecord.getGroupName());
                record.setRootUserName(startUser.getName());
                record.setRootUserAvatarUrl(startUser.getAvatarUrl());
                record.setStartTime(processInstanceRecord.getCreateTime());
                record.setStartTimeShow(cc.flyflow.common.utils.DateUtil.dateShow(processInstanceRecord.getCreateTime()));
                record.setProcessInstanceResult(processInstanceRecord.getResult());
                record.setProcessInstanceBizCode(processInstanceRecord.getProcessInstanceBizCode());


                if (processInstanceRecord.getStatus() == ProcessInstanceRecordStatusEnum.JXZ.getValue().intValue() && StrUtil.equals(ThreadLocalUtil.getRequestFrom(), RequestFromEnum.H5.getValue())) {

                    //进行中  查询谁在处理
                    List<TaskDto> taskDtoList = CoreHttpUtil.queryTaskAssignee(null, record.getProcessInstanceId(), null,
                            null, false).getData();
                    if (!taskDtoList.isEmpty()) {
                        //正则处理人
                        Set<String> taskAssign =
                                taskDtoList.stream().map(TaskDto::getAssign).filter(StrUtil::isNotBlank
                                ).collect(Collectors.toSet());
                        if (CollUtil.isNotEmpty(taskAssign)) {
                            TaskDto taskDto = taskDtoList.get(0);
                            UserDto userDto1 = ApiStrategyFactory.getStrategy().getUser(taskDto.getAssign(), taskDto.getTaskTenantId());
                            if (taskAssign.size() == 1) {
                                record.setTaskAssignShow(userDto1.getName());
                            } else {
                                String format = StrUtil.format("{}等{}人", userDto1.getName(), taskAssign.size());
                                record.setTaskAssignShow(format);
                            }
                        }

                    }
                }


                if (StrUtil.equals(ThreadLocalUtil.getRequestFrom(), RequestFromEnum.H5.getValue())) {

                    //查询流程实例变量
                    Map<String, Object> paramMap = CoreHttpUtil.queryProcessInstanceVariables(processInstanceRecord.getProcessInstanceId()).getData();


                    ProcessForm processForm = processFormList.stream().filter(w -> StrUtil.equals(w.getFlowId(), record.getFlowId())).findFirst().orElse(null);
                    List<FormItemVO> collect = processFormList.stream().filter(w -> StrUtil.equals(w.getFlowId(), record.getFlowId()))
                            .map(ProcessForm::getContent).collect(Collectors.toList());
                    if (CollUtil.isNotEmpty(collect)) {
                        List<Dict> formValueShowList = getFormValueShowList(collect, record.getFlowId(), record.getNodeId(), paramMap, processForm.getTenantId());
                        record.setFormValueShowList(formValueShowList);
                    }

                }

            }


        }


        return R.success(pageResultDto);
    }

    /**
     * 查询我发起的
     *
     * @param pageDto
     * @return
     */
    @Override
    public R queryInitiatedTaskList(ProcessDataQueryVO pageDto) {


        String userId = UserUtil.getCurrentUserId();

        //查询所有的流程id
        List<String> allFlowIdList = new ArrayList<>();
        if (CollUtil.isNotEmpty(pageDto.getUniqueIdList())) {
            List<String> data = processService.getAllRelatedFlowIdByUniqueIdList(pageDto.getUniqueIdList()).getData();
            allFlowIdList.addAll(data);
        }

        com.mybatisflex.core.paginate.Page<ProcessInstanceRecord> pageFlex = processInstanceRecordService.page(new com.mybatisflex.core.paginate.Page<>(pageDto.getPageNum(),
                pageDto.getPageSize()), QueryWrapper.create().select(PROCESS_INSTANCE_RECORD.DEFAULT_COLUMNS).eq(ProcessInstanceRecord::getUserId, userId)
                .eq(ProcessInstanceRecord::getTenantId, TenantUtil.get())
                .eq(ProcessInstanceRecord::getResult, pageDto.getResult(), pageDto.getResult() != null)
                .eq(ProcessInstanceRecord::getStatus, pageDto.getStatus(), pageDto.getStatus() != null)
                .ge(ProcessInstanceRecord::getCreateTime, CollUtil.isNotEmpty(pageDto.getStartTime()) ? DateUtil.parseDateTime(pageDto.getStartTime().get(0)) : null, CollUtil.isNotEmpty(pageDto.getStartTime()))
                .le(ProcessInstanceRecord::getCreateTime, CollUtil.isNotEmpty(pageDto.getStartTime()) ? DateUtil.parseDateTime(pageDto.getStartTime().get(1)) : null, CollUtil.isNotEmpty(pageDto.getStartTime()))
                .ge(ProcessInstanceRecord::getEndTime, CollUtil.isNotEmpty(pageDto.getFinishTime()) ? DateUtil.parseDateTime(pageDto.getFinishTime().get(0)) : null, CollUtil.isNotEmpty(pageDto.getFinishTime()))
                .le(ProcessInstanceRecord::getEndTime, CollUtil.isNotEmpty(pageDto.getFinishTime()) ? DateUtil.parseDateTime(pageDto.getFinishTime().get(1)) : null, CollUtil.isNotEmpty(pageDto.getFinishTime()))
                .like(ProcessInstanceRecord::getName, pageDto.getFlowName(), StrUtil.isNotBlank(pageDto.getFlowName()))
                .like(ProcessInstanceRecord::getProcessInstanceBizCode, pageDto.getProcessBizCode(), StrUtil.isNotBlank(pageDto.getProcessBizCode()))
                .in(ProcessInstanceRecord::getFlowId,
                        allFlowIdList, CollUtil.isNotEmpty(allFlowIdList))
                .in(ProcessInstanceRecord::getStatus,
                        pageDto.getStatusList(), CollUtil.isNotEmpty(pageDto.getStatusList()))
                .orderBy(ProcessInstanceRecord::getCreateTime, false));


        List<ProcessInstanceRecord> records = pageFlex.getRecords();
        if (CollUtil.isEmpty(records)) {
            return R.success(new PageResultDto<>(pageFlex.getTotalRow(), records));
        }


        //流程配置
        Set<String> flowIdSet = records.stream().map(ProcessInstanceRecord::getFlowId).collect(Collectors.toSet());

        //查询表单
        List<ProcessForm> processFormList = new ArrayList<>();
        if (StrUtil.equals(ThreadLocalUtil.getRequestFrom(), RequestFromEnum.H5.getValue())) {
//查询表单
            processFormList = processFormService.queryChain()
                    .select(PROCESS_FORM.ALL_COLUMNS)

                    .in(ProcessForm::getFlowId, flowIdSet)
                    .le(ProcessForm::getSortIndex, 5)
                    .orderBy(ProcessForm::getRequired, false)
                    .orderBy(ProcessForm::getSortIndex, true)
                    .list();

        }

        //查询流程
        List<Process> processList = processService

                .list(QueryWrapper.create().select(Process::getStop,
                                Process::getSettings,
                                Process::getFlowId,
                                Process::getUniqueId,
                                Process::getName,
                                Process::getLogo,
                                Process::getTenantId,
                                Process::getUpdateTime,
                                Process::getRemark,
                                Process::getId
                        ).in(Process::getFlowId, flowIdSet)
                        .eq(Process::getTenantId, TenantUtil.get()));


        List<ProcessInstanceRecordVO> processInstanceRecordVOList = BeanUtil.copyToList(records, ProcessInstanceRecordVO.class);

        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(userId, null);

        for (ProcessInstanceRecordVO record : processInstanceRecordVOList) {

            //处理表单数据
            Process process = processList.stream().filter(w -> StrUtil.equals(w.getFlowId(), record.getFlowId())).findFirst().get();


            record.setFormData(null);
            record.setProcess(null);
            record.setStartTimeShow(cc.flyflow.common.utils.DateUtil.dateShow(record.getCreateTime()));
            record.setRootUserAvatarUrl(userDto.getAvatarUrl());
            record.setRootUserName(userDto.getName());
            record.setCancelEnable(false);
            record.setFlowUniqueId(process.getUniqueId());

            //查询流程变量
            if (StrUtil.equals(ThreadLocalUtil.getRequestFrom(), RequestFromEnum.H5.getValue())) {
                Map<String, Object> paramMap = CoreHttpUtil.queryProcessInstanceVariables(record.getProcessInstanceId()).getData();

                ProcessForm processForm = processFormList.stream().filter(w -> StrUtil.equals(w.getFlowId(), record.getFlowId())).findFirst().orElse(null);
                List<FormItemVO> collect = processFormList.stream().filter(w -> StrUtil.equals(w.getFlowId(), record.getFlowId()))
                        .map(ProcessForm::getContent).collect(Collectors.toList());
                if (CollUtil.isNotEmpty(collect)) {
                    List<Dict> formValueShowList = getFormValueShowList(collect, record.getFlowId(), FlyFlowConstant.VariableKey.START_NODE, paramMap, processForm.getTenantId());

                    record.setFormValueShowList(formValueShowList);
                }
            }

            if (record.getStatus() == ProcessInstanceRecordStatusEnum.JXZ.getValue().intValue()) {
                FlowSettingDto flowSettingDto = process.getSettings();

                if (flowSettingDto != null) {
                    FlowSettingDto.Cancel cancel = flowSettingDto.getCancel();
                    if (cancel != null && cancel.getEnable()) {
                        Integer num = cancel.getNum();
                        if (DateUtil.offsetDay(record.getCreateTime(), num).after(new Date())) {
                            record.setCancelEnable(true);
                        }
                    }
                }

                if (StrUtil.equals(ThreadLocalUtil.getRequestFrom(), RequestFromEnum.H5.getValue())) {

                    //进行中  查询谁在处理
                    List<TaskDto> taskDtoList = CoreHttpUtil.queryTaskAssignee(null, record.getProcessInstanceId(), null,
                            null, false).getData();
                    if (!taskDtoList.isEmpty()) {
                        //正则处理人
                        Set<String> taskAssign =
                                taskDtoList.stream().map(TaskDto::getAssign).filter(StrUtil::isNotBlank).collect(Collectors.toSet());
                        if (CollUtil.isNotEmpty(taskAssign)) {
                            TaskDto taskDto = taskDtoList.get(0);

                            UserDto userDto1 = ApiStrategyFactory.getStrategy().getUser(taskDto.getAssign(), taskDto.getTaskTenantId());
                            if (taskAssign.size() == 1) {
                                record.setTaskAssignShow(userDto1.getName());
                            } else {
                                String format = StrUtil.format("{}等{}人", userDto1.getName(), taskAssign.size());
                                record.setTaskAssignShow(format);
                            }

                        }
                    }

                }


            }

        }


        return R.success(new PageResultDto<>(pageFlex.getTotalRow(), processInstanceRecordVOList));
    }

    /**
     * 查询抄送给我的
     *
     * @param pageDto
     * @return
     */
    @Override
    public R queryCopiedTaskList(ProcessDataQueryVO pageDto) {


        String userId = UserUtil.getCurrentUserId();

        com.mybatisflex.core.paginate.Page<ProcessInstanceCopy> pageFlex = processCopyService.page(new com.mybatisflex.core.paginate.Page<>(pageDto.getPageNum(), pageDto.getPageSize()),
                QueryWrapper.create().eq(ProcessInstanceCopy::getUserId, userId)
                        .eq(ProcessInstanceCopy::getTenantId, TenantUtil.get())
                        .in(ProcessInstanceCopy::getFlowId,
                                pageDto.getFlowIdList(), CollUtil.isNotEmpty(pageDto.getFlowIdList()))
                        .orderBy(ProcessInstanceCopy::getNodeTime, false));


        List<ProcessInstanceCopy> records = pageFlex.getRecords();

        List<ProcessInstanceCopyVo> processCopyVoList = BeanUtil.copyToList(records, ProcessInstanceCopyVo.class);

        if (CollUtil.isNotEmpty(records)) {

            //发起人
            Set<String> startUserIdSet = records.stream().map(ProcessInstanceCopy::getStartUserId).collect(Collectors.toSet());

            List<UserDto> startUserList = new ArrayList<>();
            Map<String, UserDto> stringUserDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(startUserIdSet, null);
            startUserList.addAll(stringUserDtoMap.values());
            Set<String> processInstanceIdSet = records.stream().map(ProcessInstanceCopy::getProcessInstanceId).collect(Collectors.toSet());

            //流程实例记录
            List<ProcessInstanceRecord> processInstanceRecordList = processInstanceRecordService

                    .list(QueryWrapper.create().select(PROCESS_INSTANCE_RECORD.DEFAULT_COLUMNS).in(ProcessInstanceRecord::getProcessInstanceId, processInstanceIdSet)
                            .eq(ProcessInstanceRecord::getTenantId, TenantUtil.get()));

            //流程配置
            Set<String> flowIdSet = processInstanceRecordList.stream().map(ProcessInstanceRecord::getFlowId).collect(Collectors.toSet());

            List<ProcessForm> processFormList = new ArrayList<>();
            if (StrUtil.equals(ThreadLocalUtil.getRequestFrom(), RequestFromEnum.H5.getValue())) {
                //查询表单
                processFormList = processFormService.queryChain()
                        .select(PROCESS_FORM.ALL_COLUMNS)
                        .in(ProcessForm::getFlowId, flowIdSet)
                        .le(ProcessForm::getSortIndex, 5)
                        .orderBy(ProcessForm::getRequired, false)
                        .orderBy(ProcessForm::getSortIndex, true)
                        .list();

            }

            for (ProcessInstanceCopyVo record : processCopyVoList) {

                ProcessInstanceRecord processInstanceRecord = processInstanceRecordList.stream().filter(w -> StrUtil.equals(w.getProcessInstanceId(),
                        record.getProcessInstanceId())).findFirst().get();


                UserDto startUser = startUserList.stream().filter(w -> w.getId()
                        .equals(record.getStartUserId())).findAny().orElse(null);
                record.setStartUserName(startUser.getName());
                record.setStartUserAvatarUrl(startUser.getAvatarUrl());

                if (StrUtil.equals(ThreadLocalUtil.getRequestFrom(), RequestFromEnum.H5.getValue())) {
                    ProcessForm processForm = processFormList.stream().filter(w -> StrUtil.equals(w.getFlowId(), record.getFlowId())).findFirst().orElse(null);
                    List<FormItemVO> collect = processFormList.stream().filter(w -> StrUtil.equals(w.getFlowId(), record.getFlowId()))
                            .map(ProcessForm::getContent).collect(Collectors.toList());
                    if (CollUtil.isNotEmpty(collect)) {
                        List<Dict> formValueShowList = getFormValueShowList(collect, record.getFlowId(), FlyFlowConstant.VariableKey.START_NODE, JsonUtil.parseObject(record.getFormData(), new JsonUtil.TypeReference<Map<String, Object>>() {
                        }), processForm.getTenantId());

                        record.setFormValueShowList(formValueShowList);
                    }
                }
                record.setFormData(null);
                record.setStartTimeShow(cc.flyflow.common.utils.DateUtil.dateShow(processInstanceRecord.getCreateTime()));
                record.setProcessInstanceResult(processInstanceRecord.getResult());
                record.setProcessInstanceBizCode(processInstanceRecord.getProcessInstanceBizCode());

                if (processInstanceRecord.getStatus() == ProcessInstanceRecordStatusEnum.JXZ.getValue().intValue() && StrUtil.equals(ThreadLocalUtil.getRequestFrom(), RequestFromEnum.H5.getValue())) {


                    //进行中  查询谁在处理
                    List<TaskDto> taskDtoList = CoreHttpUtil.queryTaskAssignee(null, record.getProcessInstanceId(), null,
                            null, false).getData();
                    if (!taskDtoList.isEmpty()) {
                        //正则处理人
                        Set<String> taskAssign =
                                taskDtoList.stream().map(TaskDto::getAssign).filter(StrUtil::isNotBlank).collect(Collectors.toSet());
                        if (CollUtil.isNotEmpty(taskAssign)) {
                            TaskDto taskDto = taskDtoList.get(0);
                            UserDto userDto1 = ApiStrategyFactory.getStrategy().getUser(taskDto.getAssign(), taskDto.getTaskTenantId());
                            if (taskAssign.size() == 1) {
                                record.setTaskAssignShow(userDto1.getName());
                            } else {
                                String format = StrUtil.format("{}等{}人", userDto1.getName(), taskAssign.size());
                                record.setTaskAssignShow(format);
                            }
                        }
                    }

                }


            }
        }


        return R.success(new PageResultDto<>(pageFlex.getTotalRow(), processCopyVoList));
    }

    /**
     * 获取列表 显示的表单数据 姓名：张三 格式
     *
     * @param formItemVOList
     * @param flowId
     * @param nodeId
     * @param paramMap
     * @param processTenantId
     * @return
     */
    private List<Dict> getFormValueShowList(List<FormItemVO> formItemVOList, String flowId, String nodeId, Map<String, Object> paramMap, String processTenantId) {
        if (CollUtil.isEmpty(formItemVOList)) {
            return new ArrayList<>();
        }

        Map<String, String> formPermMap = new HashMap<>();

        if (StrUtil.isNotBlank(nodeId)) {
            Node node = processNodeDataService.getNode(flowId, nodeId, processTenantId).getData();
            SuperUserRootNode superUserRootNode = (SuperUserRootNode) node;
            Map<String, String> map = superUserRootNode.getFormPerms();
            formPermMap.putAll(map);
        } else {
            for (FormItemVO formItemVO : formItemVOList) {
                formPermMap.put(formItemVO.getId(), FlyFlowConstant.FormPermClass.READ);
            }
        }


        List<Dict> formValueShowList = new ArrayList<>();

        for (FormItemVO formItemVO : formItemVOList) {
            Object obj = paramMap.get(formItemVO.getId());
            if (obj == null) {
                continue;
            }
            FormStrategyFactory.getStrategy(formItemVO.getType()).buildTaskListFormShow(formItemVO,
                    JsonUtil.toJSONString(obj), formValueShowList, formPermMap);
        }
        //未找到合适的
        if (CollUtil.isEmpty(formValueShowList)) {

            for (FormItemVO formItemVO : formItemVOList) {
                Object obj = paramMap.get(formItemVO.getId());
                FormStrategyFactory.getStrategy(formItemVO.getType()).buildTaskListFormShow(formItemVO,
                        JsonUtil.toJSONString(obj), formValueShowList, formPermMap);
            }
        }

        List<Dict> list = formValueShowList.size() > 3 ? (formValueShowList.subList(0, 3)) : formValueShowList;
        return list;
    }


}
