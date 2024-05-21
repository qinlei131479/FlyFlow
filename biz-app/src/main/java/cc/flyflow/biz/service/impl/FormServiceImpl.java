package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.entity.*;
import cc.flyflow.biz.service.*;
import cc.flyflow.biz.utils.CoreHttpUtil;
import cc.flyflow.biz.utils.FormUtil;
import cc.flyflow.biz.vo.FormRemoteSelectOptionParamVo;
import cc.flyflow.biz.vo.QueryFormListParamVo;
import cc.flyflow.common.constants.FormTypeEnum;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.dto.FormChangeRecordDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.TaskResultDto;
import cc.flyflow.common.dto.flow.*;
import cc.flyflow.common.dto.flow.node.CopyNode;
import cc.flyflow.common.dto.flow.node.RootNode;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.exception.BusinessException;
import cc.flyflow.common.utils.HttpUtil;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.TenantUtil;
import cc.flyflow.common.utils.ThreadLocalUtil;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class FormServiceImpl implements IFormService {

    @Resource
    private IProcessService processService;

    @Resource
    private IProcessNodeDataService nodeDataService;

    @Resource
    private IProcessInstanceFormValueChangeRecordService processInstanceFormValueChangeRecordService;

    @Resource
    private RedisTemplate redisTemplate;

    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;
    @Resource
    private IProcessInstanceCopyService processCopyService;

    /**
     * 远程请求下拉选项
     *
     * @param formRemoteSelectOptionParamVo
     * @return
     */
    @Override
    public R selectOptions(FormRemoteSelectOptionParamVo formRemoteSelectOptionParamVo) {

        String s =
                HttpUtil.flowExtenstionHttpRequest(formRemoteSelectOptionParamVo.getHttpSetting(),
                        formRemoteSelectOptionParamVo.getParamMap(), formRemoteSelectOptionParamVo.getFlowId(),
                        formRemoteSelectOptionParamVo.getProcessInstanceId(), null, null, null,
                        TenantUtil.get());

        List<SelectValue> selectValueList = JsonUtil.parseArray(s, SelectValue.class);

        if (CollUtil.isEmpty(selectValueList)) {
            return R.fail("选择配置格式错误");
        }

        Set<String> keySet = selectValueList.stream().filter(w -> StrUtil.isNotBlank(w.getKey())).map(w -> w.getKey()).collect(Collectors.toSet());
        if (keySet.size() < selectValueList.size()) {
            return R.fail("选项值格式错误");
        }

        Set<String> valueSet =
                selectValueList.stream().filter(w -> StrUtil.isNotBlank(w.getValue())).map(w -> w.getValue()).collect(Collectors.toSet());
        if (valueSet.size() < selectValueList.size()) {
            return R.fail("选项名称格式错误");
        }

        return R.success(selectValueList);
    }

    /**
     * 获取表单数据
     *
     * @param taskDto
     * @return
     */
    @Override
    public R<List<FormItemVO>> getFormList(QueryFormListParamVo taskDto) {
        String processInstanceId = taskDto.getProcessInstanceId();
        String flowId = taskDto.getFlowId();
        String taskId = taskDto.getTaskId();
        Long ccId = taskDto.getCcId();

        List<FormItemVO> formItemVOList = new ArrayList<>();

        if (ccId != null) {
            formItemVOList.addAll(getCCFormList(ccId));

        } else if (StrUtil.isAllBlank(processInstanceId, taskId) || StrUtil.equals(taskDto.getFrom(), "start")) {
            //没有流程实例 没有任务


            formItemVOList.addAll(getStartFormList(flowId, processInstanceId));

        } else if (StrUtil.isNotBlank(taskId)) {

            formItemVOList.addAll(getTaskFormList(taskId));

        } else if (StrUtil.isNotBlank(processInstanceId)) {
            formItemVOList.addAll(getStartedProcessInstanceFormList(processInstanceId));

        }


        return R.success(formItemVOList);
    }

    /**
     * 表单详情
     *
     * @param taskDto
     * @return
     */
    @Override
    public R getFormDetail(QueryFormListParamVo taskDto) {


        String flowId = taskDto.getFlowId();
        String taskId = taskDto.getTaskId();
        String processInstanceId = taskDto.getProcessInstanceId();
        Long ccId = taskDto.getCcId();

        TaskResultDto taskResultDto = null;
        if (StrUtil.isNotBlank(taskId)) {
            taskResultDto = CoreHttpUtil.queryTask(taskId, StpUtil.getLoginIdAsString()).getData();

        }

        if (StrUtil.isBlank(flowId)) {
            if (null != (ccId)) {
                ProcessInstanceCopy processCopy = processCopyService.getById(ccId);
                flowId = processCopy.getFlowId();
                processInstanceId = processCopy.getProcessInstanceId();
            } else if (StrUtil.isNotBlank(taskId)) {
                flowId = taskResultDto.getFlowId();
                processInstanceId = taskResultDto.getProcessInstanceId();
            } else if (StrUtil.isNotBlank(processInstanceId)) {


                ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceId(processInstanceId);

                flowId = processInstanceRecord.getFlowId();

            }
        }


        Process process = processService.getByFlowId(flowId);
        if (process == null) {
            return R.fail("流程不存在");
        }
        List<FormItemVO> formItemVOList = getFormList(taskDto).getData();

        Node node = JsonUtil.parseObject(process.getProcess(), Node.class);

        RootNode rootNode = (RootNode) node;

        Boolean dynamic = false;

        HttpSetting dynamicFormConfig = rootNode.getDynamicFormConfig();
        if (dynamicFormConfig == null || dynamicFormConfig.getEnable() == null ||
                !dynamicFormConfig.getEnable() || StrUtil.isBlank(dynamicFormConfig.getUrl())) {

            //没有配置远程动态表单

            //查看本地是否配置了
            for (FormItemVO formItemVO : formItemVOList) {

                if (StrUtil.endWith(formItemVO.getType(), FormTypeEnum.ARRANGEMENT.getType())) {
                    Object oriForm = formItemVO.getProps().getOriForm();


                    List<List<FormItemVO>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                            new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                            });
                    for (List<FormItemVO> formItemVOS : list) {
                        for (FormItemVO itemVO : formItemVOS) {
                            List<FormItemVO.DynamicFormConfig> dynamicFormConfig1 = itemVO.getDynamicFormConfig();
                            if (CollUtil.isEmpty(dynamicFormConfig1)) {
                                continue;
                            }
                            for (FormItemVO.DynamicFormConfig formConfig : dynamicFormConfig1) {

                                if (formConfig.getCondition() == null || CollUtil.isEmpty(formConfig.getCondition().getConditionList())) {
                                    continue;
                                }
                                dynamic = true;
                                break;

                            }
                        }
                    }
                } else {
                    List<FormItemVO.DynamicFormConfig> dynamicFormConfig1 = formItemVO.getDynamicFormConfig();
                    if (CollUtil.isEmpty(dynamicFormConfig1)) {
                        continue;
                    }
                    for (FormItemVO.DynamicFormConfig formConfig : dynamicFormConfig1) {

                        if (formConfig.getCondition() == null || CollUtil.isEmpty(formConfig.getCondition().getConditionList())) {
                            continue;
                        }
                        dynamic = true;
                        break;

                    }

                }


            }
        } else {
            dynamic = true;
        }
        //处理流程里表单变更记录
        Map<String, List<FormChangeRecordDto>> formChangeRecordMap = new HashMap<>();
        if (StrUtil.isNotBlank(processInstanceId)) {

            List<ProcessInstanceFormValueChangeRecord> formValueChangeRecordList = processInstanceFormValueChangeRecordService.lambdaQuery()
                    .eq(ProcessInstanceFormValueChangeRecord::getProcessInstanceId, processInstanceId)
                    .orderByAsc(ProcessInstanceFormValueChangeRecord::getCreateTime)
                    .list();


            for (FormItemVO formItemVO : formItemVOList) {


                if (StrUtil.equals(formItemVO.getType(), FormTypeEnum.ARRANGEMENT.getType())) {
                    Object oriForm = formItemVO.getProps().getOriForm();
                    List<List<FormItemVO>> formItemVoList = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                            new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                            });
                    for (List<FormItemVO> formItemVOS : formItemVoList) {
                        for (FormItemVO itemVO : formItemVOS) {
                            if (StrUtil.equals(itemVO.getType(), FormTypeEnum.EMPTY.getType())) {
                                continue;
                            }

                            List<ProcessInstanceFormValueChangeRecord> collect = formValueChangeRecordList.stream().filter(w -> StrUtil.equals(w.getFormId(), itemVO.getId())).collect(Collectors.toList());

                            if (CollUtil.isEmpty(collect)) {
                                continue;
                            }
                            List<FormChangeRecordDto> list = new ArrayList<>();

                            Set<String> userIdSet = collect.stream().map(ProcessInstanceFormValueChangeRecord::getUserId).collect(Collectors.toSet());
                            Map<String, UserDto> userDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(userIdSet);
                            for (ProcessInstanceFormValueChangeRecord processInstanceFormValueChangeRecord : collect) {
                                String userId = processInstanceFormValueChangeRecord.getUserId();
                                String oldValue = processInstanceFormValueChangeRecord.getOldValue();
                                String newValue = processInstanceFormValueChangeRecord.getNewValue();

                                UserDto userDto = userDtoMap.get(userId);

                                FormChangeRecordDto formChangeRecordDto = new FormChangeRecordDto();
                                formChangeRecordDto.setFormId(processInstanceFormValueChangeRecord.getFormId());
                                formChangeRecordDto.setUserId(userId);
                                formChangeRecordDto.setUserName(userDto.getName());
                                formChangeRecordDto.setValue(JsonUtil.toObject(newValue));
                                formChangeRecordDto.setOldValue(JsonUtil.toObject(oldValue));
                                formChangeRecordDto.setDate(DateUtil.formatDateTime(processInstanceFormValueChangeRecord.getCreateTime()));


                                list.add(formChangeRecordDto);
                            }
                            formChangeRecordMap.put(itemVO.getId(), list);

                        }
                    }

                    continue;

                }

                List<ProcessInstanceFormValueChangeRecord> collect = formValueChangeRecordList.stream().filter(w -> StrUtil.equals(w.getFormId(), formItemVO.getId())).collect(Collectors.toList());


                if (CollUtil.isEmpty(collect)) {
                    continue;
                }
                List<FormChangeRecordDto> list = new ArrayList<>();

                Set<String> userIdSet = collect.stream().map(ProcessInstanceFormValueChangeRecord::getUserId).collect(Collectors.toSet());
                Map<String, UserDto> userDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(userIdSet);

                for (ProcessInstanceFormValueChangeRecord processInstanceFormValueChangeRecord : collect) {
                    String userId = processInstanceFormValueChangeRecord.getUserId();
                    String oldValue = processInstanceFormValueChangeRecord.getOldValue();
                    String newValue = processInstanceFormValueChangeRecord.getNewValue();

                    UserDto userDto = userDtoMap.get(userId);

                    FormChangeRecordDto formChangeRecordDto = new FormChangeRecordDto();
                    formChangeRecordDto.setFormId(processInstanceFormValueChangeRecord.getFormId());
                    formChangeRecordDto.setUserId(userId);
                    formChangeRecordDto.setUserName(userDto.getName());
                    formChangeRecordDto.setValue(JsonUtil.toObject(newValue));
                    formChangeRecordDto.setOldValue(JsonUtil.toObject(oldValue));
                    formChangeRecordDto.setDate(DateUtil.formatDateTime(processInstanceFormValueChangeRecord.getCreateTime()));


                    list.add(formChangeRecordDto);
                }
                formChangeRecordMap.put(formItemVO.getId(), list);
            }
        }


        Dict set = Dict.create()
                .set("flowId", flowId)
                .set("processName", process.getName())
                .set("processRemark", process.getRemark())
                .set("taskId", taskId)
                .set("processInstanceId", processInstanceId)
                .set("nodeId", taskResultDto==null?null:taskResultDto.getNodeId())
                .set("executionId", taskResultDto==null?null:taskResultDto.getExecutionId())
                .set("formList", formItemVOList)
                .set("dynamic", dynamic)
                .set("formChangeRecord", formChangeRecordMap)
                .set("selectStartDept", false)
                .set("startUserDeptList", new ArrayList<>());
        //如果是发起表单 选择当前发起流程的部门
        if (StrUtil.equals("start", taskDto.getFrom())) {
            String loginIdAsString = StpUtil.getLoginIdAsString();
            UserDto userDto = ApiStrategyFactory.getStrategy().getUser(loginIdAsString);
            List<String> deptIdList = userDto.getDeptIdList();

            List<DeptDto> deptList = ApiStrategyFactory.getStrategy().getDeptList(deptIdList);

            //说明是重新发起的
            if (StrUtil.isBlank(processInstanceId)) {
                set.put("startUserDeptList", deptList);
                set.put("selectStartDept", true);
            } else {
                ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceId(processInstanceId);
                String mainDeptId = processInstanceRecord.getMainDeptId();
                //找出来不同于流程的主部门id
                List<DeptDto> neDeptList =
                        deptList.stream().filter(w -> !StrUtil.equals(w.getId(), mainDeptId)).collect(Collectors.toList());
                //找出来相同的部门id 将之前流程发起的部门放在第一位
                List<DeptDto> eqDeptList =
                        deptList.stream().filter(w -> StrUtil.equals(w.getId(), mainDeptId)).collect(Collectors.toList());
                eqDeptList.addAll(neDeptList);
                set.put("startUserDeptList", eqDeptList);
                set.put("selectStartDept", true);

            }

        } else if (StrUtil.isNotBlank(processInstanceId) && StrUtil.isNotBlank(taskId) && taskResultDto.getCurrentTask()) {
            ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceId(processInstanceId);
            String mainDeptId = processInstanceRecord.getMainDeptId();
            if (StrUtil.isBlank(mainDeptId)) {
                set.put("selectStartDept", true);

                String loginIdAsString = StpUtil.getLoginIdAsString();
                UserDto userDto = ApiStrategyFactory.getStrategy().getUser(loginIdAsString);
                List<String> deptIdList = userDto.getDeptIdList();

                List<DeptDto> deptList = ApiStrategyFactory.getStrategy().getDeptList(deptIdList);
                set.put("startUserDeptList", deptList);
            }

        }

        return R.success(set);
    }

    /**
     * 动态表单
     *
     * @param queryFormListParamVo
     * @return
     */
    @Override
    public R<Map<String, Object>> dynamicFormList(QueryFormListParamVo queryFormListParamVo) {
        String flowId = queryFormListParamVo.getFlowId();
        String processInstanceId = queryFormListParamVo.getProcessInstanceId();
        String taskId = queryFormListParamVo.getTaskId();
        Long ccId = queryFormListParamVo.getCcId();
        String userId = StpUtil.getLoginIdAsString();

        if (StrUtil.isBlank(flowId) && StrUtil.isNotBlank(processInstanceId)) {
            ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceId(processInstanceId);
            flowId = processInstanceRecord.getFlowId();
        }


        Process process = processService.getByFlowId(flowId);
        if (process == null) {
            return R.fail("流程不存在");
        }
        List<FormItemVO> formItemVOList = queryFormListParamVo.getFormItemVOList();
        if (ccId != null || (StrUtil.isBlank(taskId) && StrUtil.isNotBlank(processInstanceId))) {
            //抄送页面 或者不是任务页面
            return R.success(Dict.create().set("afterFormIndex", -1).set("formList", formItemVOList));

        }
        //判断是否是当前待办任务页面
        if (StrUtil.isNotBlank(taskId)) {
            TaskResultDto taskResultDto = CoreHttpUtil.queryTask(taskId, userId).getData();
            if (!taskResultDto.getCurrentTask()) {
                //不是当前待办任务
                return R.success(Dict.create().set("afterFormIndex", -1).set("formList", formItemVOList));

            }
        }
        Map<String, Object> paramMap = queryFormListParamVo.getParamMap();
        String rediskey = StrUtil.format("dynamic-form-key-{}-{}", flowId, queryFormListParamVo.getRandomId());

        Object o = redisTemplate.opsForValue().get(rediskey);
        Map<String, Object> oldParamMap = new HashMap<>();
        Integer afterFormIndex = -1;
        log.info("动态表单索引:{} redis值是否空:{} redisKey:{}", afterFormIndex, o == null, rediskey);
        if (o != null) {
            Map<String, Object> map = JsonUtil.parseObject(JsonUtil.toJSONString(o), new JsonUtil.TypeReference<Map<String, Object>>() {
            });
            oldParamMap.putAll(map);

            //没有配置远程动态表单
            afterFormIndex = FormUtil.getDiffFormValueIndex(formItemVOList, paramMap, oldParamMap);
        } else if (StrUtil.isNotBlank(processInstanceId)) {
            //第一次 从流程变量获取
            Map<String, Object> data = CoreHttpUtil.queryExecutionVariables(processInstanceId).getData();
            afterFormIndex = MapUtil.getInt(data, "dynamicFormLastIndex", -1);
        }
        log.info("动态表单索引：{}", afterFormIndex);
        //存入缓存
        redisTemplate.opsForValue().set(rediskey, JsonUtil.toJSONString(paramMap), Duration.ofDays(2));

        handleDynamicForm(process.getProcess(), paramMap, formItemVOList, flowId, processInstanceId,
                taskId, afterFormIndex);


        return R.success(Dict.create().set("afterFormIndex", afterFormIndex).set("formList", formItemVOList));
    }

    /**
     * 处理动态表单
     *
     * @param paramMap
     * @param formItemVOList
     * @param flowId
     * @param processInstanceId
     */
    private void handleDynamicForm(String process, Map<String, Object> paramMap,
                                   List<FormItemVO> formItemVOList, String flowId, String processInstanceId,
                                   String taskId,
                                   int afterFormIndex
    ) {

        Node node = JsonUtil.parseObject(process, Node.class);

        RootNode rootNode = (RootNode) node;

        HttpSetting dynamicFormConfig = rootNode.getDynamicFormConfig();
        if (dynamicFormConfig == null || dynamicFormConfig.getEnable() == null ||
                !dynamicFormConfig.getEnable() || StrUtil.isBlank(dynamicFormConfig.getUrl())) {


            //查看本地是否配置了
            for (FormItemVO formItemVO : formItemVOList) {

                FormUtil.handPageDynamicFormData(formItemVO, processInstanceId, paramMap, afterFormIndex);

            }

            return;
        }


        if (StrUtil.isNotBlank(taskId)) {
            String userId = StpUtil.getLoginIdAsString();


            R<TaskResultDto> r = CoreHttpUtil.queryTask(taskId, userId);

            TaskResultDto taskResultDto = r.getData();

            if (!taskResultDto.getCurrentTask()) {
                return;
            }

        } else if (StrUtil.isNotBlank(processInstanceId)) {
            return;
        }


        String result = HttpUtil.flowExtenstionHttpRequest(dynamicFormConfig,
                paramMap,
                flowId,
                processInstanceId, null, null, null, TenantUtil.get());
        if (StrUtil.isBlank(result)) {
            throw new BusinessException("网络请求异常");
        }
        Map<Object, Object> jsonObject = JsonUtil.parseObject(result);
        if (jsonObject.isEmpty()) {
            return;
        }
        for (FormItemVO formItemVO : formItemVOList) {
            List<HttpSettingData> resultConfigList = dynamicFormConfig.getResult();
            for (HttpSettingData httpSettingData : resultConfigList) {
                if (!StrUtil.equals(httpSettingData.getValue(), formItemVO.getId())) {
                    continue;
                }
                String field = httpSettingData.getField();
                Object o = jsonObject.get(field);
                if (o == null) {
                    continue;
                }
                String contentConfig = httpSettingData.getContentConfig();
                if (StrUtil.equalsAny(contentConfig, "perm", "required")) {
                    ReflectUtil.setFieldValue(formItemVO, contentConfig, o);

                } else {
                    ReflectUtil.setFieldValue(formItemVO.getProps(), contentConfig, o);

                }
            }

            FormUtil.handFormMarkBlank(formItemVO);

        }

    }

    private List<FormItemVO> getCCFormList(long ccId) {

        ProcessInstanceCopy processCopy = processCopyService.getById(ccId);
        String processInstanceId = processCopy.getProcessInstanceId();

        String flowId = processCopy.getFlowId();
        Process oaForms = processService.getByFlowId(flowId);

        //获取流程实例中最新的变量
        Map<String, Object> variableMap = CoreHttpUtil.queryExecutionVariables(processInstanceId).getData();

        String nodeId = processCopy.getNodeId();


        String data = nodeDataService.getNodeData(flowId, nodeId).getData();
        Node node = JsonUtil.parseObject(data, Node.class);

        CopyNode copyNode = (CopyNode) node;

        Map<String, String> formPerms = copyNode.getFormPerms();


        String formItemString = oaForms.getFormItemsPc();
        boolean mobile = ThreadLocalUtil.getUserAgent().isMobile();
        if (mobile) {
            formItemString = oaForms.getFormItems();
        }
        List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItemString, FormItemVO.class);
        for (FormItemVO formItemVO : formItemVOList) {

            FormUtil.handFormPerm(formItemVO, formPerms, ProcessInstanceConstant.FormPermClass.HIDE,
                    ProcessInstanceConstant.FormPermClass.READ);

            FormUtil.handFormValueAndOptions(formItemVO, variableMap, flowId, processInstanceId);


            FormUtil.handFormMarkBlank(formItemVO);
            //处理分栏布局的表单

            FormUtil.handArrangementForm(formItemVO, variableMap, formPerms, ProcessInstanceConstant.FormPermClass.READ);

        }
        return formItemVOList;
    }


    /**
     * 我发起的流程表单
     *
     * @param processInstanceId
     * @return
     */
    private List<FormItemVO> getStartedProcessInstanceFormList(String processInstanceId) {


        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceId(processInstanceId);


        String flowId = processInstanceRecord.getFlowId();
        Process oaForms = processService.getByFlowId(flowId);


        //发起人变量数据
        Map<String, Object> variableMap = CoreHttpUtil.queryExecutionVariables(processInstanceId).getData();
        //发起人表单权限
        String process = oaForms.getProcess();
        Node nodeDto = JsonUtil.parseObject(process, Node.class);
        Map<String, String> formPerms1 = null;

        if (nodeDto instanceof RootNode) {
            RootNode rootNode = (RootNode) nodeDto;
            formPerms1 = rootNode.getFormPerms();
        }

        if (nodeDto instanceof SuperUserNode) {
            SuperUserNode rootNode = (SuperUserNode) nodeDto;
            formPerms1 = rootNode.getFormPerms();
        }


        String formItemString = oaForms.getFormItemsPc();
        boolean mobile = ThreadLocalUtil.getUserAgent().isMobile();
        if (mobile) {
            formItemString = oaForms.getFormItems();
        }
        List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItemString, FormItemVO.class);
        for (FormItemVO formItemVO : formItemVOList) {

            FormUtil.handFormPerm(formItemVO, formPerms1, ProcessInstanceConstant.FormPermClass.READ, ProcessInstanceConstant.FormPermClass.READ);

            FormUtil.handFormValueAndOptions(formItemVO, variableMap, flowId, processInstanceId);

            FormUtil.handFormMarkBlank(formItemVO);

            //处理分栏布局的表单
            FormUtil.handArrangementForm(formItemVO, variableMap, formPerms1, ProcessInstanceConstant.FormPermClass.READ);

        }
        return formItemVOList;
    }

    /**
     * 查询任务表单列表
     *
     * @param taskId
     * @return
     */
    private List<FormItemVO> getTaskFormList(String taskId) {


        String userId = StpUtil.getLoginIdAsString();


        R<TaskResultDto> r = CoreHttpUtil.queryTask(taskId, userId);

        TaskResultDto taskResultDto = r.getData();

        String flowId = taskResultDto.getFlowId();

        String processInstanceId = taskResultDto.getProcessInstanceId();
        Process oaForms = processService.getByFlowId(flowId);


        //变量
        Map<String, Object> paramMap = taskResultDto.getVariableAll();
        Boolean currentTask = taskResultDto.getCurrentTask();
        if (!currentTask) {
            Map<String, Object> map = CoreHttpUtil.queryExecutionVariables(taskResultDto.getProcessInstanceId()).getData();
            paramMap.putAll(map);

        }


        //当前节点数据
        String nodeId = taskResultDto.getNodeId();
        if (StrUtil.startWith(nodeId, ProcessInstanceConstant.VariableKey.START_NODE)) {
            nodeId = ProcessInstanceConstant.VariableKey.START_NODE;
        }

        Node node = nodeDataService.getNode(flowId, nodeId).getData();
        Map<String, String> formPerms = null;

        if (node instanceof RootNode) {
            RootNode rootNode = (RootNode) node;
            formPerms = rootNode.getFormPerms();
        }

        if (node instanceof SuperUserNode) {
            SuperUserNode rootNode = (SuperUserNode) node;
            formPerms = rootNode.getFormPerms();
        }


        String formItemString = oaForms.getFormItemsPc();
        boolean mobile = ThreadLocalUtil.getUserAgent().isMobile();
        if (mobile) {
            formItemString = oaForms.getFormItems();
        }

        List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItemString, FormItemVO.class);
        for (FormItemVO formItemVO : formItemVOList) {

            FormUtil.handFormPerm(formItemVO, formPerms, ProcessInstanceConstant.FormPermClass.READ,
                    (!currentTask) ?
                            ProcessInstanceConstant.FormPermClass.READ :
                            null
            );

            FormUtil.handFormValueAndOptions(formItemVO, paramMap, flowId, processInstanceId);

            FormUtil.handFormMarkBlank(formItemVO);

            //处理分栏布局的表单


            FormUtil.handArrangementForm(formItemVO, paramMap, formPerms, (!currentTask) ?
                    ProcessInstanceConstant.FormPermClass.READ :
                    null);

        }


        return formItemVOList;

    }

    /**
     * 发起流程表单
     *
     * @param flowId
     * @param processInstanceId
     * @return
     */
    private List<FormItemVO> getStartFormList(String flowId, String processInstanceId) {


        Process oaForms = processService.getByFlowId(flowId);

        String process = oaForms.getProcess();
        String formItemString = oaForms.getFormItemsPc();
        boolean mobile = ThreadLocalUtil.getUserAgent().isMobile();
        if (mobile) {
            formItemString = oaForms.getFormItems();
        }
        Node startNode = JsonUtil.parseObject(process, Node.class);


        Map<String, String> formPerms = null;

        if (startNode instanceof RootNode) {
            RootNode rootNode = (RootNode) startNode;
            formPerms = rootNode.getFormPerms();
        }

        if (startNode instanceof SuperUserNode) {
            SuperUserNode rootNode = (SuperUserNode) startNode;
            formPerms = rootNode.getFormPerms();
        }

        List<FormItemVO> t = JsonUtil.parseArray(formItemString, FormItemVO.class);


        Map<String, Object> processParamMap = new HashMap<>();

        if (StrUtil.isNotBlank(processInstanceId)) {
            Map<String, Object> data = CoreHttpUtil.queryExecutionVariables(processInstanceId).getData();
            processParamMap.putAll(data);
        }

        for (FormItemVO formItemVO : t) {
            String perm = MapUtil.getStr(formPerms, formItemVO.getId(), ProcessInstanceConstant.FormPermClass.EDIT);
            formItemVO.setPerm(perm);

            FormItemVO.Props formItemVOProps = formItemVO.getProps();
            if (StrUtil.equals(formItemVO.getType(), FormTypeEnum.ARRANGEMENT.getType())) {
                Object oriForm = formItemVOProps.getOriForm();

                List<List<FormItemVO>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                        new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                        });
                for (List<FormItemVO> formItemVOS : list) {
                    for (FormItemVO itemVO : formItemVOS) {
                        String perm1 = MapUtil.getStr(formPerms, itemVO.getId(),
                                ProcessInstanceConstant.FormPermClass.EDIT);
                        itemVO.setPerm(perm1);
                        handleForm(itemVO, processParamMap, flowId, processInstanceId);


                    }
                }
                formItemVOProps.setValue(list);

            } else if (StrUtil.equals(formItemVO.getType(), FormTypeEnum.LAYOUT.getType())) {
                //明细
                Object oriForm = formItemVOProps.getOriForm();
                List<FormItemVO> subList = JsonUtil.toList(FormItemVO.class, oriForm);
                for (FormItemVO itemVO : subList) {
                    String perm1 = MapUtil.getStr(formPerms, itemVO.getId(), ProcessInstanceConstant.FormPermClass.EDIT);
                    itemVO.setPerm(perm1);

                    handleForm(itemVO, processParamMap, flowId, processInstanceId);


                }

                List list = new ArrayList();
                list.add(subList);

                formItemVOProps.setValue(list);


                if (StrUtil.isNotBlank(processInstanceId)) {

                    List<Map<String, Object>> subParamList = MapUtil.get(processParamMap, formItemVO.getId(),
                            new cn.hutool.core.lang.TypeReference<List<Map<String, Object>>>() {
                            });


                    List<List<FormItemVO>> l = new ArrayList<>();
                    for (Map<String, Object> map : subParamList) {
                        List<FormItemVO> subItemList = JsonUtil.toList(FormItemVO.class, oriForm);
                        for (FormItemVO itemVO : subItemList) {
                            Object value1 = map.get(itemVO.getId());
                            FormUtil.handDefaultNullValue(itemVO, value1);

                        }
                        l.add(subItemList);
                    }
                    formItemVOProps.setValue(l);
                }

            } else {

                handleForm(formItemVO, processParamMap, flowId, processInstanceId);
            }

        }
        return t;
    }


    /**
     * 处理表单
     *
     * @param formItemVO
     * @param flowId
     * @param processInstanceId
     */
    private static void handleForm(FormItemVO formItemVO, Map<String, Object> processParamMap, String flowId,
                                   String processInstanceId) {
        FormItemVO.Props formItemVOProps = formItemVO.getProps();

        //处理单选多选选项

        if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.SINGLE_SELECT.getType(),
                FormTypeEnum.MULTI_SELECT.getType())) {

            FormUtil.handSelectOptions(formItemVO, processParamMap, flowId, processInstanceId);


        }

        if (CollUtil.isNotEmpty(processParamMap)) {
            Object o = processParamMap.get(formItemVO.getId());
            formItemVOProps.setValue(o);
            return;
        }

        if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.SELECT_USER.getType(), FormTypeEnum.SELECT_MULTI_USER.getType())) {
            Boolean defaultRoot = formItemVOProps.getDefaultRoot();
            if (defaultRoot != null && defaultRoot) {
                //处理默认值
                UserDto user = ApiStrategyFactory.getStrategy().getUser(StpUtil.getLoginIdAsString());
                NodeUser nodeUserDto = new NodeUser();
                nodeUserDto.setId(String.valueOf(user.getId()));
                nodeUserDto.setName(user.getName());
                nodeUserDto.setType(NodeUserTypeEnum.USER.getKey());
                nodeUserDto.setSelected(true);
                nodeUserDto.setAvatar(user.getAvatarUrl());

                formItemVOProps.setValue(CollUtil.newArrayList(nodeUserDto));
            }
        }
        if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.DATE.getType())) {
            Boolean defaultRoot = formItemVOProps.getDefaultRoot();
            if (defaultRoot != null && defaultRoot) {
                //处理默认值


                formItemVOProps.setValue(DateUtil.format(new Date(), DatePattern.NORM_DATE_PATTERN));
            }
        }
        if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.DATE_TIME.getType())) {
            Boolean defaultRoot = formItemVOProps.getDefaultRoot();
            if (defaultRoot != null && defaultRoot) {
                //处理默认值


                formItemVOProps.setValue(DateUtil.format(new Date(), DatePattern.NORM_DATETIME_PATTERN));
            }
        }
        if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.TIME.getType())) {
            Boolean defaultRoot = formItemVOProps.getDefaultRoot();
            if (defaultRoot != null && defaultRoot) {
                //处理默认值


                formItemVOProps.setValue(DateUtil.format(new Date(), DatePattern.NORM_TIME_PATTERN));
            }
        }
        if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.SIGNATURE.getType()) && formItemVOProps.getLastContent() && StrUtil.isBlankIfStr(formItemVOProps.getValue())) {

            ISignatureRecordService bean = SpringUtil.getBean(ISignatureRecordService.class);

            List<SignatureRecord> signatureRecordList = bean.lambdaQuery().eq(SignatureRecord::getUserId, StpUtil.getLoginIdAsString())
                    .orderByDesc(SignatureRecord::getCreateTime)
                    .list();
            if (CollUtil.isNotEmpty(signatureRecordList)) {
                SignatureRecord signatureRecord = signatureRecordList.get(0);
                formItemVOProps.setValue(signatureRecord.getUrl());

            }

        }
        if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.SELECT_DEPT.getType(), FormTypeEnum.SELECT_MULTI_DEPT.getType())) {
            Boolean defaultRoot = formItemVOProps.getDefaultRoot();
            if (defaultRoot != null && defaultRoot) {
                //处理默认值
                UserDto user = ApiStrategyFactory.getStrategy().getUser(StpUtil.getLoginIdAsString());
                List<String> deptIdList = user.getDeptIdList();
                List<DeptDto> deptList = ApiStrategyFactory.getStrategy().getDeptList(deptIdList);
                List<NodeUser> nodeUserList = new ArrayList<>();
                for (DeptDto deptDto : deptList) {
                    NodeUser nodeUserDto = new NodeUser();
                    nodeUserDto.setId(String.valueOf(deptDto.getId()));
                    nodeUserDto.setName(deptDto.getName());
                    nodeUserDto.setType(NodeUserTypeEnum.DEPT.getKey());
                    nodeUserDto.setSelected(true);

                    nodeUserList.add(nodeUserDto);
                }
                formItemVOProps.setValue(nodeUserList);


                if (StrUtil.equals(formItemVO.getType(), FormTypeEnum.SELECT_DEPT.getType())) {
                    //单部门
                    formItemVOProps.setValue(CollUtil.newArrayList(nodeUserList.get(0)));

                }

            }
        }

    }
}
