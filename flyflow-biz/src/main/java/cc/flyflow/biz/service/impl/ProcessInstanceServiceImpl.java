package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.constants.ProcessInstanceNodeRecordStatusEnum;
import cc.flyflow.biz.constants.ProcessInstanceRecordStatusEnum;
import cc.flyflow.biz.entity.*;
import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.form.FormStrategy;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.biz.middle.MessageAsyncHandler;
import cc.flyflow.biz.service.*;
import cc.flyflow.biz.strategy.report.ReportStrategyFactory;
import cc.flyflow.biz.utils.CoreHttpUtil;
import cc.flyflow.biz.utils.FormUtil;
import cc.flyflow.biz.vo.ExportDataVo;
import cc.flyflow.biz.vo.ProcessDataQueryVO;
import cc.flyflow.biz.vo.ProcessInstanceRecordVO;
import cc.flyflow.biz.vo.node.NodeImageVO;
import cc.flyflow.inner.api.api.FileApi;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.RootNode;
import cc.flyflow.inner.api.dto.process_instance.StartProcessInstanceParamOfInner;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.inner.api.utils.UserUtil;
import cc.flyflow.outer.api.constants.*;
import cc.flyflow.outer.api.dto.*;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.processinstance.StartProcessInstanceParam;
import cc.flyflow.outer.api.dto.third.DeptDto;
import cc.flyflow.outer.api.dto.third.MessageDto;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.baomidou.lock.LockInfo;
import com.baomidou.lock.LockTemplate;
import com.baomidou.lock.executor.RedisTemplateLockExecutor;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xssf.usermodel.XSSFRichTextString;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

import static cc.flyflow.biz.entity.table.ProcessInstanceRecordTableDef.PROCESS_INSTANCE_RECORD;
import static cc.flyflow.outer.api.constants.FlyFlowConstant.RedisKeyClass.DYNAMIC_CHANGE_PERM_KEY;
import static cc.flyflow.outer.api.constants.FlyFlowConstant.RedisKeyClass.START_PROCESS_LIMIT_KEY;
import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.PROCESS_DEFINE_GROUP_ID;
import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.PROCESS_DEFINE_UNIQUE_ID;

/**
 * 实例进程服务
 */
@Service
@Slf4j
public class ProcessInstanceServiceImpl implements IProcessInstanceService {
    @Resource
    private FileApi fileApi;
    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;
    @Resource
    private IProcessStarterService processStarterService;

    @Resource
    private IProcessInstanceOperRecordService processInstanceOperRecordService;

    @Resource
    private IParamDataService paramDataService;
    @Resource
    private IProcessService processService;
    @Resource
    private IProcessInstanceNodeRecordService processNodeRecordService;


    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private LockTemplate lockTemplate;
    @Resource
    private MessageAsyncHandler asyncHanler;

    private static Dict createExcelCommonContent(ProcessInstanceRecord processInstanceRecord, UserDto user,
                                                 List<DeptDto> deptDtoList, String operDesc) {
        String processInstanceId = processInstanceRecord.getProcessInstanceId();
        Integer result = processInstanceRecord.getResult();
        Date endTime = processInstanceRecord.getEndTime();
        Integer duration = null;
        if (endTime != null) {
            int second1 = DateUtil.second(endTime);
            int second2 = DateUtil.second(processInstanceRecord.getCreateTime());

            duration = second1 - second2;
        }

        String deptName = deptDtoList.stream().map(DeptDto::getName).collect(Collectors.joining(","));

        Dict set = Dict.create()
                .set("标题", processInstanceRecord.getName())
                .set("编号", processInstanceRecord.getProcessInstanceBizCode())
                .set("审批状态", IBaseEnum.getLabelByValue(processInstanceRecord.getStatus(),
                        ProcessInstanceRecordStatusEnum.class))
                .set("审批结果", result == null ? "" : (IBaseEnum.getLabelByValue(result, ApproveResultEnum.class)))
                .set("发起时间", processInstanceRecord.getCreateTime())
                .set("完成时间", endTime)
                .set("耗时", cc.flyflow.outer.api.utils.DateUtil.getDate(duration))
                .set("发起人UserID", user.getId())
                .set("发起人姓名", user.getName())
                .set("发起人部门", deptName)
                .set("当前处理人姓名", "")
                .set("审批记录(含处理人UserID)", operDesc);

        if (endTime == null) {
            List<TaskDto> taskDtoList =
                    CoreHttpUtil.queryTaskAssignee(null, processInstanceId, false, null, null).getData();

            if (CollUtil.isNotEmpty(taskDtoList)) {
                List<String> userNameList = new ArrayList<>();

                List<String> userIdList = new ArrayList<>();

                for (TaskDto taskDto : taskDtoList) {
                    if (userIdList.contains(taskDto.getAssign())) {
                        continue;
                    }
                    userIdList.add(taskDto.getAssign());
                    UserDto userDto = ApiStrategyFactory.getStrategy().getUser(taskDto.getAssign(), taskDto.getTaskTenantId());
                    userNameList.add(userDto.getName());

                }
                set.set("当前处理人姓名", CollUtil.join(userNameList, ","));
            }

        }


        return set;
    }

    /**
     * 换新接收任务--异步触发器
     *
     * @param processNotifyReceiveTaskDto
     * @return
     */
    @Override
    public R<Object> notifyReceiveTask(ProcessNotifyReceiveTaskDto processNotifyReceiveTaskDto) {
        return CoreHttpUtil.notifyReceiveTask(processNotifyReceiveTaskDto);
    }

    /**
     * 启动流程
     *
     * @param processInstanceParamDto
     * @return
     */
    @Transactional
    @Override
    public R<Object> startProcessInstance(StartProcessInstanceParam processInstanceParamDto) {
        String uniqueId = processInstanceParamDto.getUniqueId();


        //业务key
        Process process = processService.getByUniqueId(uniqueId);
        if (process == null) {
            return R.fail("流程不存在");
        }


        if (process.getHidden() || process.getStop()) {
            return R.fail("流程被禁用");
        }
        if (CharSequenceUtil.isNotBlank(processInstanceParamDto.getFlowId())) {
            if (!CharSequenceUtil.equals(process.getFlowId(), processInstanceParamDto.getFlowId())) {
                return R.fail("流程不存在");
            }
        }

        FlowSettingDto settings = process.getSettings();
        Boolean limitStartProcess = settings.getLimitStartProcess();

        if (limitStartProcess) {
            //获取锁
            final LockInfo lockInfo = lockTemplate.lock(CharSequenceUtil.format(START_PROCESS_LIMIT_KEY, process.getFlowId()),
                    60000L, 30000L,
                    RedisTemplateLockExecutor.class);
            if (null == lockInfo) {
                return R.fail("有业务处理中，请稍后再试");
            }
            try {
                log.info("获取到锁发起流程");
                return start(processInstanceParamDto, process);
            } finally {
                lockTemplate.releaseLock(lockInfo);
                log.info("释放锁");
            }

        }

        return start(processInstanceParamDto, process);
    }

