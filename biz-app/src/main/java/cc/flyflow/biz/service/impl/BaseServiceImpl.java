package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.constants.ProcessInstanceRecordStatusEnum;
import cc.flyflow.biz.constants.SystemConstants;
import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.entity.*;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.biz.service.*;
import cc.flyflow.biz.utils.CoreHttpUtil;
import cc.flyflow.biz.utils.NodeFormatUtil;
import cc.flyflow.biz.utils.PrintUtil;
import cc.flyflow.biz.vo.*;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.dto.*;
import cc.flyflow.common.dto.flow.FormItemVO;
import cc.flyflow.common.dto.flow.HttpSetting;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.utils.HttpUtil;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.NodeUtil;
import cc.flyflow.common.utils.TenantUtil;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.resource.ClassPathResource;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Slf4j
public class BaseServiceImpl implements IBaseService {

    @Resource
    private IProcessInstanceCopyService processCopyService;
    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;

    @Resource
    private IProcessNodeDataService processNodeDataService;

    @Resource
    private IProcessService processService;
    @Resource
    private IProcessInstanceNodeRecordService processNodeRecordService;
    @Resource
    private IProcessInstanceAssignUserRecordService processNodeRecordAssignUserService;
    @Resource
    private IProcessInstanceOperRecordService processInstanceOperRecordService;

    @Resource
    private RedisTemplate redisTemplate;
    @Resource
    private IFileService fileService;
    @Resource
    private ISignatureRecordService signatureRecordService;

    /**
     * 修改前端版本号
     *
     * @param webVersionVO
     * @return
     */
    @Override
    public R setWebVersion(WebVersionVO webVersionVO) {

        redisTemplate.opsForValue().set(SystemConstants.VERSION_REDIS_KEY, webVersionVO.getVersionNo());

        return R.success();
    }

    /**
     * 获取当前系统前端版本号
     *
     * @return
     */
    @Override
    public R getWebVersion() {
        Object o = redisTemplate.opsForValue().get(SystemConstants.VERSION_REDIS_KEY);

        return R.success(o);
    }

    /**
     * 首页数据
     *
     * @return
     */
    @Override
    public R<IndexPageStatistics> index() {

        String userId = StpUtil.getLoginIdAsString();


        Long coypNum = processCopyService.lambdaQuery().eq(ProcessInstanceCopy::getUserId, userId).count();

        Long startendNum = processInstanceRecordService.lambdaQuery().eq(ProcessInstanceRecord::getUserId, userId).count();

        IndexPageStatistics indexPageStatistics = CoreHttpUtil.querySimpleData(userId).getData();
        indexPageStatistics.setCopyNum(coypNum);
        indexPageStatistics.setStartedNum(startendNum);

        return R.success(indexPageStatistics);
    }

    /**
     * 获取所有地区数据
     *
     * @return
     */
    @Override
    public R areaList() {

        ClassPathResource classPathResource = new ClassPathResource("area.json");
        String json = FileUtil.readUtf8String(classPathResource.getFile());
//
//        List<AreaVO> areaVOList = CommonUtil.parseArray(json, AreaVO.class);
//        List<AreaVO> provinceList = areaVOList.stream().filter(w -> StrUtil.endWith(w.getCode(), "0000")).collect(Collectors.toList());
//        List<AreaVO> cityList =
//                areaVOList.stream()
//                        .filter(w -> !StrUtil.endWith(w.getCode(), "0000"))
//                        .filter(w -> StrUtil.endWith(w.getCode(), "00"))
//                        .collect(Collectors.toList());
//        List<AreaVO> areaList =
//                areaVOList.stream()
//                        .filter(w -> !StrUtil.endWith(w.getCode(), "0000"))
//                        .filter(w -> !StrUtil.endWith(w.getCode(), "00"))
//                        .collect(Collectors.toList());
//        provinceList.forEach(res -> res.setParentCode("000000"));
//        cityList.forEach(res -> res.setParentCode(res.getProvince() + "0000"));
//        areaList.forEach(res -> res.setParentCode(res.getProvince() + res.getCity() + "00"));
//
//        List<AreaVO> list = new ArrayList<>();
//        list.addAll(provinceList);
//        list.addAll(cityList);
//        list.addAll(areaList);
//        List<TreeNode<String>> nodeList = CollUtil.newArrayList();
//        for (AreaVO areaVO : list) {
//
//            TreeNode<String> treeNode = new TreeNode<>(areaVO.getCode(), areaVO.getParentCode(),
//                    areaVO.getName(), "000000");
//            nodeList.add(treeNode);
//        }
//        List<Tree<String>> treeList = TreeUtil.build(nodeList, "000000");


        return R.success(JsonUtil.parseArray(json));
    }

