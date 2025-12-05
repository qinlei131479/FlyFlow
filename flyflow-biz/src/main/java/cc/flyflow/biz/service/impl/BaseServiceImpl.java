package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.constants.ProcessInstanceRecordStatusEnum;
import cc.flyflow.biz.entity.*;
import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.biz.service.*;
import cc.flyflow.biz.utils.*;
import cc.flyflow.biz.vo.*;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.inner.api.dto.node.*;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.constants.*;
import cc.flyflow.outer.api.dto.*;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.form.SelectValue;
import cc.flyflow.outer.api.dto.form.UploadValue;
import cc.flyflow.outer.api.dto.node.SelectUserNodeConfigDto;
import cc.flyflow.outer.api.dto.third.DeptDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.dto.third.VotePageResultDto;
import cc.flyflow.outer.api.dto.vote.VoteResultParamDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.resource.ClassPathResource;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.TASK_TYPE;

@Component
@Slf4j
public class BaseServiceImpl implements IBaseService {

    @Resource
    private IProcessInstanceCopyService processCopyService;
    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;

    @Resource
    private IProcessInstanceAssignUserExceptionService processInstanceAssignUserExceptionService;

    @Resource
    private IParamDataService paramDataService;

    @Resource
    private IProcessService processService;
    @Resource
    private IProcessInstanceNodeRecordService processNodeRecordService;
    @Resource
    private IProcessInstanceAssignUserRecordService processNodeRecordAssignUserService;
    @Resource
    private IProcessInstanceOperRecordService processInstanceOperRecordService;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private IProcessInstanceCopyService processInstanceCopyService;


    /**
     * 修改前端版本号
     *
     * @param webVersionVO
     * @return
     */
    @Override
    public R<Object> setWebVersion(WebVersionVO webVersionVO) {

        String versionNo = webVersionVO.getVersionNo();
        if (CharSequenceUtil.isBlank(versionNo)) {
            return R.fail("请设置版本号");
        }
        stringRedisTemplate.opsForValue().set(FlyFlowConstant.RedisKeyClass.VERSION_REDIS_KEY, versionNo);

        return R.success();
    }

    /**
     * 获取当前系统前端版本号
     *
     * @return
     */
    @Override
    public R<Object> getWebVersion() {
        String version = stringRedisTemplate.opsForValue().get(FlyFlowConstant.RedisKeyClass.VERSION_REDIS_KEY);

        return R.success(version);
    }