    private R<Object> start(StartProcessInstanceParam processInstanceParamDto, Process process) {
        String userId = UserUtil.getCurrentUserId();

        //校验人员范围

        List<ProcessStarter> processStarterList = processStarterService
                .list(QueryWrapper.create().eq(ProcessStarter::getFlowId, process.getFlowId()));
        boolean match = false;
        if (CollUtil.isEmpty(processStarterList)) {
            match = true;
        }
        if (!match) {
            match =
                    processStarterList.stream().anyMatch(w -> w.getTypeId().equals(userId) && w.getType().equals(NodeUserTypeEnum.USER.getValue()));
        }

        if (!match) {

            UserDto user = ApiStrategyFactory.getStrategy().getUser(userId, null);


            Set<String> deptIdSet = new HashSet<>();

            //需要查询包含子级的部门id
            List<String> queryChildrenDeptIdList = new ArrayList<>();
            for (ProcessStarter processStarter : processStarterList) {
                if (processStarter.getType().equals(NodeUserTypeEnum.DEPT.getValue())) {
                    deptIdSet.add(processStarter.getTypeId());
                    //包含下级
                    if (processStarter.getContainChildrenDept().booleanValue()) {
                        queryChildrenDeptIdList.add(processStarter.getTypeId());

                    }
                }
            }


            List<DeptDto> deptList = ApiStrategyFactory.getStrategy().batchLoadChildDept(queryChildrenDeptIdList);

            deptIdSet.addAll(deptList.stream().map(DeptDto::getId).collect(Collectors.toSet()));


            //判断部门交集
            List<String> userDeptIdList = user.getDeptIdList();
            match = !CollUtil.intersection(userDeptIdList, deptIdSet).isEmpty();
        }

        if (!match) {
            return R.fail("您无发起该流程的权限，请联系管理员处理");
        }


        processInstanceParamDto.setFlowId(process.getFlowId());


        UserDto user = ApiStrategyFactory.getStrategy().getUser(userId, null);


        Map<String, Object> paramMap = processInstanceParamDto.getParamMap();
        NodeUser rootUser = NodeUser.builder().id(userId).name(user.getName()).type(NodeUserTypeEnum.USER.getValue()).build();
        paramMap.put(FlyFlowConstant.VariableKey.STARTER_USER, CollUtil.newArrayList(rootUser));
        //存入额外参数

        //流程定义的唯一id
        paramMap.put(PROCESS_DEFINE_UNIQUE_ID, process.getUniqueId());
        //流程组id
        paramMap.put(PROCESS_DEFINE_GROUP_ID, process.getGroupId());


        List<FormItemVO> formItemVOS = process.getFormItemsPc();
        R<Object> checkValueResult = FormStrategyFactory.checkValue(formItemVOS, paramMap);
        if (!checkValueResult.isOk()) {
            return R.fail(checkValueResult.getMsg());
        }

        StartProcessInstanceParamOfInner startProcessInstanceParamOfInner = BeanUtil.copyProperties(processInstanceParamDto, StartProcessInstanceParamOfInner.class);
        startProcessInstanceParamOfInner.setBizKey(process.getUniqueId());
        startProcessInstanceParamOfInner.setStartUserId(String.valueOf(userId));


        R<String> r = CoreHttpUtil.startProcess(startProcessInstanceParamOfInner);

        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }
        String processInstanceId = r.getData();


        processInstanceOperRecordService.saveStartProcessRecord(userId, processInstanceId, processInstanceParamDto.getFlowId());


        //保存表单数据
        //是否包含动态表单
        Node node = process.getContent();

        RootNode rootNode = (RootNode) node;
        boolean dynamic = FormUtil.containDynamicFormConfig(rootNode, formItemVOS);

        if (dynamic) {

            Assert.isFalse(processInstanceParamDto.getIsFromRemote(), "远程调用接口不支持含智能联动的流程");


            ParamDataDto paramDataDto = new ParamDataDto();
            paramDataDto.setParamGroupKey(FlyFlowConstant.VariableKey.PROCESSINSTANCE_FORM);
            paramDataDto.setParamKey(processInstanceId);
            paramDataDto.setData(JsonUtil.toJSONString(processInstanceParamDto.getFormList()));
            paramDataDto.setTenantId(TenantUtil.get());

            paramDataService.saveParamData(paramDataDto);

            //处理动态表单  修改的权限数据
            String randomId = processInstanceParamDto.getRandomId();
            Map<Object, Object> entries = stringRedisTemplate.opsForHash().entries(CharSequenceUtil.format(DYNAMIC_CHANGE_PERM_KEY,
                    randomId));
            if (CollUtil.isNotEmpty(entries)) {
                for (Map.Entry<Object, Object> entry : entries.entrySet()) {
                    stringRedisTemplate.opsForHash().put(CharSequenceUtil.format(DYNAMIC_CHANGE_PERM_KEY, processInstanceId),
                            entry.getKey(), entry.getValue());
                }
            }
            //删除临时数据
            stringRedisTemplate.delete(CharSequenceUtil.format(DYNAMIC_CHANGE_PERM_KEY, randomId));
        }