    /**
     * 同步数据
     *
     * @return
     */
    @Override
    public R loadRemoteData() {
        ApiStrategyFactory.getStrategy().loadRemoteData();
        return R.success();
    }

    /**
     * 格式化流程显示
     *
     * @param nodeFormatParamVo
     * @return
     */
    @Override
    public R<NodeFormatResultVo> formatStartNodeShow(NodeFormatParamVo nodeFormatParamVo) {

        String flowId = nodeFormatParamVo.getFlowId();
        String processInstanceId = nodeFormatParamVo.getProcessInstanceId();

        String taskId = nodeFormatParamVo.getTaskId();
        String ccId = nodeFormatParamVo.getCcId();


        if (StrUtil.isAllBlank(flowId, processInstanceId)) {

            if (StrUtil.isNotBlank(taskId)) {
                TaskResultDto taskResultDto = CoreHttpUtil.queryTask(taskId, null).getData();
                flowId = taskResultDto.getFlowId();
                processInstanceId = taskResultDto.getProcessInstanceId();
            } else if (StrUtil.isNotBlank(ccId)) {
                ProcessInstanceCopy copy = processCopyService.getById(ccId);

                flowId = copy.getFlowId();
                processInstanceId = copy.getProcessInstanceId();
            }

        }
        if (StrUtil.isBlank(flowId) && StrUtil.isNotBlank(processInstanceId)) {
            ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceId(processInstanceId);
            flowId = processInstanceRecord.getFlowId();
        }
        if (StrUtil.isAllBlank(flowId, processInstanceId)) {
            return R.success(new ArrayList<>());
        }

        //处理参数
        Map<String, Object> paramMap = nodeFormatParamVo.getParamMap();

        String process = null;
        if (StrUtil.isNotBlank(processInstanceId) && !StrUtil.equals(nodeFormatParamVo.getFrom(), "start")) {


            ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceId(processInstanceId);

            flowId = processInstanceRecord.getFlowId();
            process = processInstanceRecord.getProcess();

            //流程发起了 设置主部门id
            paramMap.put(ProcessInstanceConstant.VariableKey.START_USER_MAIN_DEPTID_KEY,
                    processInstanceRecord.getMainDeptId());

        }
        if (StrUtil.isBlank(process)) {
            Process oaForms = processService.getByFlowId(flowId);
            process = oaForms.getProcess();
        }
        Node nodeDto = JsonUtil.parseObject(process, Node.class);

        //要指定人员的
        Map<String, List<String>> selectUserNodeIdMap = NodeUtil.selectUserNodeId(nodeDto);
        List<String> selectUserNodeIdList = new ArrayList<>();

        //禁止指定审批人
        boolean disableSelectUser = true;

        if (paramMap == null) {
            paramMap = new HashMap<>();
        }
        if (StrUtil.isNotBlank(ccId)) {
            //抄送节点

            ProcessInstanceCopy processInstanceCopy = processCopyService.getById(ccId);
            Map<String, Object> variableMap = JsonUtil.parseObject(processInstanceCopy.getFormData(),
                    new JsonUtil.TypeReference<Map<String, Object>>() {
                    });
            if (variableMap == null) {
                variableMap = new HashMap<>();
            }

            paramMap.putAll(variableMap);
        } else if (StrUtil.isNotBlank(nodeFormatParamVo.getTaskId())) {
            //有任务的


            R<TaskResultDto> r = CoreHttpUtil.queryTask(nodeFormatParamVo.getTaskId(), StpUtil.getLoginIdAsString());


            TaskResultDto taskResultDto = r.getData();
            if (!r.isOk() || !taskResultDto.getCurrentTask()) {

                List<ProcessInstanceAssignUserRecord> list = processNodeRecordAssignUserService.lambdaQuery()
                        .eq(ProcessInstanceAssignUserRecord::getTaskId, nodeFormatParamVo.getTaskId())
                        .orderByDesc(ProcessInstanceAssignUserRecord::getEndTime)
                        .list();

                String data = list.get(0).getData();
                Map<String, Object> variableMap = JsonUtil.parseObject(data, new JsonUtil.TypeReference<Map<String, Object>>() {
                });
                if (variableMap == null) {
                    variableMap = new HashMap<>();
                }

                paramMap.putAll(variableMap);


            } else {
                //待办任务
                Map<String, Object> variableMap = taskResultDto.getVariableAll();
                variableMap.putAll(paramMap);
                paramMap.putAll(variableMap);


                String nodeId = taskResultDto.getNodeId();
                //判断是不是子流程的发起人任务
                Object subProcessStarterNode =
                        paramMap.get(ProcessInstanceConstant.VariableKey.SUB_PROCESS_STARTER_NODE);
                Object rejectStarterNode = paramMap.get(ProcessInstanceConstant.VariableKey.REJECT_TO_STARTER_NODE);
                disableSelectUser =
                        (!StrUtil.startWith(nodeId, ProcessInstanceConstant.VariableKey.START_NODE)) //不是发起人节点
                                ||
                                (!(Convert.toBool(subProcessStarterNode, false) && rejectStarterNode == null));//!

                List<String> list = selectUserNodeIdMap.get(nodeId);
                if (CollUtil.isEmpty(list) && StrUtil.startWith(nodeId, ProcessInstanceConstant.VariableKey.START_NODE)) {
                    list = selectUserNodeIdMap.get(ProcessInstanceConstant.VariableKey.START_NODE);
                }
                if (CollUtil.isNotEmpty(list)) {

                    disableSelectUser = list.isEmpty();
                    selectUserNodeIdList.addAll(list);
                }

            }


        } else if (StrUtil.isNotBlank(processInstanceId) && !StrUtil.equals(nodeFormatParamVo.getFrom(), "start")) {

            ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceId(processInstanceId);


            //任务里没有
            String formData = processInstanceRecord.getFormData();
            Map<String, Object> map = JsonUtil.parseObject(formData, new JsonUtil.TypeReference<Map<String, Object>>() {
            });
            for (Map.Entry<String, Object> entry : map.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();
                if (paramMap.get(key) == null) {
                    paramMap.put(key, value);
                }
            }
        } else {
            //发起节点

            List<String> list = selectUserNodeIdMap.get(ProcessInstanceConstant.VariableKey.START_NODE);
            if (CollUtil.isNotEmpty(list)) {
                disableSelectUser = list.isEmpty();
                selectUserNodeIdList.addAll(list);
            }

        }


        //查询所有的节点
        List<ProcessInstanceNodeRecordParamDto> processInstanceNodeRecordParamDtoList = new ArrayList<>();
        if (StrUtil.isNotBlank(processInstanceId) && !StrUtil.equals(nodeFormatParamVo.getFrom(), "start")) {
            List<ProcessInstanceNodeRecord> list = processNodeRecordService.lambdaQuery().eq(ProcessInstanceNodeRecord::getProcessInstanceId, processInstanceId).list();
            processInstanceNodeRecordParamDtoList.addAll(BeanUtil.copyToList(list, ProcessInstanceNodeRecordParamDto.class));
        }
        List<NodeShowVo> processNodeShowDtos = NodeFormatUtil.formatProcessNodeShow(nodeDto,
                StrUtil.equals(nodeFormatParamVo.getFrom(), "start") ? null : processInstanceId, paramMap,
                processInstanceNodeRecordParamDtoList, selectUserNodeIdList);

        NodeFormatResultVo nodeFormatResultVo = NodeFormatResultVo.builder()
                .processNodeShowDtoList(processNodeShowDtos)
                .selectUserNodeIdList(disableSelectUser ? new ArrayList<>() : selectUserNodeIdList)
                .disableSelectUser(disableSelectUser)
                .build();

        return R.success(nodeFormatResultVo);
    }