    /**
     * 首页数据
     *
     * @return
     */
    @Override
    public R<IndexPageStatistics> index() {

        String userId = cc.flyflow.inner.api.utils.UserUtil.getCurrentUserId();

        String tenantId = TenantUtil.get();


        Long coypNum = processCopyService

                .count(QueryWrapper.create().eq(ProcessInstanceCopy::getUserId, userId)
                        .eq(ProcessInstanceCopy::getTenantId, tenantId));

        Long startendNum = processInstanceRecordService

                .count(QueryWrapper.create().eq(ProcessInstanceRecord::getUserId, userId)
                        .eq(ProcessInstanceRecord::getTenantId, tenantId));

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
    public R<Object> areaList() {

        ClassPathResource classPathResource = new ClassPathResource("area.json");
        String json = FileUtil.readUtf8String(classPathResource.getFile());

        return R.success(JsonUtil.parseArrayOfMap(json));
    }

    /**
     * 同步数据
     *
     * @return
     */
    @Override
    public R<Object> loadRemoteData() {
        ApiStrategyFactory.getStrategy().loadRemoteData();
        return R.success();
    }

    /**
     * 加载所有部门数据
     *
     * @return
     */
    @Override
    public R<Object> loadRemoteDept() {
        ApiStrategyFactory.getStrategy().loadRemoteDept();
        return R.success();
    }

    /**
     * 同步所有用户数据
     *
     * @return
     */
    @Override
    public R<Object> loadRemoteUser(String phone) {
        return ApiStrategyFactory.getStrategy().loadRemoteUser(phone);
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
        if (CharSequenceUtil.equals(nodeFormatParamVo.getFrom(), "start")) {
            //发起人节点 没有流程实例id
            processInstanceId = null;
        }

        String taskId = nodeFormatParamVo.getTaskId();
        String ccId = nodeFormatParamVo.getCcId();

        String processTenantId = null;
        if (CharSequenceUtil.isNotBlank(taskId)) {
            R<String> processTenantIdR = paramDataService.getParamValue(FlyFlowConstant.VariableKey.TASK_PROCESS_TENANT_ID, taskId, null);
            processTenantId = processTenantIdR.getData();
        }

        if (CharSequenceUtil.isAllBlank(flowId, processInstanceId)) {

            if (CharSequenceUtil.isNotBlank(taskId)) {
                TaskResultDto taskResultDto = CoreHttpUtil.queryTask(taskId, null, processTenantId).getData();
                flowId = taskResultDto.getFlowId();
                processInstanceId = taskResultDto.getProcessInstanceId();
                processTenantId = taskResultDto.getProcessTenantId();
            } else if (CharSequenceUtil.isNotBlank(ccId)) {
                ProcessInstanceCopy copy = processCopyService.getById(ccId);

                flowId = copy.getFlowId();
                processInstanceId = copy.getProcessInstanceId();

                processTenantId = copy.getTenantId();

            }

        }
        if (CharSequenceUtil.isBlank(flowId) && CharSequenceUtil.isNotBlank(processInstanceId)) {
            ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceIdWithoutLargeData(processInstanceId, processTenantId);
            flowId = processInstanceRecord.getFlowId();

            processInstanceId = processInstanceRecord.getProcessInstanceId();

            processTenantId = processInstanceRecord.getTenantId();


        }
        if (CharSequenceUtil.isAllBlank(flowId, processInstanceId)) {
            return R.success(new NodeFormatResultVo());
        }

        //处理参数
        Map<String, Object> paramMap = nodeFormatParamVo.getParamMap();
        if (paramMap == null) {
            paramMap = new HashMap<>();
        }
        //判断是否是发起的节点 要设置默认发起人
        if (CharSequenceUtil.isBlank(processInstanceId)) {
            String userId = cc.flyflow.inner.api.utils.UserUtil.getCurrentUserId();
            UserDto user = ApiStrategyFactory.getStrategy().getUser(userId, TenantUtil.get());

            NodeUser rootUser = NodeUser.builder().id(userId).name(user.getName()).type(NodeUserTypeEnum.USER.getValue()).build();
            paramMap.put(FlyFlowConstant.VariableKey.STARTER_USER, CollUtil.newArrayList(rootUser));
        }

//        String process = null;
        Node nodeDto =null;
        if (CharSequenceUtil.isNotBlank(processInstanceId)) {

            //设置变量
            Map<String, Object> map = CoreHttpUtil.queryProcessInstanceVariables(processInstanceId).getData();
            paramMap.putAll(map);


            ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceId(processInstanceId, processTenantId);

            processTenantId = processInstanceRecord.getTenantId();

            flowId = processInstanceRecord.getFlowId();
            nodeDto = processInstanceRecord.getContent();

            //流程发起了 设置主部门id
            if (CharSequenceUtil.isNotBlank(processInstanceRecord.getMainDeptId())) {
                paramMap.put(FlyFlowConstant.VariableKey.START_USER_MAIN_DEPTID_KEY,
                        processInstanceRecord.getMainDeptId());
            }


        }
        if (nodeDto==null) {
            Process oaForms = processService.getByFlowId(flowId, processTenantId);
            nodeDto = oaForms.getContent();
            processTenantId = oaForms.getTenantId();


        }
//        Node nodeDto = JsonUtil.parseObject(process, Node.class);

        //要指定人员的
        Map<String, List<SelectUserNodeConfigDto>> selectUserNodeConfig = BizNodeUtil.selectUserNodeId(nodeDto);
        List<SelectUserNodeConfigDto> selectUserNodeIdList = new ArrayList<>();

        //禁止指定审批人
        boolean disableSelectUser = true;


        String currentUserId = cc.flyflow.inner.api.utils.UserUtil.getCurrentUserId();
        String currentMainNodeIdOfTask = null;
        String currentNodeIdOfTask = null;
        String currentNodeUniqueIdOfTask = null;
        String currentMainNodeUniqueIdOfTask = null;
        if (CharSequenceUtil.isNotBlank(nodeFormatParamVo.getTaskId())) {
            //有任务的
            R<TaskResultDto> r = CoreHttpUtil.queryTask(nodeFormatParamVo.getTaskId(), currentUserId, processTenantId);


            TaskResultDto taskResultDto = r.getData();
            if (r.isOk() && taskResultDto.getCurrentTask().booleanValue()) {
                //待办任务
                currentMainNodeIdOfTask = taskResultDto.getMainNodeId();
                currentNodeUniqueIdOfTask = taskResultDto.getNodeUniqueId();
                currentNodeIdOfTask = taskResultDto.getNodeId();
                currentMainNodeUniqueIdOfTask = taskResultDto.getMainNodeUniqueId();
                //判断是不是子流程的发起人任务
                Object subProcessStarterNode =
                        paramMap.get(FlyFlowConstant.VariableKey.SUB_PROCESS_STARTER_NODE);
                Object rejectStarterNode = paramMap.get(FlyFlowConstant.VariableKey.REJECT_TO_STARTER_NODE);
                disableSelectUser =
                        //不是发起人节点
                        (!CharSequenceUtil.startWith(currentMainNodeIdOfTask, FlyFlowConstant.VariableKey.START_NODE))
                                ||
                                (!(Convert.toBool(subProcessStarterNode, false) && rejectStarterNode == null));

                List<SelectUserNodeConfigDto> list = selectUserNodeConfig.get(currentMainNodeIdOfTask);
                if (CollUtil.isEmpty(list) && CharSequenceUtil.startWith(currentMainNodeIdOfTask, FlyFlowConstant.VariableKey.START_NODE)) {
                    list = selectUserNodeConfig.get(FlyFlowConstant.VariableKey.START_NODE);
                }
                if (CollUtil.isNotEmpty(list)) {

                    disableSelectUser = list.isEmpty();
                    selectUserNodeIdList.addAll(list);
                }

            }


        } else if (CharSequenceUtil.isBlank(processInstanceId) || CharSequenceUtil.equals(nodeFormatParamVo.getFrom(), "start")) {
            //发起节点

            List<SelectUserNodeConfigDto> list = selectUserNodeConfig.get(FlyFlowConstant.VariableKey.START_NODE);
            if (CollUtil.isNotEmpty(list)) {
                disableSelectUser = list.isEmpty();
                selectUserNodeIdList.addAll(list);
            }

        }


        //查询所有的节点
        List<ProcessInstanceNodeRecordParamDto> processInstanceNodeRecordParamDtoList = new ArrayList<>();
        if (CharSequenceUtil.isNotBlank(processInstanceId) && !CharSequenceUtil.equals(nodeFormatParamVo.getFrom(), "start")) {

            final String processInstanceIdFinal = processInstanceId;
            final String processTenantIdFinal = processTenantId;

            List<ProcessInstanceNodeRecord> list = TenantManager.withoutTenantCondition(() -> processNodeRecordService.list(QueryWrapper.create()
                    .eq(ProcessInstanceNodeRecord::getTenantId, processTenantIdFinal)
                    .eq(ProcessInstanceNodeRecord::getProcessInstanceId, processInstanceIdFinal)
            ));

            processInstanceNodeRecordParamDtoList.addAll(BeanUtil.copyToList(list, ProcessInstanceNodeRecordParamDto.class));
        }


        if (CharSequenceUtil.isNotBlank(processInstanceId)) {
            final String processInstanceidFinal = processInstanceId;


            TenantManager.withoutTenantCondition(() -> {
                //查询操作记录

                List<ProcessInstanceOperRecord> processInstanceOperRecordList = processInstanceOperRecordService

                        .list(QueryWrapper.create()
                                .eq(ProcessInstanceOperRecord::getProcessInstanceId,
                                        processInstanceidFinal)
                        );
                List<ProcessInstanceOperRecord> notBlankList = processInstanceOperRecordList.stream()
                        .filter(w -> CharSequenceUtil.isNotBlank(w.getTaskId())).toList();
                Map<String, List<SimpleApproveDescDto>> operRecordMap=new HashMap<>();
                for (ProcessInstanceOperRecord processInstanceOperRecord : notBlankList) {
                    List<SimpleApproveDescDto> simpleApproveDescDtos = operRecordMap.get(processInstanceOperRecord.getTaskId());
                    if (simpleApproveDescDtos == null) {
                        simpleApproveDescDtos=new ArrayList<>();
                    }
                    SimpleApproveDescDto approveDescDto=new SimpleApproveDescDto();
                    approveDescDto.setDate(processInstanceOperRecord.getCreateTime());
                    approveDescDto.setMessage(JsonUtil.toJSONString(Dict.create().set("title",processInstanceOperRecord.getTitle()).set("content",processInstanceOperRecord.getComment())));
                    approveDescDto.setUserId(processInstanceOperRecord.getUserId());
                    approveDescDto.setTenantId(processInstanceOperRecord.getTenantId());
                    approveDescDto.setType(processInstanceOperRecord.getOperType());
                    approveDescDto.setSys(false);
                    approveDescDto.setApproveFileList(JsonUtil.parseArray(processInstanceOperRecord.getFileList(), UploadValue.class));
                    approveDescDto.setSignUrlList(CharSequenceUtil.isNotBlank(processInstanceOperRecord.getSignUrl())?CollUtil.newArrayList(processInstanceOperRecord.getSignUrl()):new ArrayList<>());

                    approveDescDto.setContractUrlList(CharSequenceUtil.isBlank(processInstanceOperRecord.getContractUrl())?new ArrayList<>():CollUtil.newArrayList(processInstanceOperRecord.getContractUrl()));
                    approveDescDto.setApproveImageList(JsonUtil.parseArray(processInstanceOperRecord.getImageList(), UploadValue.class));

                    simpleApproveDescDtos.add(approveDescDto);

                    operRecordMap.put(processInstanceOperRecord.getTaskId(), simpleApproveDescDtos);

                }
                ThreadLocalBizUtil.putProcessInstanceApproveDesc(operRecordMap);



                //查询数据 存入线程 下次不查询数据库了

                List<ProcessInstanceNodeRecord> list = processNodeRecordService

                        .list(QueryWrapper.create().eq(ProcessInstanceNodeRecord::getProcessInstanceId, processInstanceidFinal)
                                .orderBy(ProcessInstanceNodeRecord::getCreateTime, false));


                ThreadLocalBizUtil.putProcessInstanceNodeRecordList(list);
                List<ProcessInstanceAssignUserRecord> processInstanceAssignUserRecordList = processNodeRecordAssignUserService


                        .list(QueryWrapper.create().eq(ProcessInstanceAssignUserRecord::getProcessInstanceId, processInstanceidFinal)
                                .orderBy(ProcessInstanceAssignUserRecord::getCreateTime, true));
                ThreadLocalBizUtil.putProcessInstanceAssignUserRecordList(processInstanceAssignUserRecordList);

                ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceId(processInstanceidFinal);
                ThreadLocalBizUtil.putProcessInstanceRecord(processInstanceRecord);


                List<ProcessInstanceAssignUserExceptionRecord> processInstanceAssignUserExceptionRecords = processInstanceAssignUserExceptionService.queryChain()
                        .eq(ProcessInstanceAssignUserExceptionRecord::getProcessInstanceId, processInstanceidFinal)
                        .orderBy(ProcessInstanceAssignUserExceptionRecord::getCreateTime, true).list();
                ThreadLocalBizUtil.putProcessInstanceAssignUserExceptionRecordList(processInstanceAssignUserExceptionRecords);

            });


        }

        List<String> matchNodeIdList = new ArrayList<>();

        //开始构建节点显示
        List<NodeShowVo> processNodeShowDtos = NodeFormatUtil.formatProcessNodeShow(nodeDto,
                CharSequenceUtil.equals(nodeFormatParamVo.getFrom(), "start") ? null : processInstanceId, paramMap,
                processInstanceNodeRecordParamDtoList, selectUserNodeIdList.stream().map(SelectUserNodeConfigDto::getNodeId).collect(Collectors.toList()), flowId,
                TenantUtil.get(), processTenantId, taskId, currentMainNodeIdOfTask, currentNodeUniqueIdOfTask, currentNodeIdOfTask, currentMainNodeUniqueIdOfTask);

        //开始标记当前用户任务分支
        if (CharSequenceUtil.isNotBlank(nodeFormatParamVo.getTaskId())) {
            //根据任务找到执行节点id
            List<ProcessInstanceAssignUserRecord> processInstanceAssignUserRecordList = processNodeRecordAssignUserService

                    .list(QueryWrapper.create().eq(ProcessInstanceAssignUserRecord::getTaskId,
                            nodeFormatParamVo.getTaskId()));
            if (CollUtil.isNotEmpty(processInstanceAssignUserRecordList)) {
                ProcessInstanceAssignUserRecord processInstanceAssignUserRecord = processInstanceAssignUserRecordList.get(0);
                //根据节点执行id去标记节点是否默认的分支
                Set<String> currentMatchBranchMainNodeUniqueIdList = new LinkedHashSet<>();
                NodeFormatUtil.markIsCurrentBranchOfBeforeByTaskNodeExecutionId(processNodeShowDtos, processInstanceAssignUserRecord.getMainNodeUniqueId(),
                        currentMatchBranchMainNodeUniqueIdList);
                NodeFormatUtil.markIsCurrentBranchOfAfterByTaskNodeExecutionId(processNodeShowDtos, flowId, paramMap,
                        TenantUtil.get(), currentMatchBranchMainNodeUniqueIdList);
            } else {
                NodeFormatUtil.markIsCurrentBranch(processNodeShowDtos, null, TenantUtil.get(), false, null, flowId, paramMap,
                        false);
            }
            BizNodeUtil.findCurrentMatchNodeId(nodeDto, matchNodeIdList, true, TenantUtil.get(),
                    paramMap);

        } else if ((CharSequenceUtil.isBlank(processInstanceId) || CharSequenceUtil.equals(nodeFormatParamVo.getFrom(), "start")) && CharSequenceUtil.isBlank(ccId)) {
            //存入发起人
            UserDto user = ApiStrategyFactory.getStrategy().getUser(currentUserId, TenantUtil.get());
            NodeUser rootUser = NodeUser.builder().id(currentUserId).name(user.getName()).type(NodeUserTypeEnum.USER.getValue()).build();
            paramMap.put(FlyFlowConstant.VariableKey.STARTER_USER, CollUtil.newArrayList(rootUser));
            NodeFormatUtil.markIsCurrentBranch(processNodeShowDtos, null, TenantUtil.get(), false, null, flowId, paramMap,
                    false);
            BizNodeUtil.findCurrentMatchNodeId(nodeDto, matchNodeIdList, true, TenantUtil.get(),
                    paramMap);
        } else {
            NodeFormatUtil.markIsCurrentBranch(processNodeShowDtos, null, TenantUtil.get(), false, null, flowId, paramMap,
                    false);
            BizNodeUtil.findCurrentMatchNodeId(nodeDto, matchNodeIdList, true, TenantUtil.get(),
                    paramMap);
        }

        //判断最后一个是否是结束节点 如果不是 加上
        NodeShowVo finalEndNode = processNodeShowDtos.get(processNodeShowDtos.size() - 1);
        if (!finalEndNode.getType().equals(NodeTypeEnum.END.getValue())) {
            NodeShowVo endNode = new NodeShowVo();
            endNode.setType(NodeTypeEnum.END.getValue());
            endNode.setId(FlyFlowConstant.VariableKey.END_NODE_ID);
            endNode.setName(NodeTypeEnum.END.getLabel());
            processNodeShowDtos.add(endNode);
        }

        NodeFormatResultVo nodeFormatResultVo = NodeFormatResultVo.builder()
                .processNodeShowDtoList(processNodeShowDtos)
                .currentMatchBranchNodeIdList(matchNodeIdList)
                .selectUserNodeIdList(disableSelectUser ? new ArrayList<>() :
                        selectUserNodeIdList.stream().map(SelectUserNodeConfigDto::getNodeId).collect(Collectors.toList()))
                .selectUserNodeConfigList(disableSelectUser ? new ArrayList<>() : selectUserNodeIdList)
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
        String ccId = nodeFormatParamVo.getCcId();
        String processInstanceId = nodeFormatParamVo.getProcessInstanceId();

        if (CharSequenceUtil.isNotBlank(ccId)) {


            ProcessInstanceCopy processCopy = processCopyService.getById(ccId);
            processInstanceId = processCopy.getProcessInstanceId();

        } else if (CharSequenceUtil.isAllBlank(processInstanceId, taskId)) {
            //没有流程实例 没有任务


        }
        //没有流程实例id 但是任务id存在 去查询
        if (CharSequenceUtil.isBlank(processInstanceId) && CharSequenceUtil.isNotBlank(taskId)) {
            TaskResultDto taskResultDto = CoreHttpUtil.queryTask(taskId, null, null).getData();
            processInstanceId = taskResultDto.getProcessInstanceId();
        }


        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceIdWithoutLargeData(processInstanceId, null);
        if (processInstanceRecord == null) {
            return R.fail("流程实例不存在");
        }
        String flowId = processInstanceRecord.getFlowId();
        Process process = processService.getByFlowId(flowId, processInstanceRecord.getTenantId());

        String starterUserId = processInstanceRecord.getUserId();
        UserDto starterUser = ApiStrategyFactory.getStrategy().getUser(starterUserId, processInstanceRecord.getTenantId());


        TaskHeaderShowResultVO taskHeaderShowResultVO = new TaskHeaderShowResultVO();
        taskHeaderShowResultVO.setProcessInstanceId(processInstanceRecord.getProcessInstanceId());
        taskHeaderShowResultVO.setStarterName(starterUser.getName());
        taskHeaderShowResultVO.setStarterAvatarUrl(starterUser.getAvatarUrl());
        taskHeaderShowResultVO.setLogoUrl(process.getLogo());
        taskHeaderShowResultVO.setProcessName(processInstanceRecord.getName());
        taskHeaderShowResultVO.setStartTime(processInstanceRecord.getCreateTime());
        taskHeaderShowResultVO.setProcessInstanceResult(processInstanceRecord.getResult());
        taskHeaderShowResultVO.setProcessInstanceStatus(processInstanceRecord.getStatus());
        taskHeaderShowResultVO.setProcessInstanceBizKey(processInstanceRecord.getProcessInstanceBizKey());
        taskHeaderShowResultVO.setProcessInstanceBizCode(processInstanceRecord.getProcessInstanceBizCode());

        String mainDeptId = processInstanceRecord.getMainDeptId();

        List<DeptDto> deptDtoList = ApiStrategyFactory.getStrategy().loadParentDept(mainDeptId, processInstanceRecord.getTenantId());


        taskHeaderShowResultVO.setStartUserDeptNameShow(CollUtil.reverseNew(deptDtoList).stream().map(DeptDto::getName).collect(Collectors.joining(" / ")));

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
        String userId = cc.flyflow.inner.api.utils.UserUtil.getCurrentUserId();

        //根据任务查询流程实例的租户id
        R<String> processTenantIdR = paramDataService.getParamValue(FlyFlowConstant.VariableKey.TASK_PROCESS_TENANT_ID, taskId, null);

        R<TaskResultDto> r = CoreHttpUtil.queryTask(taskId, userId, processTenantIdR.getData());

        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }

        TaskResultDto taskResultDto = r.getData();
        Boolean currentTask = taskResultDto.getCurrentTask();
        if (!currentTask.booleanValue()) {

            TaskOperDataResultVO taskOperDataResultVO = new TaskOperDataResultVO();
            taskOperDataResultVO.setProcessInstanceId(taskResultDto.getProcessInstanceId());

            taskOperDataResultVO.setTaskExist(false);


            return R.success(taskOperDataResultVO);

        }

        String flowId = taskResultDto.getFlowId();
        Process oaForms = processService.getByFlowId(flowId, taskResultDto.getProcessTenantId());
        if (oaForms == null) {
            return R.fail("流程不存在");
        }
        //当前节点数据
        String mainNodeId = taskResultDto.getMainNodeId();
        if (CharSequenceUtil.startWith(mainNodeId, FlyFlowConstant.VariableKey.START_NODE)) {
            mainNodeId = FlyFlowConstant.VariableKey.START_NODE;
        }
        String nodeDataJson =
                paramDataService.getParamValue(flowId, mainNodeId, taskResultDto.getProcessTenantId()).getData();
        Node node = JsonUtil.parseObject(nodeDataJson, Node.class);



        TaskOperDataResultVO taskOperDataResultVO = new TaskOperDataResultVO();
        taskOperDataResultVO.setProcessInstanceId(taskResultDto.getProcessInstanceId());
        taskOperDataResultVO.setNodeId(mainNodeId);
        taskOperDataResultVO.setTaskExist(currentTask);
        taskOperDataResultVO.setFrontJoinTask(taskResultDto.getFrontJoinTask());

        if (node instanceof ApproveNode approveNode) {
            List<Object> operList = approveNode.getOperList();
            taskOperDataResultVO.setOperList(operList);


        }

        if (node instanceof RootNode rootNode) {
            List<Object> operList = rootNode.getOperList();
            taskOperDataResultVO.setOperList(operList);
        }

        if (node instanceof GroupApproveNode groupApproveNode) {
            List<Object> operList = groupApproveNode.getOperList();
            taskOperDataResultVO.setOperList(operList);
        }

        taskOperDataResultVO.setNode(node);
        taskOperDataResultVO.setContent(oaForms.getContent());


        if (node instanceof ApproveNode approveNode) {
            Boolean needSignature = approveNode.getNeedSignature();
            Boolean needApproveDesc = approveNode.getNeedApproveDesc();
            taskOperDataResultVO.setNeedSignature(needSignature);
            taskOperDataResultVO.setNeedApproveDesc(needApproveDesc);
        }

        if (node instanceof GroupApproveNode approveNode) {
            Boolean needSignature = approveNode.getNeedSignature();
            Boolean needApproveDesc = approveNode.getNeedApproveDesc();
            taskOperDataResultVO.setNeedSignature(needSignature);
            taskOperDataResultVO.setNeedApproveDesc(needApproveDesc);
        }


        return R.success(taskOperDataResultVO);
    }