        return R.success(processInstanceId);
    }

    /**
     * 查询已办任务的流程实例
     *
     * @param pageVO
     * @return
     */
    @Override
    public R<PageResultDto<ProcessInstanceDto>> queryMineDoneProcessInstance(ProcessDataQueryVO pageVO) {

        List<String> uniqueIdList = pageVO.getUniqueIdList();

        List<String> flowIdList = new ArrayList<>();
        if (CollUtil.isNotEmpty(uniqueIdList)) {
            List<String> data = processService.getAllRelatedFlowIdByUniqueIdList(uniqueIdList).getData();
            flowIdList.addAll(data);
        }

        ProcessQueryParamDto processQueryParamDto = BeanUtil.copyProperties(pageVO, ProcessQueryParamDto.class);
        processQueryParamDto.setAssign(UserUtil.getCurrentUserId());
        processQueryParamDto.setFlowIdList(flowIdList);
        processQueryParamDto.setStatusList(pageVO.getStatusList());
        R<PageResultDto<String>> r = CoreHttpUtil.queryCompletedProcessInstance(processQueryParamDto);

        PageResultDto<String> pageResultDto = r.getData();
        List<String> records = pageResultDto.getRecords();
        if (CollUtil.isEmpty(records)) {
            return R.success(new PageResultDto<>());

        }


        //流程实例记录
        List<ProcessInstanceRecord> processInstanceRecordList = processInstanceRecordService.list(QueryWrapper.create().select(PROCESS_INSTANCE_RECORD.DEFAULT_COLUMNS).in(ProcessInstanceRecord::getProcessInstanceId,
                records));

        //发起人
        Set<String> startUserIdSet =
                processInstanceRecordList.stream().map(ProcessInstanceRecord::getUserId).collect(Collectors.toSet());

        List<UserDto> startUserList = new ArrayList<>();
        {

            Map<String, UserDto> stringUserDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(startUserIdSet, null);
            startUserList.addAll(stringUserDtoMap.values());


        }


        List<ProcessInstanceDto> dtos = new ArrayList<>();
        for (String processInstanceId : records) {

            ProcessInstanceRecord processInstanceRecord = processInstanceRecordList.stream().filter(w -> CharSequenceUtil.equals(w.getProcessInstanceId(),
                    processInstanceId)).findAny().orElseThrow();

            ProcessInstanceDto processInstanceDto = new ProcessInstanceDto();
            processInstanceDto.setProcessInstanceId(processInstanceId);
            processInstanceDto.setFlowId(processInstanceRecord.getFlowId());
            processInstanceDto.setStartUserId(processInstanceRecord.getUserId());
            processInstanceDto.setStartTime(processInstanceRecord.getCreateTime());
            processInstanceDto.setEndTime(processInstanceRecord.getEndTime());

            processInstanceDto.setProcessName(processInstanceRecord.getName());


            UserDto startUser = startUserList.stream().filter(w -> w.getId()
                    .equals(processInstanceRecord.getUserId())).findAny().orElseThrow();
            processInstanceDto.setGroupName(processInstanceRecord.getGroupName());
            processInstanceDto.setStartUserName(startUser.getName());
            processInstanceDto.setProcessInstanceResult(processInstanceRecord.getResult());
            processInstanceDto.setProcessInstanceStatus(processInstanceRecord.getStatus());

            dtos.add(processInstanceDto);

        }

        PageResultDto<ProcessInstanceDto> pageResult = new PageResultDto<>();
        pageResult.setTotal(pageResultDto.getTotal());
        pageResult.setRecords(dtos);


        return R.success(pageResult);
    }

    /**
     * 流程结束
     *
     * @param processInstanceParamDto
     * @return
     */
    @Override
    public R<Object> processEndEvent(ProcessInstanceParamDto processInstanceParamDto) {
        //删除临时数据--动态表单的权限数据
        stringRedisTemplate.delete(CharSequenceUtil.format(DYNAMIC_CHANGE_PERM_KEY,
                processInstanceParamDto.getProcessInstanceId()));
        processInstanceRecordService.updateChain()
                .set(ProcessInstanceRecord::getEndTime, new Date())
                .set(ProcessInstanceRecord::getStatus,
                        ProcessInstanceRecordStatusEnum.YJS.getValue(), !processInstanceParamDto.getCancel())
                .set(ProcessInstanceRecord::getStatus, ProcessInstanceRecordStatusEnum.YCX.getValue(), processInstanceParamDto.getCancel())
                .set(ProcessInstanceRecord::getResult, ApproveResultEnum.CANCEL.getValue(), processInstanceParamDto.getCancel())
                .set(ProcessInstanceRecord::getResult, processInstanceParamDto.getResult(), !processInstanceParamDto.getCancel())
                .eq(ProcessInstanceRecord::getProcessInstanceId, processInstanceParamDto.getProcessInstanceId())
                .eq(ProcessInstanceRecord::getTenantId, processInstanceParamDto.getTenantId())
                .eq(ProcessInstanceRecord::getStatus, ProcessInstanceRecordStatusEnum.JXZ.getValue())
                .update();


        // 流程结束 修改状态
        String flowId = processInstanceParamDto.getFlowId();
        Process process = processService.getByFlowIdContainDeleted(flowId);

        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceIdWithoutLargeData(processInstanceParamDto.getProcessInstanceId(), processInstanceParamDto.getTenantId());


        //处理报表数据
        List<FormItemVO> formItemVOList = process.getFormItems();


        ReportStrategyFactory.updateDataToDb(formItemVOList, processInstanceRecord.getProcessInstanceId(),
                process.getUniqueId(), processInstanceParamDto.getParamMap(), processInstanceRecord.getStatus(),
                processInstanceRecord.getResult(), new Date());

        //给发起人发送消息
        //给发起人发送消息
        if (CharSequenceUtil.isBlank(processInstanceRecord.getParentProcessInstanceId())) {
            //不是子流程结束
            UserDto userDto = ApiStrategyFactory.getStrategy().getUser(processInstanceRecord.getUserId(),
                    processInstanceRecord.getTenantId());
            MessageDto messageDto = new MessageDto();
            messageDto.setType(MessageTypeEnum.PROCESS_END_ALERT_STARTER.getValue());
            messageDto.setReaded(false);
            messageDto.setUserId(processInstanceRecord.getUserId());
            messageDto.setBizUniqueId(processInstanceRecord.getProcessInstanceId());

            messageDto.setFlowId(processInstanceRecord.getFlowId());
            messageDto.setTenantId(processInstanceRecord.getTenantId());

            messageDto.setStartUserId(processInstanceRecord.getUserId());
            messageDto.setStartUserName(userDto.getName());
            messageDto.setFlowName(processInstanceRecord.getName());
            messageDto.setGroupName(processInstanceRecord.getGroupName());


            messageDto.setProcessInstanceId(processInstanceRecord.getProcessInstanceId());


            asyncHanler.handleMessageToSend(messageDto);
        }

        return R.success();
    }

    /**
     * 变量修改了事件
     *
     * @param processInstanceVariableDto 流程实例变量对象
     * @return
     */
    @Override
    public R<Object> variableUpdatedEvent(ProcessInstanceVariableDto processInstanceVariableDto) {

        String processInstanceId = processInstanceVariableDto.getProcessInstanceId();
        synchronized (processInstanceId.intern()) {

            ValueOperations<String, String> stringValueOperations = stringRedisTemplate.opsForValue();
            String redisKeyOfFormList = StrUtil.format(FlyFlowConstant.RedisKeyClass.FLOW_VARIABLE_EVENT_FORM_ITEM_KEY, processInstanceVariableDto.getFlowId());
            String redisKeyOfUniqueId = StrUtil.format(FlyFlowConstant.RedisKeyClass.FLOW_VARIABLE_EVENT_FLOWID_UNIQUEID_KEY, processInstanceVariableDto.getFlowId());
            String redisValue = stringValueOperations.get(redisKeyOfFormList);
            String flowId = processInstanceVariableDto.getFlowId();
            String uniqueId = stringValueOperations.get(redisKeyOfUniqueId);
            List<FormItemVO> formItemVOList = null;
            if (StrUtil.isNotBlank(redisValue)) {
                formItemVOList = JsonUtil.parseArray(redisValue, FormItemVO.class);

            } else {
                Process process = processService.getByFlowIdContainDeleted(flowId);
                if (process == null) {
                    log.error("修改变量时未查询到流程定义信息：{}",flowId);
                    return R.success();
                }
                formItemVOList = process.getFormItems();
                uniqueId = process.getUniqueId();


                List<FormItemVO> list = formItemVOList.stream().map(w -> {
                    FormItemVO formItemVO = new FormItemVO();
                    formItemVO.setId(w.getId());
                    formItemVO.setType(w.getType());
                    return formItemVO;
                }).toList();
                stringValueOperations.set(redisKeyOfFormList, JsonUtil.toJSONString(list), Duration.ofDays(2));
                stringValueOperations.set(redisKeyOfUniqueId, uniqueId, Duration.ofDays(3));
            }
            FormItemVO formItemVO = formItemVOList.stream()
                    .filter(w -> w.getId().equals(processInstanceVariableDto.getVariableName())).findFirst().orElse(null);
            //说明业务上没有这个字段
            if (formItemVO==null) {
                return R.success();
            }

            //构建变量
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put(processInstanceVariableDto.getVariableName(), processInstanceVariableDto.getVariableValue());

            ReportStrategyFactory.updateDataToDb(CollUtil.newArrayList(formItemVO), processInstanceId,
                    uniqueId, paramMap, null,
                    null, null);

        }

        return R.success();
    }

    /**
     * 查询流程实例
     *
     * @param pageDto
     * @return
     */
    @Override
    public R<PageResultDto<ProcessInstanceRecordVO>> queryList(ProcessDataQueryVO pageDto) {


        //查询所有的流程id
        List<String> allFlowIdList = new ArrayList<>();
        if (CollUtil.isNotEmpty(pageDto.getFlowIdList())) {
            List<String> data = processService.getAllRelatedFlowId(pageDto.getFlowIdList()).getData();
            allFlowIdList.addAll(data);
        }

        List<NodeUser> starterList = pageDto.getStarterList();
        List<String> startTime = pageDto.getStartTime();
        List<String> finishTime = pageDto.getFinishTime();
        com.mybatisflex.core.paginate.Page<ProcessInstanceRecord> pageFlex = processInstanceRecordService.page(new com.mybatisflex.core.paginate.Page<>(pageDto.getPageNum(),
                pageDto.getPageSize()), QueryWrapper.create().select(PROCESS_INSTANCE_RECORD.DEFAULT_COLUMNS).eq(ProcessInstanceRecord::getTenantId, TenantUtil.get())
                .in(ProcessInstanceRecord::getFlowId,
                        allFlowIdList, CollUtil.isNotEmpty(allFlowIdList))
                .eq(ProcessInstanceRecord::getStatus, pageDto.getStatus(), pageDto.getStatus() != null)
                .ge(ProcessInstanceRecord::getCreateTime,
                        (CollUtil.isNotEmpty(startTime) && startTime.size() >= 2) ?
                                (DateUtil.parseDate(startTime.get(0))) : null, CollUtil.isNotEmpty(startTime) && startTime.size() >= 2
                )
                .le(ProcessInstanceRecord::getCreateTime,
                        (CollUtil.isNotEmpty(startTime) && startTime.size() >= 2) ?
                                (DateUtil.endOfDay(DateUtil.parseDate(startTime.get(1)))) : null,
                        CollUtil.isNotEmpty(startTime) && startTime.size() >= 2
                )
                .ge(ProcessInstanceRecord::getEndTime,
                        (CollUtil.isNotEmpty(finishTime) && finishTime.size() >= 2) ?
                                (DateUtil.parseDate(finishTime.get(0))) : null,
                        CollUtil.isNotEmpty(finishTime) && finishTime.size() >= 2
                )
                .le(ProcessInstanceRecord::getEndTime,
                        (CollUtil.isNotEmpty(finishTime) && finishTime.size() >= 2) ?
                                (DateUtil.endOfDay(DateUtil.parseDate(finishTime.get(1)))) : null,
                        CollUtil.isNotEmpty(finishTime) && finishTime.size() >= 2
                )
                .in(ProcessInstanceRecord::getUserId, starterList == null ? new ArrayList<>() :
                        starterList.stream().map(NodeUser::getId).collect(Collectors.toList()), CollUtil.isNotEmpty(starterList))
                .eq(ProcessInstanceRecord::getProcessInstanceBizCode, pageDto.getProcessBizCode(), CharSequenceUtil.isNotBlank(pageDto.getProcessBizCode()))
                .orderBy(ProcessInstanceRecord::getCreateTime, false));


        List<ProcessInstanceRecord> records = pageFlex.getRecords();
        if (CollUtil.isEmpty(records)) {
            return R.success(new PageResultDto<>(pageFlex.getTotalRow(), new ArrayList<>()));
        }


        List<ProcessInstanceRecordVO> processInstanceRecordVOList = BeanUtil.copyToList(records, ProcessInstanceRecordVO.class);

        Set<String> userIdSet = processInstanceRecordVOList.stream().map(ProcessInstanceRecordVO::getUserId).collect(Collectors.toSet());
        Map<String, UserDto> userDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(userIdSet, null);

        for (ProcessInstanceRecordVO processInstanceRecordVO : processInstanceRecordVOList) {

            UserDto userDto = userDtoMap.get(processInstanceRecordVO.getUserId());


            processInstanceRecordVO.setFormData(null);
            processInstanceRecordVO.setContent(null);
            processInstanceRecordVO.setRootUserAvatarUrl(userDto.getAvatarUrl());
            processInstanceRecordVO.setRootUserName(userDto.getName());

        }


        PageResultDto<ProcessInstanceRecordVO> data = new PageResultDto<>(pageFlex.getTotalRow(), processInstanceRecordVOList);
        return R.success(data);
    }

    /**
     * 查询流程实例详情
     *
     * @param processInstanceId
     * @return
     */
    @Override
    public R<ProcessInstanceRecordVO> queryDetailByProcessInstanceId(String processInstanceId) {


        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceId(processInstanceId);


        Process process = processService.getByFlowId(processInstanceRecord.getFlowId());

        ProcessInstanceRecordVO processInstanceRecordVO = BeanUtil.copyProperties(processInstanceRecord, ProcessInstanceRecordVO.class);


        //流程配置

        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(processInstanceRecord.getUserId(), null);


        processInstanceRecordVO.setFormData(null);
        processInstanceRecordVO.setContent(null);
        processInstanceRecordVO.setRootUserAvatarUrl(userDto.getAvatarUrl());
        processInstanceRecordVO.setRootUserName(userDto.getName());
        processInstanceRecordVO.setCancelEnable(false);

        if (processInstanceRecordVO.getStatus() == ProcessInstanceRecordStatusEnum.JXZ.getValue().intValue()) {


            FlowSettingDto flowSettingDto = process.getSettings();

            FlowSettingDto.Cancel cancel = flowSettingDto.getCancel();
            if (cancel != null && cancel.getEnable()) {
                Integer num = cancel.getNum();
                if (DateUtil.offsetDay(processInstanceRecordVO.getCreateTime(), num).after(new Date())) {

                    processInstanceRecordVO.setCancelEnable(true);
                }
            }


        }

        return R.success(processInstanceRecordVO);
    }

    /**
     * 显示流程实例图片
     *
     * @param procInsId
     * @return
     */
    @Override
    public R<NodeImageVO> showImg(String procInsId) {

        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceIdWithoutLargeData(procInsId, null);
        if (processInstanceRecord == null) {
            return R.fail("流程不存在");
        }
        String flowId = processInstanceRecord.getFlowId();
        Process process = processService.getByFlowId(flowId, processInstanceRecord.getTenantId());
        Node node = process.getContent();

        NodeImageVO imageVO = new NodeImageVO();
        imageVO.setNode(node);

        //获取所有执行的节点


        List<ProcessInstanceNodeRecord> processNodeRecordList = TenantManager.withoutTenantCondition(() ->
                processNodeRecordService.list(QueryWrapper.create()
                        .eq(ProcessInstanceNodeRecord::getProcessInstanceId, procInsId)
                        .eq(ProcessInstanceNodeRecord::getTenantId, process.getTenantId())
                        .in(ProcessInstanceNodeRecord::getStatus, CollUtil.newArrayList(ProcessInstanceNodeRecordStatusEnum.JXZ.getValue(),
                                ProcessInstanceNodeRecordStatusEnum.YJS.getValue(),
                                ProcessInstanceNodeRecordStatusEnum.YCX.getValue()
                        ))));


        Map<String, Integer> nodeStatuMap = new HashMap<>();
        for (ProcessInstanceNodeRecord processInstanceNodeRecord : processNodeRecordList) {
            String mainNodeId = processInstanceNodeRecord.getMainNodeId();
            if (mainNodeId == null) {
                continue;
            }
            Integer status = processInstanceNodeRecord.getStatus();
            Integer s = nodeStatuMap.get(mainNodeId);
            if (s == null) {
                nodeStatuMap.put(mainNodeId, status);
            } else {
                if (status.intValue() == ProcessInstanceNodeRecordStatusEnum.JXZ.getValue()) {
                    nodeStatuMap.put(mainNodeId, status);
                } else if (s.intValue() != ProcessInstanceNodeRecordStatusEnum.JXZ.getValue()) {
                    nodeStatuMap.put(mainNodeId, status);
                }
                if (processInstanceNodeRecord.getNodeType() == NodeTypeEnum.GROUP_APPROVAL.getValue().intValue()) {
                    //分组审批
                    List<ProcessInstanceNodeRecord> list = processNodeRecordList.stream().filter(w -> StrUtil.equalsAny(w.getMainNodeUniqueId(), processInstanceNodeRecord.getMainNodeUniqueId())).toList();

                    ProcessInstanceNodeRecord processInstanceNodeRecordOfEnd = list.stream()
                            .filter(w -> ObjectUtil.equals(w.getStartEndMainNodeType(), FlyFlowConstant.ProcessMainNodeStartEndType.END))
                            .findFirst().orElse(null);

                    if (processInstanceNodeRecordOfEnd != null) {
                        nodeStatuMap.put(mainNodeId, processInstanceNodeRecordOfEnd.getStatus());

                    } else {
                        //判断是否有撤销的
                        ProcessInstanceNodeRecord processInstanceNodeRecordYcx = list.stream()
                                .filter(w -> ObjectUtil.equals(w.getStatus(), ProcessInstanceNodeRecordStatusEnum.YCX.getValue()))
                                .findFirst().orElse(null);
                        if (processInstanceNodeRecordYcx != null) {
                            nodeStatuMap.put(mainNodeId, processInstanceNodeRecordYcx.getStatus());

                        }
                    }
                }
            }

        }

        imageVO.setNodeStatuMap(nodeStatuMap);


        return R.success(imageVO);
    }

    /**
     * 导出流程实例数据
     *
     * @param processInstanceId
     * @return
     */
    @Override
    public R<String> export(String processInstanceId) {

        List<Dict> records = exportData(processInstanceId).getRecords();

        String format = CharSequenceUtil.format("/tmp/{}.xls", IdUtil.fastSimpleUUID());
        ExcelWriter writer = new ExcelWriter(format, "sheet1");


        //定义宽度
        writer.setColumnWidth(1, 20);
        writer.setColumnWidth(2, 20);
        writer.setColumnWidth(3, 20);
        writer.setColumnWidth(4, 20);
        writer.setColumnWidth(5, 20);
        writer.setColumnWidth(6, 20);
        writer.setColumnWidth(7, 20);
        writer.setColumnWidth(8, 20);
        writer.setColumnWidth(9, 20);
        writer.setColumnWidth(10, 50);

        writer.write(records, true);

        writer.close();

        //拼装url

        String upload = fileApi.upload(FileUtil.readBytes(format), CharSequenceUtil.format("{}.xls", IdUtil.fastSimpleUUID()));

        return R.success(upload);
    }

    /**
     * 导出数据
     *
     * @param processInstanceId
     * @return
     */
    public ExportDataVo exportData(String processInstanceId) {
        //查询变量参数
        Map<String, Object> paramMap = CoreHttpUtil.queryProcessInstanceVariables(processInstanceId).getData();


        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceIdWithoutLargeData(processInstanceId);


        //审批记录
        List<ProcessInstanceOperRecord> processInstanceOperRecordList =
                processInstanceOperRecordService.list(QueryWrapper.create().eq(ProcessInstanceOperRecord::getProcessInstanceId, processInstanceId)
                        .eq(ProcessInstanceOperRecord::getTenantId, TenantUtil.get()));

        String operDesc = processInstanceOperRecordList.stream().map(ProcessInstanceOperRecord::getOperDesc).collect(Collectors.joining("\r\n\r\n\r\n"));

        List<Dict> records = new ArrayList<>();

        UserDto user = ApiStrategyFactory.getStrategy().getUser(processInstanceRecord.getUserId(), null);
        List<DeptDto> deptList =
                ApiStrategyFactory.getStrategy().getDeptList(CollUtil.newArrayList(processInstanceRecord.getMainDeptId()));

        //计算需要几行
        Process process = processService.getByFlowId(processInstanceRecord.getFlowId());
        List<FormItemVO> formItemVOList = process.getFormItems();


        //找出明细
        List<FormItemVO> layoutFormList = formItemVOList.stream().filter(w -> CharSequenceUtil.equalsAny(w.getType(), FormTypeEnum.LAYOUT.getValue(), FormTypeEnum.CHILD_FORM_LAYOUT.getValue())).collect(Collectors.toList());
        if (layoutFormList.isEmpty()) {
            Dict set = createExcelCommonContent(processInstanceRecord, user, deptList, operDesc);
            int colIndex = 0;
            for (FormItemVO formItemVO : formItemVOList) {
                Object o = paramMap.get(formItemVO.getId());
                set.set(formItemVO.getName(), o == null ? "" :
                        FormStrategyFactory.getStrategy(formItemVO.getType()).getProcessInstanceExcelShow(JsonUtil.toJSONString(o)));

                colIndex++;
            }
            records.add(set);
        } else {


            for (FormItemVO layoutFormItem : layoutFormList) {

                Object o = paramMap.get(layoutFormItem.getId());
                if (o == null) {
                    continue;
                }
                List<?> list = JsonUtil.toList(o);
                if (list.isEmpty()) {
                    continue;
                }
                int index = 1;
                for (Object object : list) {
                    int colIndex = 0;
                    Dict set = createExcelCommonContent(processInstanceRecord, user, deptList, operDesc);
                    for (FormItemVO formItemVO : formItemVOList) {

                        if (CharSequenceUtil.equals(formItemVO.getType(), FormTypeEnum.LAYOUT.getValue())) {
                            if (formItemVO.getId().equals(layoutFormItem.getId())) {
                                set.put(formItemVO.getName(), CharSequenceUtil.format("{}{}", formItemVO.getName(), index));
                                colIndex++;
                                Map<String, Object> map = BeanUtil.beanToMap(object);
                                List<FormItemVO> subItemList = JsonUtil.toList(FormItemVO.class,
                                        formItemVO.getProps().getOriForm());
                                for (FormItemVO itemVO : subItemList) {
                                    Object value = map.get(itemVO.getId());
                                    String v = value == null ? "" :
                                            FormStrategyFactory.getStrategy(itemVO.getType()).getProcessInstanceExcelShow(JsonUtil.toJSONString(value));
                                    String name = CharSequenceUtil.format("[{}]{}", formItemVO.getName(), itemVO.getName());
                                    set.put(name, v);


                                    if (CharSequenceUtil.equalsAny(itemVO.getType(), FormTypeEnum.UPLOAD_IMAGE.getValue())) {

                                        if (CharSequenceUtil.isNotBlank(v)) {
                                            set.put(name, new XSSFRichTextString(v));

                                        }


                                    }
                                    colIndex++;
                                }

                            } else {
                                set.put(formItemVO.getName(), "");
                                colIndex++;
                                List<FormItemVO> subItemList = JsonUtil.toList(FormItemVO.class,
                                        formItemVO.getProps().getOriForm());

                                for (FormItemVO itemVO : subItemList) {
                                    String name = CharSequenceUtil.format("[{}]{}", formItemVO.getName(), itemVO.getName());
                                    set.put(name, "");


                                    colIndex++;

                                }
                            }

                        } else if (CharSequenceUtil.equals(formItemVO.getType(), FormTypeEnum.CHILD_FORM_LAYOUT.getValue())) {
                            if (formItemVO.getId().equals(layoutFormItem.getId())) {
                                set.put(formItemVO.getName(), CharSequenceUtil.format("{}{}", formItemVO.getName(), index));
                                colIndex++;
                                Map<String, Object> map = BeanUtil.beanToMap(object);
                                List<FormItemVO> subItemList = new ArrayList<>();


                                List<List<List<FormItemVO>>> f = JsonUtil.parseObject(JsonUtil.toJSONString(formItemVO.getProps().getOriForm()), new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                                });
                                for (List<List<FormItemVO>> lists : f) {
                                    for (List<FormItemVO> formItemVOS : lists) {
                                        for (FormItemVO t : formItemVOS) {
                                            if (!CharSequenceUtil.equals(t.getType(), FormTypeEnum.EMPTY.getValue())) {
                                                subItemList.add(t);
                                            }
                                        }
                                    }
                                }

                                for (FormItemVO itemVO : subItemList) {
                                    Object value = map.get(itemVO.getId());
                                    String v = value == null ? "" :
                                            FormStrategyFactory.getStrategy(itemVO.getType()).getProcessInstanceExcelShow(JsonUtil.toJSONString(value));
                                    String name = CharSequenceUtil.format("[{}]{}", formItemVO.getName(), itemVO.getName());
                                    set.put(name, v);


                                    if (CharSequenceUtil.equalsAny(itemVO.getType(), FormTypeEnum.UPLOAD_IMAGE.getValue())) {

                                        if (CharSequenceUtil.isNotBlank(v)) {
                                            set.put(name, new XSSFRichTextString(v));

                                        }


                                    }
                                    colIndex++;
                                }

                            } else {
                                set.put(formItemVO.getName(), "");
                                colIndex++;
                                List<FormItemVO> subItemList = new ArrayList<>();


                                List<List<List<FormItemVO>>> f = JsonUtil.parseObject(JsonUtil.toJSONString(formItemVO.getProps().getOriForm()), new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                                });
                                for (List<List<FormItemVO>> lists : f) {
                                    for (List<FormItemVO> formItemVOS : lists) {
                                        for (FormItemVO t : formItemVOS) {
                                            if (!CharSequenceUtil.equals(t.getType(), FormTypeEnum.EMPTY.getValue())) {
                                                subItemList.add(t);
                                            }
                                        }
                                    }
                                }

                                for (FormItemVO itemVO : subItemList) {
                                    String name = CharSequenceUtil.format("[{}]{}", formItemVO.getName(), itemVO.getName());
                                    set.put(name, "");

                                    colIndex++;

                                }
                            }

                        } else {
                            Object value = paramMap.get(formItemVO.getId());
                            String v = value == null ? "" :
                                    FormStrategyFactory.getStrategy(formItemVO.getType()).getProcessInstanceExcelShow(JsonUtil.toJSONString(value));
                            set.put(formItemVO.getName(), v);

                            if (CharSequenceUtil.equalsAny(formItemVO.getType(), FormTypeEnum.UPLOAD_IMAGE.getValue())) {
                                if (CharSequenceUtil.isNotBlank(v)) {
                                    set.put(formItemVO.getName(), new XSSFRichTextString(v));

                                }


                            }
                            colIndex++;
                        }
                    }
                    records.add(set);

                    index++;
                }
            }
        }

        return new ExportDataVo(records, processInstanceRecord.getFlowId(), null);
    }

    /**
     * 批量导出
     *
     * @param processInstanceParamDto
     * @return
     */
    @Override
    public R<String> exportBatch(ProcessInstanceParamDto processInstanceParamDto) {
        List<ExportDataVo> records = new ArrayList<>();
        for (String processInstanceId : processInstanceParamDto.getProcessInstanceIdList()) {
            ExportDataVo exportDataVo = exportData(processInstanceId);
            String flowId = exportDataVo.getFlowId();
            Process process = processService.getByFlowId(flowId);
            List<FormItemVO> formItemVOList = process.getFormItems();
            String flowUniqueFormId = FormUtil.getFlowUniqueFormId(formItemVOList);
            exportDataVo.setUniqueFormId(flowUniqueFormId);
            records.add(exportDataVo);
        }


        String format = CharSequenceUtil.format("/tmp/{}.xls", IdUtil.fastSimpleUUID());

        //根据flowid分组导出
        Set<String> uniqueFormIdSet = records.stream().map(w -> w.getUniqueFormId()).collect(Collectors.toSet());
        ExcelWriter writer = ExcelUtil.getWriter(format, DateUtil.format(new Date(), "yyyyMMddHHmmssSSS"));

        int index = 0;
        for (String fid : uniqueFormIdSet) {

            if (index > 0) {
                writer.setSheet(DateUtil.format(new Date(), "yyyyMMddHHmmssSSS"));
            }

            //过滤数据
            List<ExportDataVo> collect = records.stream().filter(w -> CharSequenceUtil.equals(w.getUniqueFormId(), fid)).collect(Collectors.toList());

            List<Dict> list = new ArrayList<>();
            for (ExportDataVo exportDataVo : collect) {
                list.addAll(exportDataVo.getRecords());
            }


            //定义宽度
            writer.setColumnWidth(1, 20);
            writer.setColumnWidth(2, 20);
            writer.setColumnWidth(3, 20);
            writer.setColumnWidth(4, 20);
            writer.setColumnWidth(5, 20);
            writer.setColumnWidth(6, 20);
            writer.setColumnWidth(7, 20);
            writer.setColumnWidth(8, 20);
            writer.setColumnWidth(9, 20);
            writer.setColumnWidth(10, 50);

            writer.write(list, true);

            index++;
        }

        writer.close();

        //拼装url

        String upload = fileApi.upload(FileUtil.readBytes(format), CharSequenceUtil.format("{}.xls", IdUtil.fastSimpleUUID()));

        return R.success(upload);

    }

    /**
     * 终止流程
     *
     * @param processInstanceId
     * @return
     */
    @Transactional
    @Override
    public R<Object> stopProcessInstance(String processInstanceId) {


        String userId = UserUtil.getCurrentUserId();
        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(userId, null);


        ProcessInstanceParamDto processInstanceParamDto = new ProcessInstanceParamDto();

        //查询流程信息


        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceIdWithoutLargeData(processInstanceId);

        if (processInstanceRecord.getStatus() != ProcessInstanceRecordStatusEnum.JXZ.getValue().intValue()) {
            return R.fail("流程已结束，不允许撤销");
        }
        String flowId = processInstanceRecord.getFlowId();
        Process process = processService.getByFlowId(flowId);
        FlowSettingDto flowSettingDto = process.getSettings();

        FlowSettingDto.Cancel cancel = flowSettingDto.getCancel();
        if (cancel == null || !cancel.getEnable()) {
            return R.fail("流程不允许撤销");
        }
        Integer num = cancel.getNum();
        if (DateUtil.offsetDay(processInstanceRecord.getCreateTime(), num).before(new Date())) {
            return R.fail(CharSequenceUtil.format("不允许撤销超过{}天的流程", num));
        }


        List<String> allStopProcessInstanceIdList = getAllStopProcessInstanceIdList(processInstanceId);
        CollUtil.reverse(allStopProcessInstanceIdList);
        allStopProcessInstanceIdList.add(processInstanceId);

        processInstanceParamDto.setProcessInstanceIdList(allStopProcessInstanceIdList);
        processInstanceParamDto.setReason(CharSequenceUtil.format("发起人[{}]撤销流程", userDto.getName()));

        R<Object> r = CoreHttpUtil.stopProcessInstance(processInstanceParamDto);

        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }
        processInstanceOperRecordService.saveCancelProcessRecord(userId, processInstanceId);

        return R.success();
    }

    private List<String> getAllStopProcessInstanceIdList(String processInstanceId) {
        List<ProcessInstanceRecord> list = processInstanceRecordService.list(QueryWrapper.create().select(PROCESS_INSTANCE_RECORD.DEFAULT_COLUMNS).eq(ProcessInstanceRecord::getParentProcessInstanceId, processInstanceId));

        List<String> collect = list.stream().map(ProcessInstanceRecord::getProcessInstanceId).collect(Collectors.toList());

        for (ProcessInstanceRecord processInstanceRecord : list) {
            List<String> allStopProcessInstanceIdList = getAllStopProcessInstanceIdList(processInstanceRecord.getProcessInstanceId());

            collect.addAll(allStopProcessInstanceIdList);

        }
        return collect;
    }

    /**
     * 催办
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R<Object> urgeProcessInstance(TaskParamDto taskParamDto) {
        List<TaskDto> taskDtoList = CoreHttpUtil.queryTaskAssignee(null, taskParamDto.getProcessInstanceId(),
                false, null, null).getData();
        if (taskDtoList.isEmpty()) {
            return R.fail("暂无待审批任务需要催办");
        }

        String loginIdAsString = UserUtil.getCurrentUserId();
        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(loginIdAsString, null);


        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceIdWithoutLargeData(taskParamDto.getProcessInstanceId());


        for (TaskDto taskDto : taskDtoList) {
            String assign = taskDto.getAssign();
            if (CharSequenceUtil.isBlank(assign)) {
                continue;
            }
            if (CharSequenceUtil.equals(assign, loginIdAsString)) {
                continue;
            }
            MessageDto messageDto = new MessageDto();
            messageDto.setType(MessageTypeEnum.URGE_TASK.getValue());
            messageDto.setReaded(false);
            messageDto.setUserId(assign);
            messageDto.setBizUniqueId(taskDto.getTaskId());
            messageDto.setFlowId(taskDto.getFlowId());
            messageDto.setTenantId(taskDto.getTaskTenantId());
            messageDto.setProcessTenantId(processInstanceRecord.getTenantId());

            messageDto.setStartUserId(processInstanceRecord.getUserId());
            messageDto.setStartUserName(userDto.getName());
            messageDto.setFlowName(processInstanceRecord.getName());
            messageDto.setGroupName(processInstanceRecord.getGroupName());
            messageDto.setRemark(taskParamDto.getApproveDesc());


            messageDto.setProcessInstanceId(taskParamDto.getProcessInstanceId());

            asyncHanler.handleMessageToSend(messageDto);
        }

        return R.success();
    }

    /**
     * 查询处理中的任务--必须包含任务执行人--排除抢单节点的未分配人员的任务
     *
     * @param processInstanceId
     * @return
     */
    @Override
    public R<List<TaskDto>> queryTaskListInProgress(String processInstanceId) {

        R<List<TaskDto>> listR = CoreHttpUtil.queryTaskAssignee(null, processInstanceId, false, null, null);
        if (!listR.isOk()) {
            return listR;
        }
        List<TaskDto> taskDtoList = listR.getData();

        Set<String> userIdSet = taskDtoList.stream().map(TaskDto::getAssign).filter(CharSequenceUtil::isNotBlank
        ).collect(Collectors.toSet());
        if (CollUtil.isNotEmpty(userIdSet)) {
            Map<String, UserDto> userDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(userIdSet, null);
            for (TaskDto taskDto : taskDtoList) {
                UserDto userDto = userDtoMap.get(taskDto.getAssign());
                taskDto.setUserName(userDto.getName());
            }
        }
        List<TaskDto> collect = taskDtoList.stream().filter(w -> CharSequenceUtil.isNotBlank(w.getAssign())).collect(Collectors.toList());
        return R.success(collect);
    }

    /**
     * 查询流程实例变量
     *
     * @param processInstanceId
     * @return
     */
    @Override
    public R<List<FormItemVO>> queryFormValue(String processInstanceId) {

        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceIdWithoutLargeData(processInstanceId);


        String flowId = processInstanceRecord.getFlowId();
        Process process = processService.getByFlowId(flowId);
        List<FormItemVO> formItemVOS = process.getFormItems();
        Map<String, Object> paramMap = CoreHttpUtil.queryProcessInstanceVariables(processInstanceId).getData();
        for (FormItemVO formItemVO : formItemVOS) {
            formItemVO.setPerm(FlyFlowConstant.FormPermClass.EDIT);

            FormStrategy strategy = FormStrategyFactory.getStrategy(formItemVO.getType());

            //处理表单值
            strategy.handFormValue(formItemVO, paramMap);

            //处理表单空值显示
            strategy.handleFormBlankValue(formItemVO, paramMap);
        }

        return R.success(formItemVOS);
    }

    /**
     * 修改流程变量
     *
     * @param taskParamDto
     * @return
     */
    @Override
    public R<Object> editFormValue(TaskParamDto taskParamDto) {
        return CoreHttpUtil.editFormValue(taskParamDto);
    }

    /**
     * 挂起流程实例
     *
     * @param processInstanceId
     * @return
     */
    @Transactional
    @Override
    public R<Object> suspend(String processInstanceId) {


        return CoreHttpUtil.suspendProcessInstance(processInstanceId);
    }

    /**
     * 激活挂起的流程实例
     *
     * @param processInstanceId
     * @return
     */
    @Transactional
    @Override
    public R<Object> active(String processInstanceId) {

        return CoreHttpUtil.activeProcessInstance(processInstanceId);
    }
}