    /**
     * 查询头部显示数据
     *
     * @param nodeFormatParamVo
     * @return
     */
    @Override
    public R<TaskHeaderShowResultVO> queryHeaderShow(QueryFormListParamVo nodeFormatParamVo) {
        String taskId = nodeFormatParamVo.getTaskId();
        Long ccId = nodeFormatParamVo.getCcId();
        String processInstanceId = nodeFormatParamVo.getProcessInstanceId();

        if (ccId != null) {

            ProcessInstanceCopy processCopy = processCopyService.getById(ccId);
            processInstanceId = processCopy.getProcessInstanceId();

        } else if (StrUtil.isAllBlank(processInstanceId, taskId)) {
            //没有流程实例 没有任务


        }
        //没有流程实例id 但是任务id存在 去查询
        if (StrUtil.isBlank(processInstanceId) && StrUtil.isNotBlank(taskId)) {
            TaskResultDto taskResultDto = CoreHttpUtil.queryTask(taskId, null).getData();
            processInstanceId = taskResultDto.getProcessInstanceId();
        }


        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceId(processInstanceId);

        String starterUserId = processInstanceRecord.getUserId();
        UserDto starterUser = ApiStrategyFactory.getStrategy().getUser(starterUserId);


        TaskHeaderShowResultVO taskHeaderShowResultVO = new TaskHeaderShowResultVO();
        taskHeaderShowResultVO.setProcessInstanceId(processInstanceRecord.getProcessInstanceId());
        taskHeaderShowResultVO.setStarterName(starterUser.getName());
        taskHeaderShowResultVO.setStarterAvatarUrl(starterUser.getAvatarUrl());
        taskHeaderShowResultVO.setProcessName(processInstanceRecord.getName());
        taskHeaderShowResultVO.setStartTime(processInstanceRecord.getCreateTime());
        taskHeaderShowResultVO.setProcessInstanceResult(processInstanceRecord.getResult());
        taskHeaderShowResultVO.setProcessInstanceBizKey(processInstanceRecord.getProcessInstanceBizKey());
        taskHeaderShowResultVO.setProcessInstanceBizCode(processInstanceRecord.getProcessInstanceBizCode());


        return R.success(taskHeaderShowResultVO);
    }