    /**
     * 查询打印数据
     *
     * @param processInstanceId
     * @param ccId
     * @return
     */
    @Override
    public R<PrintDataResultVO> queryPrintData(String processInstanceId, String ccId) {

        if (CharSequenceUtil.isNotBlank(ccId) && CharSequenceUtil.isBlank(processInstanceId)) {
            ProcessInstanceCopy processInstanceCopy = processInstanceCopyService.getById(ccId);
            processInstanceId = processInstanceCopy.getProcessInstanceId();
        }

        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceIdWithoutLargeData(processInstanceId);
        if (processInstanceRecord == null) {
            return R.fail("流程不存在");
        }

        String starterUserId = processInstanceRecord.getUserId();
        UserDto starterUser = ApiStrategyFactory.getStrategy().getUser(starterUserId, null);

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
        printDataResultVO.setProcessStatusShow(IBaseEnum.getLabelByValue(processInstanceRecord.getStatus(),
                ProcessInstanceRecordStatusEnum.class));
        printDataResultVO.setStarterName(starterUser.getName());
        printDataResultVO.setStarterDeptName(deptName);
        printDataResultVO.setProcessName(processInstanceRecord.getName());
        printDataResultVO.setStartTime(DateUtil.format(processInstanceRecord.getCreateTime(), "yyyy-MM-dd HH:mm"));


        //查询所有的变量
        Map<String, Object> paramMap = CoreHttpUtil.queryProcessInstanceVariables(processInstanceId).getData();

        IFormService formService = SpringUtil.getBean(IFormService.class);
        QueryFormListParamVo queryFormListParamVo = new QueryFormListParamVo();
        queryFormListParamVo.setProcessInstanceId(processInstanceId);
        List<FormItemVO> formItemVOList = formService.getFormList(queryFormListParamVo).getData();


        //表单
        List<PrintDataResultVO.Form> formList = new ArrayList<>();
        String flowId = processInstanceRecord.getFlowId();
        Process process = processService.getByFlowId(flowId);

        for (FormItemVO formItemVO : formItemVOList) {
            if (formItemVO.getPrintable() != null && !formItemVO.getPrintable()) {
                continue;
            }

            PrintDataResultVO.Form f = new PrintDataResultVO.Form();
            f.setFormName(formItemVO.getName());
            f.setFormType(formItemVO.getType());
            f.setFormValue(paramMap.get(formItemVO.getId()));

            f.setFormItemVO(formItemVO);

            //处理表单显示
            String printShow = FormStrategyFactory.getStrategy(formItemVO.getType()).printShow(formItemVO, paramMap.get(formItemVO.getId()));

            f.setFormValueShow(Convert.toStr(printShow, ""));
            formList.add(f);
        }
        printDataResultVO.setFormList(formList);
        printDataResultVO.setFormItemVOList(formItemVOList);

        //流程审批节点
        List<PrintDataResultVO.Approve> approveList = new ArrayList<>();

        List<ProcessInstanceOperRecord> processInstanceOperRecordList = processInstanceOperRecordService

                .list(QueryWrapper.create().eq(ProcessInstanceOperRecord::getProcessInstanceId,
                                processInstanceId)
                        .orderBy(ProcessInstanceOperRecord::getCreateTime, true));


        for (ProcessInstanceOperRecord processInstanceOperRecord : processInstanceOperRecordList) {


            PrintDataResultVO.Approve approve = new PrintDataResultVO.Approve();
            approve.setNodeName(processInstanceOperRecord.getNodeName());
            approve.setDesc(processInstanceOperRecord.getOperDesc());
            approve.setComment(processInstanceOperRecord.getComment());
            approve.setOperType(processInstanceOperRecord.getOperType());
            approve.setSignUrl(processInstanceOperRecord.getSignUrl());
            approve.setMainNodeId(processInstanceOperRecord.getMainNodeId());


            approveList.add(approve);
        }
        printDataResultVO.setApproveList(approveList);

        printDataResultVO.setPrintTemplateEnable(false);
        //判断是否是自定义
        FlowSettingDto flowSettingDto = process.getSettings();

        FlowSettingDto.PrintTemplate printTemplate = flowSettingDto.getPrintTemplate();
        if (printTemplate != null) {
            Boolean enable = printTemplate.getEnable();
            if (enable.booleanValue()) {
                printDataResultVO.setPrintTemplateEnable(true);
                printDataResultVO.setPrintTemplateContent(PrintUtil.fillContent(printTemplate.getContent(),
                        cc.flyflow.inner.api.utils.UserUtil.getCurrentUserId(), processInstanceRecord, process, approveList));
            }
        }

        return R.success(printDataResultVO);
    }


