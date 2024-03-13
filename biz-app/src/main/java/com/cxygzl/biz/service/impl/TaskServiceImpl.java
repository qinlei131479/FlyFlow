package com.cxygzl.biz.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.cxygzl.biz.api.ApiStrategyFactory;
import com.cxygzl.biz.config.exception.BusinessException;
import com.cxygzl.biz.constants.ProcessInstanceNodeRecordStatusEnum;
import com.cxygzl.biz.constants.ProcessInstanceRecordStatusEnum;
import com.cxygzl.biz.entity.Process;
import com.cxygzl.biz.entity.*;
import com.cxygzl.biz.form.FormStrategyFactory;
import com.cxygzl.biz.service.*;
import com.cxygzl.biz.utils.CertUtil;
import com.cxygzl.biz.utils.CoreHttpUtil;
import com.cxygzl.biz.utils.PdfUtil;
import com.cxygzl.biz.vo.ContractImgVo;
import com.cxygzl.biz.vo.NextNodeQueryVO;
import com.cxygzl.biz.vo.cert.GenerateCertificateInfo;
import com.cxygzl.common.constants.ApproveDescTypeEnum;
import com.cxygzl.common.constants.NodeTypeEnum;
import com.cxygzl.common.constants.OperTypeEnum;
import com.cxygzl.common.constants.ProcessInstanceConstant;
import com.cxygzl.common.dto.*;
import com.cxygzl.common.dto.flow.FormItemVO;
import com.cxygzl.common.dto.flow.Node;
import com.cxygzl.common.dto.flow.NodeUser;
import com.cxygzl.common.dto.flow.UploadValue;
import com.cxygzl.common.dto.third.UserDto;
import com.cxygzl.common.utils.HttpUtil;
import com.cxygzl.common.utils.JsonUtil;
import com.cxygzl.common.utils.NodeUtil;
import com.cxygzl.common.utils.TenantUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.DefaultTypedTuple;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TaskServiceImpl implements ITaskService {
    @Resource
    private IFileService fileService;

    @Resource
    private IProcessInstanceFormValueChangeRecordService processInstanceFormValueChangeRecordService;
    @Resource
    private IProcessService processService;
    @Resource
    private IProcessInstanceNodeRecordService processInstanceNodeRecordService;
    @Resource
    private IProcessNodeDataService nodeDataService;
    @Resource
    private IProcessInstanceAssignUserRecordService processNodeRecordAssignUserService;
    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;
    @Resource
    private IProcessInstanceExecutionService executionService;
    @Resource
    private IProcessInstanceAssignUserRecordService processInstanceAssignUserRecordService;
    @Resource
    private IProcessInstanceOperRecordService processInstanceOperRecordService;


    @Resource
    private RedisTemplate redisTemplate;

    @Resource
    private IUserCertService userCertService;

    /**
     * 提交评论
     *
     * @param taskParamDto
     * @return
     */
    @Override
    public R submitComment(TaskParamDto taskParamDto) {

        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.lambdaQuery().eq(ProcessInstanceRecord::getProcessInstanceId, taskParamDto.getProcessInstanceId()).one();
        String process = processInstanceRecord.getProcess();
        Node node = JsonUtil.parseObject(process, Node.class);
        //找到根路径的最后一个没有执行的节点
        SimpleApproveDescDto simpleApproveDescDto = new SimpleApproveDescDto();
        simpleApproveDescDto.setDate(new Date());

        Dict set = Dict.create().set("content", taskParamDto.getApproveDesc()).set("title", "添加了评论").set("userId", StpUtil.getLoginIdAsString()).set("sys", false);
        simpleApproveDescDto.setMessage(JsonUtil.toJSONString(set));
        simpleApproveDescDto.setMsgId(IdUtil.fastUUID());
        simpleApproveDescDto.setUserId(StpUtil.getLoginIdAsString());
        simpleApproveDescDto.setType(ApproveDescTypeEnum.COMMENT.getType());
        simpleApproveDescDto.setSys(false);
        List<UploadValue> approveFileList = taskParamDto.getApproveFileList();
        simpleApproveDescDto.setApproveFileList(approveFileList);

        List<UploadValue> approveImageList = taskParamDto.getApproveImageList();
        simpleApproveDescDto.setApproveImageList(approveImageList);

        com.cxygzl.biz.utils.NodeUtil.addCommentNode(node, StpUtil.getLoginIdAsString(), simpleApproveDescDto);
        processInstanceRecord.setProcess(JsonUtil.toJSONString(node));
        processInstanceRecordService.updateById(processInstanceRecord);

        return R.success();
    }

    /**
     * 完成任务
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R completeTask(TaskParamDto taskParamDto) {
        String userId = StpUtil.getLoginIdAsString();
        taskParamDto.setUserId(String.valueOf(userId));
        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(userId);
        taskParamDto.setUserName(userDto.getName());

        //判断任务是否是合同 如果是合同 不能提交
        R<TaskResultDto> re = CoreHttpUtil.queryTask(taskParamDto.getTaskId(), userId);
        if (!re.isOk()) {
            return R.fail(re.getMsg());
        }
        TaskResultDto taskResultDto = re.getData();

        String nodeId = taskResultDto.getNodeId();
        String flowId = taskResultDto.getFlowId();
        Node node = nodeDataService.getNode(flowId, nodeId).getData();
        if (node != null) {
            Integer type = node.getType();
            if (type == NodeTypeEnum.SIGN_CONTRACT.getValue().intValue()) {
                return R.fail("签署合同节点禁止提交");
            }
        }
        if (taskParamDto.getApproveResult()) {
            //审批通过的才判断变量是否修改了
            //查询当前流程关联的表单
            Process process = processService.getByFlowId(flowId);
            String formItems = process.getFormItems();
            List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItems, FormItemVO.class);
            //查询流程里的变量
            R<Map<String, Object>> variRe = CoreHttpUtil.queryCurrentTaskVariables(taskParamDto.getTaskId(), null);
            if (!variRe.isOk()) {
                return R.fail(variRe.getMsg());
            }
            Map<String, Object> variablesData = variRe.getData();
            //对比变量是否一致
            //保存变化记录的变量集合
            for (FormItemVO formItemVO : formItemVOList) {
                Object newValue = taskParamDto.getParamMap().get(formItemVO.getId());
                Object oldValue = variablesData.get(formItemVO.getId());
                boolean sameValue = FormStrategyFactory.getStrategy(formItemVO.getType()).isSameValue(oldValue,
                        newValue
                );

                //一致的不管不处理
                if (sameValue) {
                    continue;
                }
                //保存到流程中记录

                ProcessInstanceFormValueChangeRecord entity = new ProcessInstanceFormValueChangeRecord();
                entity.setFlowId(flowId);
                entity.setFormName(formItemVO.getName());
                entity.setFormId(formItemVO.getId());
                entity.setFormType(formItemVO.getType());
                entity.setProcessInstanceId(taskResultDto.getProcessInstanceId());
                entity.setUserId(userId);
                entity.setOldValue(JsonUtil.toJSONString(oldValue));
                entity.setNewValue(JsonUtil.toJSONString(newValue));
                entity.setTenantId(TenantUtil.get());


                processInstanceFormValueChangeRecordService.save(entity);
            }

        }
        com.cxygzl.common.dto.R r = CoreHttpUtil.completeTask(taskParamDto);

        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }

        if (taskParamDto.getApproveResult()) {
            processInstanceOperRecordService.saveRecord(userId, taskParamDto, OperTypeEnum.PASS.getValue(), "提交任务");
        } else {
            processInstanceOperRecordService.saveRecord(userId, taskParamDto, OperTypeEnum.REFUSE.getValue(), "提交任务");
        }


        return R.success();
    }

    /**
     * 完成签署合同任务
     *
     * @param taskParamDto
     * @return
     */
    @SneakyThrows
    @Override
    public R completeSignContractTask(TaskParamDto taskParamDto) {
        //判断签署顺序
        String userId = StpUtil.getLoginIdAsString();


        TaskResultDto taskResultDto = CoreHttpUtil.queryTask(taskParamDto.getTaskId(), userId).getData();
        String processInstanceId = taskResultDto.getProcessInstanceId();
        String nodeId = taskResultDto.getNodeId();

        String redisKey = StrUtil.format("sign_contract_key_{}_{}_{}", processInstanceId, nodeId, taskResultDto.getFlowUniqueId());
        String signUrl = "";
        if (taskParamDto.getApproveResult()) {
            {
                Set set = redisTemplate.opsForZSet().rangeByScore(redisKey, taskParamDto.getSignOrder() + 1, Long.MAX_VALUE);
                if (!set.isEmpty()) {
                    return R.fail("当前合同已签署完成，请刷新页面重新签署");
                }
            }


            //盖章

            String path = "";


            //查询已经存在的证书
            //过期时间剩余10分钟 防止正好过期的
            List<UserCert> userCertList = userCertService.lambdaQuery()
                    .eq(UserCert::getUserId, userId)
                    .gt(UserCert::getExpireDate, DateUtil.offsetMinute(new Date(), 10))
                    .list();

            String password = null;

            byte[] certContent = null;

            if (CollUtil.isEmpty(userCertList)) {
                UserDto userDto = ApiStrategyFactory.getStrategy().getUser(userId);

                String subject = "C=CN,ST=山东,L=青岛,O=程序员工作流 CA,OU=技术部,CN=CXYGZL@" + userDto.getName();

                GenerateCertificateInfo generateCertificateInfo = CertUtil.generateCertificate(null, subject, 10);

                password = generateCertificateInfo.getPassword();
                certContent = generateCertificateInfo.getPfx();

                //生成新的 保存到库
                UserCert cert = new UserCert();
                cert.setUserId(userId);
                cert.setExpireDate(generateCertificateInfo.getTermOfValidityEndTime());
                cert.setContent(certContent);
                cert.setPassword(password);
                userCertService.save(cert);
            } else {
                UserCert userCert = userCertList.get(0);
                password = userCert.getPassword();
                certContent = userCert.getContent();
            }


            path = PdfUtil.buildPdfWithSignature(taskParamDto.getOriFileUrl(),
                    taskParamDto.getSignContractImgList(),
                    password, certContent);


            if (StrUtil.isBlank(path)) {
                return R.fail("签章失败");
            }

            R<String> save = fileService.save(FileUtil.readBytes(path), FileUtil.getName(path));
            if (!save.isOk()) {
                return R.fail("签章失败");
            }


            signUrl = save.getData();
            log.info("签章后的地址:{}", signUrl);
            taskParamDto.setSignUrl(signUrl);

        }


        taskParamDto.setUserId(String.valueOf(userId));


        com.cxygzl.common.dto.R r = CoreHttpUtil.completeSignContractTask(taskParamDto);

        if (r.isOk() && taskParamDto.getApproveResult()) {

            redisTemplate.opsForZSet().add(redisKey, signUrl, taskParamDto.getSignOrder() + 1);
        }
        if (r.isOk()) {
            if (taskParamDto.getApproveResult()) {
                processInstanceOperRecordService.saveRecord(userId, taskParamDto, OperTypeEnum.PASS_SIGN_CONTRACT.getValue(), "完成签署");
            } else {
                processInstanceOperRecordService.saveRecord(userId, taskParamDto, OperTypeEnum.REFUSE_SIGN_CONTRACT.getValue(), "拒绝签署");
            }

        }

        return r;
    }

    /**
     * 查询待签署的合同
     *
     * @param taskId
     * @return
     */
    @SneakyThrows
    @Override
    public R querySignContractInfo(String taskId) {
        String userId = StpUtil.getLoginIdAsString();
        R<TaskResultDto> taskResultDtoR = CoreHttpUtil.queryTask(taskId, userId);
        if (!taskResultDtoR.isOk()) {
            return taskResultDtoR;
        }
        TaskResultDto taskResultDto = taskResultDtoR.getData();
        String flowUniqueId = taskResultDto.getFlowUniqueId();
        if (!taskResultDto.getCurrentTask()) {
            return R.fail("任务已结束，不能签署合同");
        }

        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.lambdaQuery().eq(ProcessInstanceRecord::getProcessInstanceId, taskResultDto.getProcessInstanceId()).one();
        Node rootNode = JsonUtil.parseObject(processInstanceRecord.getProcess(), Node.class);
        String nodeId = taskResultDto.getNodeId();


        Node node = NodeUtil.getNode(rootNode, nodeId, true);
        if (node.getType() != NodeTypeEnum.SIGN_CONTRACT.getValue()) {
            return R.fail("非合同节点，不能查询");
        }

        //判断是否来自上传
        Boolean fileFromUpload = node.getFileFromUpload();

        String url = null;

        List<UploadValue> fileList = node.getFileList();

        if (!fileFromUpload) {
            String s = HttpUtil.flowExtenstionHttpRequest(node.getFileFromRemoteSetting(), taskResultDto.getVariableAll(),
                    taskResultDto.getFlowId(),
                    taskResultDto.getProcessInstanceId(), null, null, null, TenantUtil.get());
            if (StrUtil.isBlank(s)) {
                return R.fail("获取合同失败，请联系管理员");
            }
            SignContractInfoDto signContractInfoDto = JsonUtil.parseObject(s, SignContractInfoDto.class);
            url = signContractInfoDto.getUrl();
        } else {
            url = fileList.get(0).getUrl();
        }


        String processInstanceId = taskResultDto.getProcessInstanceId();

        String redisKey = StrUtil.format("sign_contract_key_{}_{}_{}", processInstanceId, nodeId, flowUniqueId);

        Set range = redisTemplate.opsForZSet().rangeByScoreWithScores(redisKey, 0, Long.MAX_VALUE);
        if (node.getSignType().intValue() == ProcessInstanceConstant.SignContractSignTypeClass.DIFFERENT_FILE) {
            //每个人不同文件

            SignContractInfoDto signContractInfoDto = new SignContractInfoDto();
            signContractInfoDto.setUrl(url);
//            signContractInfoDto.setImgUrlList(PdfUtil.toImgUrlList(url));
            signContractInfoDto.setIndex(range.size());
            signContractInfoDto.setRefuseAble(node.getRefuseAble());
            return R.success(signContractInfoDto);
        }


        if (range.isEmpty()) {
            SignContractInfoDto signContractInfoDto = new SignContractInfoDto();
            signContractInfoDto.setUrl(url);
//            signContractInfoDto.setImgUrlList(PdfUtil.toImgUrlList(url));


            signContractInfoDto.setIndex(0);
            signContractInfoDto.setRefuseAble(node.getRefuseAble());
            return R.success(signContractInfoDto);
        }
        for (Object o : range) {
            DefaultTypedTuple<String> v = (DefaultTypedTuple<String>) o;
            String value = v.getValue();

            SignContractInfoDto signContractInfoDto = new SignContractInfoDto();
            signContractInfoDto.setUrl(value);
//            signContractInfoDto.setImgUrlList(PdfUtil.toImgUrlList(value));


            signContractInfoDto.setIndex(Convert.toInt(v.getScore()));
            signContractInfoDto.setRefuseAble(node.getRefuseAble());

            return R.success(signContractInfoDto);
        }
        SignContractInfoDto signContractInfoDto = new SignContractInfoDto();
        signContractInfoDto.setUrl(url);
//        signContractInfoDto.setImgUrlList(PdfUtil.toImgUrlList(url));


        signContractInfoDto.setIndex(0);
        signContractInfoDto.setRefuseAble(node.getRefuseAble());
        return R.success(signContractInfoDto);
    }

    /**
     * 查询合同图片
     *
     * @param contractImgVo
     * @return
     */
    @Override
    public R queryContractImg(ContractImgVo contractImgVo) {
        String imgUrl = PdfUtil.toImgUrl(contractImgVo.getUrl(), contractImgVo.getPage());
        return R.success(imgUrl);
    }

    /**
     * 前加签
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R delegateTask(TaskParamDto taskParamDto) {


        taskParamDto.setUserId(StpUtil.getLoginIdAsString());
        UserDto user = ApiStrategyFactory.getStrategy().getUser(taskParamDto.getTargetUserId());
        taskParamDto.setTargetUserName(user.getName());

        com.cxygzl.common.dto.R r = CoreHttpUtil.delegateTask(taskParamDto);

        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }
        //成功了 处理节点

        processInstanceOperRecordService.saveRecord(StpUtil.getLoginIdAsString(), taskParamDto,
                OperTypeEnum.FRONT_JOIN.getValue(), "委派任务");


        return R.success();
    }

    /**
     * 加签完成任务
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R resolveTask(TaskParamDto taskParamDto) {
        taskParamDto.setUserId(StpUtil.getLoginIdAsString());
        String post = CoreHttpUtil.resolveTask(taskParamDto);
        com.cxygzl.common.dto.R r = JsonUtil.parseObject(post, new JsonUtil.TypeReference<R>() {
        });
        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }

        processInstanceOperRecordService.saveRecord(StpUtil.getLoginIdAsString(), taskParamDto,
                OperTypeEnum.RESOLVE.getValue(), "完成任务");


        return R.success();
    }

    /**
     * 设置执行人
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R setAssignee(TaskParamDto taskParamDto) {
        taskParamDto.setUserId(StpUtil.getLoginIdAsString());
        UserDto user = ApiStrategyFactory.getStrategy().getUser(taskParamDto.getTargetUserId());
        taskParamDto.setTargetUserName(user.getName());
        String post = CoreHttpUtil.setAssignee(taskParamDto);
        com.cxygzl.common.dto.R r = JsonUtil.parseObject(post, new JsonUtil.TypeReference<R>() {
        });
        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }


        processInstanceOperRecordService.saveRecord(StpUtil.getLoginIdAsString(), taskParamDto,
                OperTypeEnum.BACK_JOIN.getValue(), "转办任务");
        return R.success();
    }

    /**
     * 添加执行人
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R addAssignee(TaskParamDto taskParamDto) {
        taskParamDto.setUserId(StpUtil.getLoginIdAsString());

        List<String> targetUserIdList = taskParamDto.getTargetUserIdList();
        //判断当前用户是否已经存在了
        String taskId = taskParamDto.getTaskId();

        {
            ProcessInstanceAssignUserRecord processInstanceAssignUserRecord = processNodeRecordAssignUserService.lambdaQuery()
                    .eq(ProcessInstanceAssignUserRecord::getTaskId, taskId)
                    .eq(ProcessInstanceAssignUserRecord::getUserId, StpUtil.getLoginIdAsString())
                    .orderByDesc(ProcessInstanceAssignUserRecord::getCreateTime).list().get(0);
            //查询未执行的人员--待办人员
            R<List<TaskDto>> listR = CoreHttpUtil.queryTaskAssignee(processInstanceAssignUserRecord.getNodeId(),
                    processInstanceAssignUserRecord.getProcessInstanceId());
            if (!listR.isOk()) {
                return R.fail(listR.getMsg());
            }
            List<TaskDto> taskDtoList = listR.getData();
            //过滤一下要减签的
            List<TaskDto> collect =
                    taskDtoList.stream().filter(w -> targetUserIdList.contains(w.getAssign())).collect(Collectors.toList());


            if (CollUtil.isNotEmpty(collect)) {
                Set<String> uidSet = collect.stream().map(w -> w.getAssign()).collect(Collectors.toSet());

                List<String> userNameList = new ArrayList<>();
                for (String s : uidSet) {
                    UserDto user = ApiStrategyFactory.getStrategy().getUser(s);
                    userNameList.add(user.getName());
                }
                return R.fail(StrUtil.format("{}，已经是该任务执行人，不能被加签", CollUtil.join(userNameList, ",")));
            }

        }
        List<String> targetUserNameList = new ArrayList<>();
        for (String s : targetUserIdList) {
            UserDto user = ApiStrategyFactory.getStrategy().getUser(s);
            targetUserNameList.add(user.getName());
        }
        taskParamDto.setTargetUserNameList(targetUserNameList);

        String post = CoreHttpUtil.addAssignee(taskParamDto);
        com.cxygzl.common.dto.R r = JsonUtil.parseObject(post, new JsonUtil.TypeReference<R>() {
        });
        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }


        processInstanceOperRecordService.saveRecord(StpUtil.getLoginIdAsString(), taskParamDto,
                OperTypeEnum.ADD_ASSIGNEE.getValue(), "添加审批人");
        return R.success();
    }

    /**
     * 减少执行人
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R delAssignee(TaskParamDto taskParamDto) {
        taskParamDto.setUserId(StpUtil.getLoginIdAsString());

        List<String> targetUserIdList = taskParamDto.getTargetUserIdList();
        if (targetUserIdList.contains(StpUtil.getLoginIdAsString())) {
            return R.fail("不能删除当前用户");
        }
        //判断当前用户是否已经存在了
        String taskId = taskParamDto.getTaskId();


        {
            ProcessInstanceAssignUserRecord processInstanceAssignUserRecord = processNodeRecordAssignUserService.lambdaQuery()
                    .eq(ProcessInstanceAssignUserRecord::getTaskId, taskId)
                    .eq(ProcessInstanceAssignUserRecord::getUserId, StpUtil.getLoginIdAsString())
                    .orderByDesc(ProcessInstanceAssignUserRecord::getCreateTime).list().get(0);

            //查询未执行的人员--待办人员
            R<List<TaskDto>> listR = CoreHttpUtil.queryTaskAssignee(processInstanceAssignUserRecord.getNodeId(),
                    processInstanceAssignUserRecord.getProcessInstanceId());
            if (!listR.isOk()) {
                return R.fail(listR.getMsg());
            }
            List<TaskDto> taskDtoList = listR.getData();
            //过滤一下要减签的
            List<TaskDto> collect =
                    taskDtoList.stream().filter(w -> targetUserIdList.contains(w.getAssign())).collect(Collectors.toList());


            if (collect.size() != targetUserIdList.size()) {
                List<String> userNameList = new ArrayList<>();

                for (String s : targetUserIdList) {
                    boolean b = collect.stream().anyMatch(w -> StrUtil.equals(w.getAssign(), s));
                    if (b) {
                        continue;
                    }
                    UserDto user = ApiStrategyFactory.getStrategy().getUser(s);
                    userNameList.add(user.getName());
                }

                return R.fail(StrUtil.format("用户：{}的任务非进行中，不能减签", CollUtil.join(userNameList, ",")));
            }

            List<String> executionIdList = collect.stream().map(w -> w.getExecutionId()).collect(Collectors.toList());

            taskParamDto.setTargetExecutionIdList(executionIdList);
        }
        List<String> targetUserNameList = new ArrayList<>();
        for (String s : targetUserIdList) {
            UserDto user = ApiStrategyFactory.getStrategy().getUser(s);
            targetUserNameList.add(user.getName());
        }
        taskParamDto.setTargetUserNameList(targetUserNameList);

        String post = CoreHttpUtil.delAssignee(taskParamDto);
        com.cxygzl.common.dto.R r = JsonUtil.parseObject(post, new JsonUtil.TypeReference<R>() {
        });
        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }

        processInstanceOperRecordService.saveRecord(StpUtil.getLoginIdAsString(), taskParamDto,
                OperTypeEnum.DEL_ASSIGNEE.getValue(), "减少审批人");

        return R.success();
    }


    /**
     * 退回
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R reject(TaskParamDto taskParamDto) {
        taskParamDto.setUserId(StpUtil.getLoginIdAsString());
        String post = CoreHttpUtil.reject(taskParamDto);
        com.cxygzl.common.dto.R r = JsonUtil.parseObject(post, new JsonUtil.TypeReference<R>() {
        });
        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }


        processInstanceOperRecordService.saveRecord(StpUtil.getLoginIdAsString(), taskParamDto,
                OperTypeEnum.REJECT.getValue(), "驳回任务");
        return R.success();
    }


    /**
     * 撤回
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R revoke(TaskParamDto taskParamDto) {
        //当前的任务id


        String executionId = taskParamDto.getExecutionId();

        String processInstanceId = taskParamDto.getProcessInstanceId();

        //判断流程是否进行中
        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.lambdaQuery()
                .eq(ProcessInstanceRecord::getProcessInstanceId, processInstanceId)
                .eq(ProcessInstanceRecord::getStatus, ProcessInstanceRecordStatusEnum.JXZ.getCode())
                .one();
        if (processInstanceRecord == null) {
            return R.fail("流程已结束，不能撤回了");
        }


        //已经完成的执行实例
        ProcessInstanceExecution processInstanceExecution = executionService.lambdaQuery()
                .eq(ProcessInstanceExecution::getChildExecutionId, executionId)
                .one();

        //已经完成的节点--用户已办任务节点
        ProcessInstanceNodeRecord processInstanceNodeRecord = processInstanceNodeRecordService.lambdaQuery()
                .eq(ProcessInstanceNodeRecord::getProcessInstanceId, processInstanceId)
                .eq(ProcessInstanceNodeRecord::getExecutionId, processInstanceExecution.getExecutionId())
                .one();

        //查询下级的节点
        NextNodeQueryVO nodeQueryVO = com.cxygzl.biz.utils.NodeUtil.queryNextNode(processInstanceNodeRecord.getProcessInstanceId(),
                processInstanceNodeRecord.getNodeId(), processInstanceNodeRecord.getStartTime());
        List<ProcessInstanceNodeRecord> processInstanceNodeRecordList = nodeQueryVO.getProcessInstanceNodeRecordList();
        if (CollUtil.isEmpty(processInstanceNodeRecordList)) {
            return R.fail("未找到下级节点，不能撤回");
        }
        for (ProcessInstanceNodeRecord instanceNodeRecord : processInstanceNodeRecordList) {
            //如果不是用户任务 直接不能撤回
            Integer nodeType = instanceNodeRecord.getNodeType();
            if (nodeType != NodeTypeEnum.APPROVAL.getValue().intValue()) {
                return R.fail("下级节点非审批节点，不能撤回");
            }
            //判断是否进行中
            if (instanceNodeRecord.getStatus() != ProcessInstanceNodeRecordStatusEnum.JXZ.getCode()) {
                return R.fail("审批节点已完成，不能撤回");
            }
        }

        //重新构建流程树
        Node currentProcessRootNode = JsonUtil.parseObject(processInstanceRecord.getProcess(), Node.class);

        Node currentNode = nodeDataService.getNode(processInstanceNodeRecord.getFlowId(), processInstanceNodeRecord.getNodeId()).getData();
        if (!nodeQueryVO.getContainGateway()) {
            NodeUtil.handleChildrenAfterJump(currentProcessRootNode, processInstanceNodeRecordList.get(0).getNodeId(), currentNode);

            redisTemplate.opsForValue().set(StrUtil.format("revoke_process_temp_{}_{}",
                    processInstanceNodeRecord.getProcessInstanceId(),
                    processInstanceNodeRecord.getNodeId()
            ), JsonUtil.toJSONString(currentProcessRootNode), Duration.ofDays(1));

        } else {
            //经过网关
            //这里要做个判断 因为排他网关 已经删除了网关节点了 所以找不到 要单独处理下
            //从原始组织上找到排他网关下级的所有节点
            String parentNodeId = nodeQueryVO.getGatewayId();
            if (nodeQueryVO.getGatewayType() == NodeTypeEnum.EXCLUSIVE_GATEWAY.getValue().intValue()) {

                String flowId = processInstanceRecord.getFlowId();
                Process byFlowId = processService.getByFlowId(flowId);
                Node node = JsonUtil.parseObject(byFlowId.getProcess(), Node.class);
                List<Node> oriChildrenNodeList = NodeUtil.getBranchChildrenNodeList(node, nodeQueryVO.getGatewayId(),
                      null, false);


                //找到当前重构后的节点树上 后面所有的节点
                List<Node> childrenNodeList = NodeUtil.getChildrenNodeList(currentProcessRootNode,
                        currentNode.getId(), processInstanceNodeRecord.getExecutionId(), false);


                for (Node n : childrenNodeList) {
                    if(StrUtil.equals(n.getId(),currentNode.getId())){
                        continue;
                    }
                    if (NodeTypeEnum.getByValue(n.getType()).getBranch()) {
                        break;
                    }
                    Node matchNode = oriChildrenNodeList.stream().filter(w -> StrUtil.equals(w.getId(), n.getId())).findFirst().orElse(null);
                    if (matchNode == null) {
                        break;
                    }
                    parentNodeId = matchNode.getId();
                }
                log.info("匹配的节点id：{}",parentNodeId);
            }

            NodeUtil.handleChildrenAfterJump(currentProcessRootNode, parentNodeId, currentNode);
            redisTemplate.opsForValue().set(StrUtil.format("revoke_process_temp_{}_{}",
                    processInstanceNodeRecord.getProcessInstanceId(),
                    processInstanceNodeRecord.getNodeId()
            ), JsonUtil.toJSONString(currentProcessRootNode), Duration.ofDays(1));
        }


        //查找正在执行的所有的任务id
        List<String> executionIdList = processInstanceNodeRecordList.stream().map(w -> w.getExecutionId()).collect(Collectors.toList());
        List<String> childrenExecutionIdList = executionService.lambdaQuery()
                .in(ProcessInstanceExecution::getExecutionId, executionIdList)
                .list().stream().map(ProcessInstanceExecution::getChildExecutionId).collect(Collectors.toList());

        List<ProcessInstanceAssignUserRecord> processInstanceAssignUserRecordList = processInstanceAssignUserRecordService.lambdaQuery()
                .eq(ProcessInstanceAssignUserRecord::getProcessInstanceId, processInstanceId)
                .in(ProcessInstanceAssignUserRecord::getExecutionId, childrenExecutionIdList)
                .list();
        List<String> taskIdList = processInstanceAssignUserRecordList.stream().map(w -> w.getTaskId()).collect(Collectors.toList());

        List<String> nodeIdList = processInstanceNodeRecordList.stream().map(w -> w.getNodeId()).collect(Collectors.toList());

        taskParamDto.setTargetNodeId(processInstanceNodeRecord.getNodeId());
        taskParamDto.setNodeIdList(nodeIdList);
        taskParamDto.setTaskIdList(taskIdList);
        String currentUserId = StpUtil.getLoginIdAsString();

        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(currentUserId);

        taskParamDto.setUserId(currentUserId);
        taskParamDto.setUserName(userDto.getName());
        R r = CoreHttpUtil.revoke(taskParamDto);

        if (!r.isOk()) {
            throw new BusinessException(r.getMsg());
        }

        processInstanceOperRecordService.saveRecord(currentUserId, taskParamDto,
                OperTypeEnum.REVOKE.getValue(), "撤回任务");
        return r;
    }


    /**
     * 管理员设置执行人--转交
     *
     * @param adminHandOverDto
     * @return
     */
    @Override
    public R setAssigneeByAdmin(AdminHandOverDto adminHandOverDto) {
        String userId = StpUtil.getLoginIdAsString();

        UserDto u = ApiStrategyFactory.getStrategy().getUser(userId);

        adminHandOverDto.setCurrentUserId(userId);
        adminHandOverDto.setCurrentUserName(u.getName());
        NodeUser user = adminHandOverDto.getUser();
        R r = CoreHttpUtil.setAssigneeByAdmin(adminHandOverDto);
        if (!r.isOk()) {
            return r;
        }
        for (TaskDto taskDto : adminHandOverDto.getTaskDtoList()) {
            TaskParamDto taskParamDto = new TaskParamDto();
            taskParamDto.setProcessInstanceId(taskDto.getProcessInstanceId());
            taskParamDto.setTaskId(taskDto.getTaskId());
            taskParamDto.setApproveDesc(StrUtil.format("管理员[{}]转交任务给:{}", adminHandOverDto.getCurrentUserName(),
                    user.getName()
            ));
            processInstanceOperRecordService.saveRecord(userId, taskParamDto,
                    OperTypeEnum.BACK_JOIN_ADMIN.getValue(), "管理员转交任务");
        }

        return r;
    }

    /**
     * 获取任务信息
     *
     * @param taskId 任务id
     * @return
     */
    @Override
    public R getTask(String taskId) {
        String userId = StpUtil.getLoginIdAsString();
        R<TaskResultDto> r = CoreHttpUtil.queryTask(taskId, userId);
        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }
        TaskResultDto taskResultDto = r.getData();
        String flowId = taskResultDto.getFlowId();
        String nodeId = taskResultDto.getNodeId();

        Node node = nodeDataService.getNode(flowId, nodeId).getData();
        Dict set = Dict.create()
                .set("nodeType", node.getType())
                .set("processInstanceId", taskResultDto.getProcessInstanceId())
                .set("flowId", taskResultDto.getFlowId())
                .set("currentTask", taskResultDto.getCurrentTask());

        return R.success(set);
    }
}