    /**
     * 获取任务操作数据
     *
     * @param taskId
     * @return
     */
    @Override
    public R<TaskOperDataResultVO> queryTaskOperData(String taskId) {
        String userId = StpUtil.getLoginIdAsString();


        R<TaskResultDto> r = CoreHttpUtil.queryTask(taskId, userId);

        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }

        TaskResultDto taskResultDto = r.getData();
        Boolean currentTask = taskResultDto.getCurrentTask();
        if (!currentTask) {

            TaskOperDataResultVO taskOperDataResultVO = new TaskOperDataResultVO();
            taskOperDataResultVO.setProcessInstanceId(taskResultDto.getProcessInstanceId());

            taskOperDataResultVO.setTaskExist(false);


            return R.success(taskOperDataResultVO);

        }

        String flowId = taskResultDto.getFlowId();
        Process oaForms = processService.getByFlowId(flowId);
        if (oaForms == null) {
            return R.fail("流程不存在");
        }
        //当前节点数据
        String nodeId = taskResultDto.getNodeId();
        if (StrUtil.startWith(nodeId, ProcessInstanceConstant.VariableKey.START_NODE)) {
            nodeId = ProcessInstanceConstant.VariableKey.START_NODE;
        }
        String nodeDataJson =
                processNodeDataService.getNodeData(flowId, nodeId).getData();
        Node node = JsonUtil.parseObject(nodeDataJson, Node.class);
        List operList = node.getOperList();
        String process = oaForms.getProcess();

        TaskOperDataResultVO taskOperDataResultVO = new TaskOperDataResultVO();
        taskOperDataResultVO.setProcessInstanceId(taskResultDto.getProcessInstanceId());
        taskOperDataResultVO.setNodeId(nodeId);
        taskOperDataResultVO.setTaskExist(currentTask);
        taskOperDataResultVO.setFrontJoinTask(taskResultDto.getFrontJoinTask());
        taskOperDataResultVO.setOperList(operList);
        taskOperDataResultVO.setNode(node);
        taskOperDataResultVO.setProcess(JsonUtil.parseObject(process, Node.class));

        Boolean needSignature = node.getNeedSignature();

        taskOperDataResultVO.setNeedSignature(needSignature);