    /**
     * 查询投票结果信息
     *
     * @param taskParamDto
     * @return
     */
    @Override
    public R<Object> queryVoteResult(VoteResultParamDto taskParamDto) {

        if(CharSequenceUtil.isBlank(taskParamDto.getMainNodeUniqueId())){
            return R.fail("流程节点唯一ID不能为空");
        }

        String processInstanceId = taskParamDto.getProcessInstanceId();

        com.mybatisflex.core.paginate.Page<ProcessInstanceAssignUserRecord> pageFlex =
                processNodeRecordAssignUserService.page(new com.mybatisflex.core.paginate.Page<>(taskParamDto.getPageNum(),
                        taskParamDto.getPageSize()), QueryWrapper.create()
                        .eq(ProcessInstanceAssignUserRecord::getProcessInstanceId, processInstanceId)
                        .eq(ProcessInstanceAssignUserRecord::getMainNodeUniqueId, taskParamDto.getMainNodeUniqueId())
                        .orderBy(ProcessInstanceAssignUserRecord::getEndTime, false));


        List<ProcessInstanceAssignUserRecord> records = pageFlex.getRecords();

        ProcessInstanceRecord byProcessInstanceId = processInstanceRecordService.getByProcessInstanceIdWithoutLargeData(processInstanceId);
        String mainNodeId = taskParamDto.getMainNodeId();
        VoteNode voteNode = (VoteNode) paramDataService.getNode(byProcessInstanceId.getFlowId(), mainNodeId).getData();

        List<FormItemVO> formList = voteNode.getFormList();


        VotePageResultDto<Map<String, Object>> votePageResultDto = new VotePageResultDto<>();
        votePageResultDto.setTotal(pageFlex.getTotalRow());

        //表头
        List<Map<String, Object>> tableHeaderList = new ArrayList<>();
        for (FormItemVO formItemVO : formList) {
            Map<String, Object> map = new HashMap<>();
            map.put("key", formItemVO.getId());
            map.put("title", formItemVO.getName());
            tableHeaderList.add(map);
        }

        List<Map<String, Object>> dataList = new ArrayList<>();

        for (ProcessInstanceAssignUserRecord processInstanceAssignUserRecord : records) {

            Map<String, Object> map = new HashMap<>();


            String userId = processInstanceAssignUserRecord.getUserId();
            UserDto userDto = ApiStrategyFactory.getStrategy().getUser(userId, TenantUtil.get());
            map.put("userName", userDto.getName());
            map.put("userId", userId);
            map.put("endTime", processInstanceAssignUserRecord.getEndTime());
            map.put("voteStatus", "processing");
            map.put("status", processInstanceAssignUserRecord.getStatus());

            String localData = processInstanceAssignUserRecord.getLocalData();
            if (CharSequenceUtil.isNotBlank(localData)) {
                //表单数据
                Map<Object, Object> localDataMap = JsonUtil.parseObject(localData);
                String taskType = MapUtil.getStr(localDataMap, TASK_TYPE);
                if (CharSequenceUtil.equals(taskType, TaskTypeEnum.ABSTAIN_VOTE.getValue())) {
                    map.put("voteStatus", "abstain");

                }
                if (CharSequenceUtil.equals(taskType, TaskTypeEnum.VOTE.getValue())) {
                    map.put("voteStatus", "completed");


                }
                //表单数据
                Map<String, Object> voteValueMap = MapUtil.get(localDataMap, FlyFlowConstant.VariableKey.VOTE_TASK_VARIABLES,
                        new TypeReference<Map<String, Object>>() {
                        });

                if (voteValueMap != null) {


                    for (FormItemVO formItemVO : formList) {
                        Object o = voteValueMap.get(formItemVO.getId());
                        String processInstanceExcelShow = FormStrategyFactory.getStrategy(formItemVO.getType()).getProcessInstanceExcelShow(JsonUtil.toJSONString(o));
                        map.put(formItemVO.getId(), processInstanceExcelShow);
                    }

                }
            }

            dataList.add(map);

        }


        votePageResultDto.setRecords(dataList);
        votePageResultDto.setTableHeaderList(tableHeaderList);
        return R.success(votePageResultDto);
    }