        return R.success(taskOperDataResultVO);
    }

    /**
     * 查询打印数据
     *
     * @param processInstanceId
     * @return
     */
    @Override
    public R<PrintDataResultVO> queryPrintData(String processInstanceId) {


        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceId(processInstanceId);

        String starterUserId = processInstanceRecord.getUserId();
        UserDto starterUser = ApiStrategyFactory.getStrategy().getUser(starterUserId);
        // List<String> deptIdList = starterUser.getDeptIdList();


        //处理部门
        List<DeptDto> deptList =
                ApiStrategyFactory.getStrategy().getDeptList(CollUtil.newArrayList(processInstanceRecord.getMainDeptId()));
        String deptName = deptList.stream().map(DeptDto::getName).collect(Collectors.joining(","));

        PrintDataResultVO printDataResultVO = new PrintDataResultVO();
        printDataResultVO.setProcessInstanceResult(processInstanceRecord.getResult());
        printDataResultVO.setProcessStatus(processInstanceRecord.getStatus());
        printDataResultVO.setProcessInstanceId(processInstanceRecord.getProcessInstanceId());
        printDataResultVO.setProcessInstanceBizKey(processInstanceRecord.getProcessInstanceBizKey());
        printDataResultVO.setProcessInstanceBizCode(processInstanceRecord.getProcessInstanceBizCode());
        printDataResultVO.setProcessStatusShow(ProcessInstanceRecordStatusEnum.get(processInstanceRecord.getStatus()).getName());
        printDataResultVO.setStarterName(starterUser.getName());
        printDataResultVO.setStarterDeptName(deptName);
        printDataResultVO.setProcessName(processInstanceRecord.getName());
        printDataResultVO.setStartTime(DateUtil.format(processInstanceRecord.getCreateTime(), "yyyy-MM-dd HH:mm"));


        //查询所有的变量
        Map<String, Object> paramMap = null;
        if (processInstanceRecord.getStatus().intValue() == ProcessInstanceRecordStatusEnum.JXZ.getCode()) {

            paramMap = CoreHttpUtil.queryExecutionVariables(processInstanceId).getData();

        } else {
            paramMap = JsonUtil.parseObject(processInstanceRecord.getFormData(),
                    new JsonUtil.TypeReference<Map<String, Object>>() {
                    });
        }

        //表单
        List formList = new ArrayList();
        String flowId = processInstanceRecord.getFlowId();
        Process process = processService.getByFlowId(flowId);
        String formItems = process.getFormItems();
        List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItems, FormItemVO.class);
        for (FormItemVO formItemVO : formItemVOList) {
            if (formItemVO.getPrintable() != null && !formItemVO.getPrintable()) {
                continue;
            }

            PrintDataResultVO.Form f = new PrintDataResultVO.Form();
            f.setFormName(formItemVO.getName());
            f.setFormType(formItemVO.getType());
            f.setFormValue(paramMap.get(formItemVO.getId()));


            //处理表单显示
            String printShow = FormStrategyFactory.getStrategy(formItemVO.getType()).printShow(formItemVO, paramMap.get(formItemVO.getId()));

            f.setFormValueShow(printShow);
            formList.add(f);
        }
        printDataResultVO.setFormList(formList);

        //流程审批节点
        List approveList = new ArrayList();

        List<ProcessInstanceOperRecord> processInstanceOperRecordList = processInstanceOperRecordService.lambdaQuery().eq(ProcessInstanceOperRecord::getProcessInstanceId,
                processInstanceId).list();


        for (ProcessInstanceOperRecord processInstanceOperRecord : processInstanceOperRecordList) {


            PrintDataResultVO.Approve approve = new PrintDataResultVO.Approve();
            approve.setNodeName(processInstanceOperRecord.getNodeName());
            approve.setDesc(processInstanceOperRecord.getOperDesc());
            approve.setOperType(processInstanceOperRecord.getOperType());


            approveList.add(approve);
        }
        printDataResultVO.setApproveList(approveList);

        printDataResultVO.setPrintTemplateEnable(false);
        //判断是否是自定义
        String settings = process.getSettings();
        FlowSettingDto flowSettingDto = JsonUtil.parseObject(settings, FlowSettingDto.class);
        FlowSettingDto.PrintTemplate printTemplate = flowSettingDto.getPrintTemplate();
        if (printTemplate != null) {
            Boolean enable = printTemplate.getEnable();
            if (enable) {
                printDataResultVO.setPrintTemplateEnable(true);
                printDataResultVO.setPrintTemplateContent(PrintUtil.fillContent(printTemplate.getContent(),
                        StpUtil.getLoginIdAsString(), processInstanceRecord, process, approveList));
            }
        }

        return R.success(printDataResultVO);
    }

    /**
     * 获取用户默认的所有签署合同的印章url
     *
     * @return
     */
    @Override
    public R getUserSignContractUrl(String taskId) {
        String userId = StpUtil.getLoginIdAsString();


        TaskResultDto taskResultDto = CoreHttpUtil.queryTask(taskId, userId).getData();

        String nodeId = taskResultDto.getNodeId();
        String flowId = taskResultDto.getFlowId();
        Node node = processNodeDataService.getNode(flowId, nodeId).getData();
        HttpSetting signatureFromRemoteSetting = node.getSignatureFromRemoteSetting();
        HashMap<String, Object> extraMap = new HashMap<>();
        extraMap.put("currentUserId", userId);
        String s = HttpUtil.flowExtenstionHttpRequest(signatureFromRemoteSetting, taskResultDto.getVariableAll(), flowId,
                taskResultDto.getProcessInstanceId(), null, null, extraMap, TenantUtil.get());

        Object object = JsonUtil.toObject(s);

        return R.success(object);
    }
}