    /**
     * 查询投票的选项的统计数据
     *
     * @param taskParamDto
     * @return
     */
    @Override
    public R<Object> queryVoteSelectResult(VoteResultParamDto taskParamDto) {

        String processInstanceId = taskParamDto.getProcessInstanceId();

        List<ProcessInstanceAssignUserRecord> processInstanceAssignUserRecordList = processNodeRecordAssignUserService

                .list(QueryWrapper.create().eq(ProcessInstanceAssignUserRecord::getProcessInstanceId, processInstanceId)
                        .eq(ProcessInstanceAssignUserRecord::getMainNodeUniqueId, taskParamDto.getMainNodeUniqueId()));


        ProcessInstanceRecord byProcessInstanceId = processInstanceRecordService.getByProcessInstanceIdWithoutLargeData(processInstanceId);
        String mainNodeId = taskParamDto.getMainNodeId();
        VoteNode voteNode = (VoteNode) paramDataService.getNode(byProcessInstanceId.getFlowId(), mainNodeId).getData();

        List<FormItemVO> formList = voteNode.getFormList();

        //单选多选的数据汇总
        Map<String, Map<String, Integer>> numMap = new HashMap<>();

        //
        for (ProcessInstanceAssignUserRecord processInstanceAssignUserRecord : processInstanceAssignUserRecordList) {

            String localData = processInstanceAssignUserRecord.getLocalData();
            if (CharSequenceUtil.isBlank(localData)) {
                continue;
            }
            Map<Object, Object> localDataMap = JsonUtil.parseObject(localData);

            //表单数据
            Map<String, Object> voteValueMap = MapUtil.get(localDataMap, FlyFlowConstant.VariableKey.VOTE_TASK_VARIABLES,
                    new TypeReference<Map<String, Object>>() {
                    });

            if (voteValueMap != null) {

                for (FormItemVO formItemVO : formList) {
                    Object o = voteValueMap.get(formItemVO.getId());
                    if (o == null) {
                        continue;
                    }

                    if (CharSequenceUtil.equalsAny(formItemVO.getType(), FormTypeEnum.MULTI_SELECT.getValue(),
                            FormTypeEnum.SINGLE_SELECT.getValue())) {

                        List<SelectValue> selectValueList = JsonUtil.parseArray(JsonUtil.toJSONString(o),
                                SelectValue.class);

                        //选项

                        Map<String, Integer> integerMap = numMap.get(formItemVO.getId());
                        if (integerMap == null) {
                            integerMap = new HashMap<>();
                        }
                        for (SelectValue selectValue : selectValueList) {
                            Integer i = integerMap.get(selectValue.getKey());
                            if (i == null) {
                                i = 0;
                            }
                            i++;

                            integerMap.put(selectValue.getKey(), i);
                        }
                        numMap.put(formItemVO.getId(), integerMap);
                    }
                }
            }


        }


        //表头
        List<Map<String, Object>> tableHeaderList = new ArrayList<>();
        for (FormItemVO formItemVO : formList) {

            if (CharSequenceUtil.equalsAny(formItemVO.getType(), FormTypeEnum.MULTI_SELECT.getValue(),
                    FormTypeEnum.SINGLE_SELECT.getValue())) {
                //单选多选

                Map<String, Object> map = new HashMap<>();
                map.put("key", formItemVO.getId());
                map.put("title", formItemVO.getName());


                Map<String, Integer> integerMap = numMap.get(formItemVO.getId());
                if (integerMap == null) {
                    integerMap = new HashMap<>();
                }

                int total = integerMap.values().stream().mapToInt(Integer::intValue).sum();

                //选项
                Object options = formItemVO.getProps().getOptions();
                List<SelectValue> selectValueList = JsonUtil.parseArray(JsonUtil.toJSONString(options), SelectValue.class);

                List<Dict> selectOptionList = new ArrayList<>();
                for (SelectValue selectValue : selectValueList) {
                    Dict set = Dict.create()
                            .set("key", selectValue.getKey())
                            .set("value", selectValue.getValue())
                            .set("num", MapUtil.getInt(integerMap, selectValue.getKey(), 0))
                            .set("rate", total == 0 ? 0 : (MapUtil.getInt(integerMap, selectValue.getKey(), 0) * 100 / total));

                    selectOptionList.add(set);
                }

                map.put("options", selectOptionList);

                tableHeaderList.add(map);
            }


        }
        return R.success(tableHeaderList);
    }
}
