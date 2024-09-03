package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.constants.ProcessInstanceNodeRecordStatusEnum;
import cc.flyflow.biz.constants.ProcessInstanceRecordStatusEnum;
import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.entity.*;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.biz.service.*;
import cc.flyflow.biz.utils.CertUtil;
import cc.flyflow.biz.utils.CoreHttpUtil;
import cc.flyflow.biz.utils.PdfUtil;
import cc.flyflow.biz.utils.UserUtil;
import cc.flyflow.biz.vo.ContractImgVo;
import cc.flyflow.biz.vo.NextNodeQueryVO;
import cc.flyflow.biz.vo.cert.GenerateCertificateInfo;
import cc.flyflow.common.constants.ApproveDescTypeEnum;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.NodeTypeEnum;
import cc.flyflow.common.constants.OperTypeEnum;
import cc.flyflow.common.dto.*;
import cc.flyflow.common.dto.flow.FormItemVO;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.UploadValue;
import cc.flyflow.common.dto.flow.node.SignContractNode;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.exception.BusinessException;
import cc.flyflow.common.utils.HttpUtil;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.NodeUtil;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.lock.annotation.Lock4j;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.DefaultTypedTuple;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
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
    private IParamDataService paramDataService;
    @Resource
    private IProcessInstanceAssignUserRecordService processNodeRecordAssignUserService;
    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;
    @Resource
    private IProcessInstanceAssignUserRecordService processInstanceAssignUserRecordService;
    @Resource
    private IProcessInstanceOperRecordService processInstanceOperRecordService;
    @Resource
    private StringRedisTemplate stringRedisTemplate;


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
    @Transactional
    @Override
    public R submitComment(TaskParamDto taskParamDto) {

        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.lambdaQuery().eq(ProcessInstanceRecord::getProcessInstanceId, taskParamDto.getProcessInstanceId()).one();
        String process = processInstanceRecord.getProcess();
        Node node = JsonUtil.parseObject(process, Node.class);
        //找到根路径的最后一个没有执行的节点
        SimpleApproveDescDto simpleApproveDescDto = new SimpleApproveDescDto();
        simpleApproveDescDto.setDate(new Date());

        Dict set = Dict.create().set("content", taskParamDto.getApproveDesc()).set("title", "添加了评论").set("userId", UserUtil.getCurrentUserId()).set("sys", false);
        simpleApproveDescDto.setMessage(JsonUtil.toJSONString(set));
        simpleApproveDescDto.setMsgId(IdUtil.fastUUID());
        simpleApproveDescDto.setUserId(UserUtil.getCurrentUserId());
        simpleApproveDescDto.setType(ApproveDescTypeEnum.COMMENT.getValue());
        simpleApproveDescDto.setSys(false);
        List<UploadValue> approveFileList = taskParamDto.getApproveFileList();
        simpleApproveDescDto.setApproveFileList(approveFileList);

        List<UploadValue> approveImageList = taskParamDto.getApproveImageList();
        simpleApproveDescDto.setApproveImageList(approveImageList);

        cc.flyflow.biz.utils.NodeUtil.addCommentNode(node, UserUtil.getCurrentUserId(), simpleApproveDescDto);
        processInstanceRecord.setProcess(JsonUtil.toJSONString(node));
        processInstanceRecordService.updateById(processInstanceRecord);

        return R.success();
    }

    /**
     * 完成任务
     * 加锁是为了防止同时提交任务
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Lock4j(keys = {"#taskParamDto.processInstanceId"}, expire = 60000, acquireTimeout = 60000)
    @Override
    public R completeTask(TaskParamDto taskParamDto) {

        String userId = UserUtil.getCurrentUserId();
        taskParamDto.setUserId(String.valueOf(userId));
        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(userId, null);
        taskParamDto.setUserName(userDto.getName());

        //判断任务是否存在
        R<TaskResultDto> re = CoreHttpUtil.queryTask(taskParamDto.getTaskId(), userId);
        if (!re.isOk()) {
            return R.fail(re.getMsg());
        }
        TaskResultDto taskResultDto = re.getData();



        String nodeId = taskResultDto.getNodeId();
        String flowId = taskResultDto.getFlowId();
        String processInstanceId = taskResultDto.getProcessInstanceId();
        Node node = paramDataService.getNode(flowId, nodeId).getData();
        if (node != null) {
            Integer type = node.getType();
            if (type != NodeTypeEnum.APPROVAL.getValue().intValue() && type != NodeTypeEnum.ROOT.getValue().intValue()) {
                return R.fail("非审批节点，禁止提交");
            }
        }
        //判断是否是最新的详情 只针对审批通过的
        if (taskParamDto.getApproveResult()) {
            String s = stringRedisTemplate.opsForValue().get(StrUtil.format(FlyFlowConstant.VariableKey.PROCESSINSTANCE_TASK_RANDOM_ID
                    , processInstanceId));
            if(StrUtil.isNotBlank(s)&&!StrUtil.equals(s,taskParamDto.getRandomId())){
                return R.fail("当前流程已变化，请刷新页面重新提交");
            }
        }
        Map<String, Object> paramMap = taskParamDto.getParamMap();
        if (taskParamDto.getApproveResult()) {
            R r = diffVariables(taskParamDto.getTaskId(), flowId, paramMap, processInstanceId, userId);
            if (!r.isOk()) {
                return r;
            }

        }
        R r = CoreHttpUtil.completeTask(taskParamDto);

        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }


        //保存最新的表单配置
        //保存表单数据
        ParamDataDto paramDataDto = new ParamDataDto();
        paramDataDto.setParamGroupKey(FlyFlowConstant.VariableKey.PROCESSINSTANCE_FORM);
        paramDataDto.setParamKey(processInstanceId);
        paramDataDto.setData(JsonUtil.toJSONString(taskParamDto.getFormList()));
        paramDataDto.setTenantId(TenantUtil.get());

        paramDataService.saveOrUpdateParamData(paramDataDto);


        //完成任务了 判断如果没有发起人部门id 修改主部门id 主要是子流程的问题
        String mainDeptId = MapUtil.getStr(paramMap, FlyFlowConstant.VariableKey.START_USER_MAIN_DEPTID_KEY);
        if (StrUtil.isNotBlank(mainDeptId)) {
            processInstanceRecordService.lambdaUpdate()
                    .eq(ProcessInstanceRecord::getProcessInstanceId, processInstanceId)
                    .set(ProcessInstanceRecord::getMainDeptId, mainDeptId)
                    .isNull(ProcessInstanceRecord::getMainDeptId)
                    .update(new ProcessInstanceRecord());
        }


        if (taskParamDto.getApproveResult()) {
            processInstanceOperRecordService.saveRecord(userId, taskParamDto, OperTypeEnum.PASS.getValue(), "提交任务");
        } else {
            processInstanceOperRecordService.saveRecord(userId, taskParamDto, OperTypeEnum.REFUSE.getValue(), "提交任务");
        }


        return R.success();
    }

    /**
     * 此处是用来对比变量 并存储到数据库里
     * @param taskId
     * @param flowId
     * @param paramMap
     * @param processInstanceId
     * @param userId
     * @return
     */
    private R diffVariables(String taskId, String flowId, Map<String, Object> paramMap,String processInstanceId,
                            String userId) {
        //审批通过的才判断变量是否修改了
        //查询当前流程关联的表单
        Process process = processService.getByFlowId(flowId);
        String formItems = process.getFormItems();
        List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItems, FormItemVO.class);
        //查询流程里的变量
        R<Map<String, Object>> variRe = CoreHttpUtil.queryCurrentTaskVariables(taskId, null);
        if (!variRe.isOk()) {
            return R.fail(variRe.getMsg());
        }
        Map<String, Object> variablesData = variRe.getData();
        //对比变量是否一致
        //保存变化记录的变量集合
        for (FormItemVO formItemVO : formItemVOList) {
            Object newValue = paramMap.get(formItemVO.getId());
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
            entity.setProcessInstanceId(processInstanceId);
            entity.setUserId(userId);
            entity.setOldValue(JsonUtil.toJSONString(oldValue));
            entity.setNewValue(JsonUtil.toJSONString(newValue));
            entity.setTenantId(TenantUtil.get());


            processInstanceFormValueChangeRecordService.save(entity);
        }
        return R.success();
    }

    /**
     * 办理任务
     *
     * @param taskParamDto
     * @return
     */
    @Lock4j(keys = {"#taskParamDto.processInstanceId"}, expire = 60000, acquireTimeout = 60000)
    @Transactional
    @Override
    public R handleTask(TaskParamDto taskParamDto) {

        String userId = UserUtil.getCurrentUserId();
        taskParamDto.setUserId(String.valueOf(userId));
        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(userId, null);
        taskParamDto.setUserName(userDto.getName());

        R<TaskResultDto> re = CoreHttpUtil.queryTask(taskParamDto.getTaskId(), userId);
        if (!re.isOk()) {
            return R.fail(re.getMsg());
        }
        TaskResultDto taskResultDto = re.getData();

        String nodeId = taskResultDto.getNodeId();
        String flowId = taskResultDto.getFlowId();
        Node node = paramDataService.getNode(flowId, nodeId).getData();
        if (node != null) {
            Integer type = node.getType();
            if (type != NodeTypeEnum.HANDLE.getValue().intValue()) {
                return R.fail("非办理节点");
            }
        }
        Map<String, Object> paramMap = taskParamDto.getParamMap();
        if (taskParamDto.getApproveResult()) {
            //审批通过的才判断变量是否修改了
            //查询当前流程关联的表单
            R r = diffVariables(taskParamDto.getTaskId(), flowId, paramMap, taskResultDto.getProcessInstanceId(), userId);
            if (!r.isOk()) {
                return r;
            }

        }

        R r = CoreHttpUtil.handleTask(taskParamDto);

        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }

        //保存最新的表单配置
        //保存表单数据
        ParamDataDto paramDataDto = new ParamDataDto();
        paramDataDto.setParamGroupKey(FlyFlowConstant.VariableKey.PROCESSINSTANCE_FORM);
        paramDataDto.setParamKey(taskResultDto.getProcessInstanceId());
        paramDataDto.setData(JsonUtil.toJSONString(taskParamDto.getFormList()));
        paramDataDto.setTenantId(TenantUtil.get());

        paramDataService.saveOrUpdateParamData(paramDataDto);
        //完成任务了 判断如果没有发起人部门id 修改主部门id 主要是子流程的问题
        String mainDeptId = MapUtil.getStr(paramMap, FlyFlowConstant.VariableKey.START_USER_MAIN_DEPTID_KEY);
        if (StrUtil.isNotBlank(mainDeptId)) {


            processInstanceRecordService.lambdaUpdate()
                    .eq(ProcessInstanceRecord::getProcessInstanceId, taskResultDto.getProcessInstanceId())
                    .set(ProcessInstanceRecord::getMainDeptId, mainDeptId)
                    .isNull(ProcessInstanceRecord::getMainDeptId)
                    .update(new ProcessInstanceRecord());

        }


        processInstanceOperRecordService.saveRecord(userId, taskParamDto, OperTypeEnum.HANDLE.getValue(), "办理任务");


        return R.success();
    }

    /**
     * 完成抢单任务
     *
     * @param taskParamDto
     * @return
     */
    @Lock4j(keys = {"#taskParamDto.processInstanceId"}, expire = 60000, acquireTimeout = 60000)
    @Override
    public R completeClaimTask(TaskParamDto taskParamDto) {
        String userId = UserUtil.getCurrentUserId();
        taskParamDto.setUserId(String.valueOf(userId));
        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(userId, null);
        taskParamDto.setUserName(userDto.getName());

        R<TaskResultDto> re = CoreHttpUtil.queryTask(taskParamDto.getTaskId(), userId);
        if (!re.isOk()) {
            return R.fail(re.getMsg());
        }
        TaskResultDto taskResultDto = re.getData();

        String nodeId = taskResultDto.getNodeId();
        String flowId = taskResultDto.getFlowId();
        Node node = paramDataService.getNode(flowId, nodeId).getData();
        if (node != null) {
            Integer type = node.getType();
            if (type != NodeTypeEnum.CLAIM.getValue().intValue()) {
                return R.fail("非抢单节点");
            }
        }
        Map<String, Object> paramMap = taskParamDto.getParamMap();
        if (taskParamDto.getApproveResult()) {
            //审批通过的才判断变量是否修改了
            //查询当前流程关联的表单
            R r = diffVariables(taskParamDto.getTaskId(), flowId, paramMap, taskResultDto.getProcessInstanceId(), userId);
            if (!r.isOk()) {
                return r;
            }

        }

        R r = CoreHttpUtil.completeClaimTask(taskParamDto);

        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }

        //保存最新的表单配置
        //保存表单数据
        ParamDataDto paramDataDto = new ParamDataDto();
        paramDataDto.setParamGroupKey(FlyFlowConstant.VariableKey.PROCESSINSTANCE_FORM);
        paramDataDto.setParamKey(taskResultDto.getProcessInstanceId());
        paramDataDto.setData(JsonUtil.toJSONString(taskParamDto.getFormList()));
        paramDataDto.setTenantId(TenantUtil.get());

        paramDataService.saveOrUpdateParamData(paramDataDto);

        //完成任务了 判断如果没有发起人部门id 修改主部门id 主要是子流程的问题
        String mainDeptId = MapUtil.getStr(paramMap, FlyFlowConstant.VariableKey.START_USER_MAIN_DEPTID_KEY);
        if (StrUtil.isNotBlank(mainDeptId)) {


            processInstanceRecordService.lambdaUpdate()
                    .eq(ProcessInstanceRecord::getProcessInstanceId, taskResultDto.getProcessInstanceId())
                    .set(ProcessInstanceRecord::getMainDeptId, mainDeptId)
                    .isNull(ProcessInstanceRecord::getMainDeptId)
                    .update(new ProcessInstanceRecord());

        }


        processInstanceOperRecordService.saveRecord(userId, taskParamDto, OperTypeEnum.COMPLETE_CLAIM_TASK.getValue(), "完成抢单任务");


        return R.success();
    }

    /**
     * 抢单
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R claimTask(TaskParamDto taskParamDto) {
        String userId = UserUtil.getCurrentUserId();
        taskParamDto.setUserId(userId);

        String taskId = taskParamDto.getTaskId();
        TaskResultDto taskResultDto = CoreHttpUtil.queryTask(taskId, null).getData();
        taskParamDto.setProcessInstanceId(taskResultDto.getProcessInstanceId());



        R r = CoreHttpUtil.claimTask(taskParamDto);
        if(r.isOk()){
            processInstanceOperRecordService.saveRecord(userId, taskParamDto, OperTypeEnum.CLAIM.getValue(), "抢单成功");

        }
        return r;
    }

    /**
     * 退单
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R unclaimTask(TaskParamDto taskParamDto) {
        String userId = UserUtil.getCurrentUserId();
        taskParamDto.setUserId(userId);



        R r = CoreHttpUtil.unclaimTask(taskParamDto);
        if(r.isOk()){
            processInstanceOperRecordService.saveRecord(userId, taskParamDto, OperTypeEnum.UN_CLAIM.getValue(), "退单成功");
        }
        return r;
    }

    /**
     * 完成签署合同任务
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @SneakyThrows
    @Override
    public R completeSignContractTask(TaskParamDto taskParamDto) {
        //判断签署顺序
        String userId = UserUtil.getCurrentUserId();


        TaskResultDto taskResultDto = CoreHttpUtil.queryTask(taskParamDto.getTaskId(), userId).getData();
        String processInstanceId = taskResultDto.getProcessInstanceId();
        String nodeId = taskResultDto.getNodeId();

        String redisKey = StrUtil.format(FlyFlowConstant.RedisKeyClass.SIGN_CONTRACT_KEY, processInstanceId, nodeId, taskResultDto.getFlowUniqueId());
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
                UserDto userDto = ApiStrategyFactory.getStrategy().getUser(userId, null);

                String subject = "C=CN,ST=山东,L=青岛,O=飞驰工作流 CA,OU=技术部,CN=FLYFLOW@" + userDto.getName();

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


        R r = CoreHttpUtil.completeSignContractTask(taskParamDto);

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
        String userId = UserUtil.getCurrentUserId();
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
        if (node.getType() != NodeTypeEnum.SIGN_CONTRACT.getValue().intValue()) {
            return R.fail("非合同节点，不能查询");
        }

        SignContractNode signContractNode = (SignContractNode) node;

        //判断是否来自上传
        Boolean fileFromUpload = signContractNode.getFileFromUpload();

        String url = null;

        List<UploadValue> fileList = signContractNode.getFileList();

        if (!fileFromUpload) {
            String s = HttpUtil.flowExtenstionHttpRequest(signContractNode.getFileFromRemoteSetting(), taskResultDto.getVariableAll(),
                    taskResultDto.getFlowId(),
                    taskResultDto.getProcessInstanceId(), null, null, null, TenantUtil.get(), null, null);
            if (StrUtil.isBlank(s)) {
                return R.fail("获取合同失败，请联系管理员");
            }
            SignContractInfoDto signContractInfoDto = JsonUtil.parseObject(s, SignContractInfoDto.class);
            url = signContractInfoDto.getUrl();
        } else {
            url = fileList.get(0).getUrl();
        }


        String processInstanceId = taskResultDto.getProcessInstanceId();

        String redisKey = StrUtil.format(FlyFlowConstant.RedisKeyClass.SIGN_CONTRACT_KEY, processInstanceId, nodeId, flowUniqueId);

        Set range = redisTemplate.opsForZSet().rangeByScoreWithScores(redisKey, 0, Long.MAX_VALUE);
        if (signContractNode.getSignType().intValue() == FlyFlowConstant.SignContractSignTypeClass.DIFFERENT_FILE) {
            //每个人不同文件

            SignContractInfoDto signContractInfoDto = new SignContractInfoDto();
            signContractInfoDto.setUrl(url);
//            signContractInfoDto.setImgUrlList(PdfUtil.toImgUrlList(url));
            signContractInfoDto.setIndex(range.size());
            signContractInfoDto.setRefuseAble(signContractNode.getRefuseAble());
            return R.success(signContractInfoDto);
        }


        if (range.isEmpty()) {
            SignContractInfoDto signContractInfoDto = new SignContractInfoDto();
            signContractInfoDto.setUrl(url);
//            signContractInfoDto.setImgUrlList(PdfUtil.toImgUrlList(url));


            signContractInfoDto.setIndex(0);
            signContractInfoDto.setRefuseAble(signContractNode.getRefuseAble());
            return R.success(signContractInfoDto);
        }
        for (Object o : range) {
            DefaultTypedTuple<String> v = (DefaultTypedTuple<String>) o;
            String value = v.getValue();

            SignContractInfoDto signContractInfoDto = new SignContractInfoDto();
            signContractInfoDto.setUrl(value);
//            signContractInfoDto.setImgUrlList(PdfUtil.toImgUrlList(value));


            signContractInfoDto.setIndex(Convert.toInt(v.getScore()));
            signContractInfoDto.setRefuseAble(signContractNode.getRefuseAble());

            return R.success(signContractInfoDto);
        }
        SignContractInfoDto signContractInfoDto = new SignContractInfoDto();
        signContractInfoDto.setUrl(url);
//        signContractInfoDto.setImgUrlList(PdfUtil.toImgUrlList(url));


        signContractInfoDto.setIndex(0);
        signContractInfoDto.setRefuseAble(signContractNode.getRefuseAble());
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


        taskParamDto.setUserId(UserUtil.getCurrentUserId());
        UserDto user = ApiStrategyFactory.getStrategy().getUser(taskParamDto.getTargetUserId(), null);
        taskParamDto.setTargetUserName(user.getName());

        R r = CoreHttpUtil.delegateTask(taskParamDto);

        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }
        //成功了 处理节点

        processInstanceOperRecordService.saveRecord(UserUtil.getCurrentUserId(), taskParamDto,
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
        taskParamDto.setUserId(UserUtil.getCurrentUserId());
        R r = CoreHttpUtil.resolveTask(taskParamDto);

        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }

        processInstanceOperRecordService.saveRecord(UserUtil.getCurrentUserId(), taskParamDto,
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
        taskParamDto.setUserId(UserUtil.getCurrentUserId());
        UserDto user = ApiStrategyFactory.getStrategy().getUser(taskParamDto.getTargetUserId(), null);
        taskParamDto.setTargetUserName(user.getName());
        R r = CoreHttpUtil.setAssignee(taskParamDto);
        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }


        processInstanceOperRecordService.saveRecord(UserUtil.getCurrentUserId(), taskParamDto,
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
        taskParamDto.setUserId(UserUtil.getCurrentUserId());

        List<String> targetUserIdList = taskParamDto.getTargetUserIdList();
        //判断当前用户是否已经存在了
        String taskId = taskParamDto.getTaskId();

        {
            ProcessInstanceAssignUserRecord processInstanceAssignUserRecord = processNodeRecordAssignUserService.lambdaQuery()
                    .eq(ProcessInstanceAssignUserRecord::getTaskId, taskId)
                    .eq(ProcessInstanceAssignUserRecord::getUserId, UserUtil.getCurrentUserId())
                    .orderByDesc(ProcessInstanceAssignUserRecord::getCreateTime).list().get(0);
            //查询未执行的人员--待办人员
            R<List<TaskDto>> listR = CoreHttpUtil.queryTaskAssignee(processInstanceAssignUserRecord.getNodeId(),
                    processInstanceAssignUserRecord.getProcessInstanceId(), null,
                    processInstanceAssignUserRecord.getParentExecutionId());
            if (!listR.isOk()) {
                return R.fail(listR.getMsg());
            }
            List<TaskDto> taskDtoList = listR.getData();
            //过滤一下要减签的
            List<TaskDto> collect =
                    taskDtoList.stream().filter(w -> targetUserIdList.contains(w.getAssign())).collect(Collectors.toList());


            if (CollUtil.isNotEmpty(collect)) {
                Set<String> uidSet = collect.stream().map(TaskDto::getAssign).collect(Collectors.toSet());

                List<String> userNameList = new ArrayList<>();


                Map<String, UserDto> userDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(uidSet);

                for (String s : uidSet) {
                    UserDto user = userDtoMap.get(s);
                    userNameList.add(user.getName());
                }
                return R.fail(StrUtil.format("{}，已经是该任务执行人，不能被加签", CollUtil.join(userNameList, ",")));
            }

        }
        List<String> targetUserNameList = new ArrayList<>();

        Map<String, UserDto> userDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(CollUtil.newHashSet(targetUserIdList));

        for (String s : targetUserIdList) {
            UserDto user = userDtoMap.get(s);
            targetUserNameList.add(user.getName());
        }
        taskParamDto.setTargetUserNameList(targetUserNameList);

        R r = CoreHttpUtil.addAssignee(taskParamDto);

        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }


        processInstanceOperRecordService.saveRecord(UserUtil.getCurrentUserId(), taskParamDto,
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
        taskParamDto.setUserId(UserUtil.getCurrentUserId());

        List<String> targetUserIdList = taskParamDto.getTargetUserIdList();
        if (targetUserIdList.contains(UserUtil.getCurrentUserId())) {
            return R.fail("不能删除当前用户");
        }
        //判断当前用户是否已经存在了
        String taskId = taskParamDto.getTaskId();


        {
            ProcessInstanceAssignUserRecord processInstanceAssignUserRecord = processNodeRecordAssignUserService.lambdaQuery()
                    .eq(ProcessInstanceAssignUserRecord::getTaskId, taskId)
                    .eq(ProcessInstanceAssignUserRecord::getUserId, UserUtil.getCurrentUserId())
                    .orderByDesc(ProcessInstanceAssignUserRecord::getCreateTime).list().get(0);

            //查询未执行的人员--待办人员
            R<List<TaskDto>> listR = CoreHttpUtil.queryTaskAssignee(processInstanceAssignUserRecord.getNodeId(),
                    processInstanceAssignUserRecord.getProcessInstanceId(), null, processInstanceAssignUserRecord.getParentExecutionId());
            if (!listR.isOk()) {
                return R.fail(listR.getMsg());
            }
            List<TaskDto> taskDtoList = listR.getData();
            //过滤一下要减签的
            List<TaskDto> collect =
                    taskDtoList.stream().filter(w -> targetUserIdList.contains(w.getAssign())).collect(Collectors.toList());


            if (collect.size() != targetUserIdList.size()) {
                List<String> userNameList = new ArrayList<>();


                Map<String, UserDto> userDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(CollUtil.newHashSet(targetUserIdList));


                for (String s : targetUserIdList) {
                    boolean b = collect.stream().anyMatch(w -> StrUtil.equals(w.getAssign(), s));
                    if (b) {
                        continue;
                    }
                    UserDto user = userDtoMap.get(s);
                    userNameList.add(user.getName());
                }

                return R.fail(StrUtil.format("用户：{}的任务非进行中，不能减签", CollUtil.join(userNameList, ",")));
            }

            List<String> executionIdList = collect.stream().map(TaskDto::getExecutionId).collect(Collectors.toList());

            taskParamDto.setTargetExecutionIdList(executionIdList);
        }
        List<String> targetUserNameList = new ArrayList<>();

        Map<String, UserDto> userDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(CollUtil.newHashSet(targetUserIdList));


        for (String s : targetUserIdList) {
            UserDto user = userDtoMap.get(s);
            targetUserNameList.add(user.getName());
        }
        taskParamDto.setTargetUserNameList(targetUserNameList);

        R r = CoreHttpUtil.delAssignee(taskParamDto);

        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }

        processInstanceOperRecordService.saveRecord(UserUtil.getCurrentUserId(), taskParamDto,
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
        taskParamDto.setUserId(UserUtil.getCurrentUserId());
        R r = CoreHttpUtil.reject(taskParamDto);

        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }


        processInstanceOperRecordService.saveRecord(UserUtil.getCurrentUserId(), taskParamDto,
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
        String currentUserId = UserUtil.getCurrentUserId();

        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(currentUserId, null);

        taskParamDto.setUserId(currentUserId);
        taskParamDto.setUserName(userDto.getName());

        String executionId = taskParamDto.getExecutionId();

        String processInstanceId = taskParamDto.getProcessInstanceId();

        //判断流程是否进行中
        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.lambdaQuery()
                .eq(ProcessInstanceRecord::getProcessInstanceId, processInstanceId)
                .eq(ProcessInstanceRecord::getStatus, ProcessInstanceRecordStatusEnum.JXZ.getValue())
                .one();
        if (processInstanceRecord == null) {
            return R.fail("流程已结束，不能撤回了");
        }


        //找到任务列表 这里有多个 是因为可能存在转办 委派 这样是同一个执行id 只是不同的人而已
        ProcessInstanceAssignUserRecord processInstanceAssignUserRecord = processInstanceAssignUserRecordService.lambdaQuery().eq(ProcessInstanceAssignUserRecord::getExecutionId,
                        executionId)
                .list().get(0);


        //已经完成的节点--用户已办任务节点
        ProcessInstanceNodeRecord processInstanceNodeRecord = processInstanceNodeRecordService.lambdaQuery()
                .eq(ProcessInstanceNodeRecord::getProcessInstanceId, processInstanceId)
                .eq(ProcessInstanceNodeRecord::getExecutionId, processInstanceAssignUserRecord.getParentExecutionId())
                .one();
        //如果节点还是在进行中 则应该是从当前节点把任务撤销 不是撤回节点
        if (processInstanceNodeRecord.getStatus() == ProcessInstanceNodeRecordStatusEnum.JXZ.getValue().intValue()) {

            R r = CoreHttpUtil.revokeAtCurrentNode(taskParamDto);

            if (!r.isOk()) {
                return R.fail(r.getMsg());
            }
            processInstanceOperRecordService.saveRecord(currentUserId, taskParamDto,
                    OperTypeEnum.REVOKE.getValue(), "撤回任务");
            return r;

        }

        //查询下级的节点
        NextNodeQueryVO nodeQueryVO = cc.flyflow.biz.utils.NodeUtil.queryNextNode(processInstanceNodeRecord.getProcessInstanceId(),
                processInstanceNodeRecord.getNodeId(), processInstanceNodeRecord.getStartTime());
        List<ProcessInstanceNodeRecord> processInstanceNodeRecordList = nodeQueryVO.getProcessInstanceNodeRecordList();
        if (CollUtil.isEmpty(processInstanceNodeRecordList)) {
            return R.fail("未找到下级节点，不能撤回");
        }
        for (ProcessInstanceNodeRecord instanceNodeRecord : processInstanceNodeRecordList) {
            //如果不是用户任务 直接不能撤回
            Integer nodeType = instanceNodeRecord.getNodeType();
            if (nodeType != NodeTypeEnum.APPROVAL.getValue().intValue() && nodeType != NodeTypeEnum.HANDLE.getValue().intValue()) {
                return R.fail("下级节点非审批/办理节点，不能撤回");
            }
            //判断是否进行中
            if (instanceNodeRecord.getStatus() != ProcessInstanceNodeRecordStatusEnum.JXZ.getValue().intValue()) {
                return R.fail("审批节点已完成，不能撤回");
            }
        }
        //找到要撤回的节点id
        //如果是从网关里撤回，id就是网关id 否则就是节点id


        //节点的执行id
        List<String> executionIdList = processInstanceNodeRecordList.stream().map(ProcessInstanceNodeRecord::getExecutionId).collect(Collectors.toList());

        //根据节点的执行id 找到任务的执行id
        List<ProcessInstanceAssignUserRecord> processInstanceAssignUserRecordList = processInstanceAssignUserRecordService.lambdaQuery()
                .eq(ProcessInstanceAssignUserRecord::getProcessInstanceId, processInstanceId)
                .in(ProcessInstanceAssignUserRecord::getParentExecutionId, executionIdList)
                .list();
        List<String> taskIdList = processInstanceAssignUserRecordList.stream().map(ProcessInstanceAssignUserRecord::getTaskId).collect(Collectors.toList());

        List<String> nodeIdList = processInstanceNodeRecordList.stream().map(ProcessInstanceNodeRecord::getNodeId).collect(Collectors.toList());

        taskParamDto.setTargetNodeId(processInstanceNodeRecord.getNodeId());
        taskParamDto.setNodeIdList(nodeIdList);
        taskParamDto.setTaskIdList(taskIdList);
        if (!nodeQueryVO.getContainGateway()) {
            taskParamDto.setNodeId(nodeQueryVO.getProcessInstanceNodeRecordList().get(0).getNodeId());
        } else {
            taskParamDto.setNodeId(nodeQueryVO.getGatewayId());
        }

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
    @Transactional
    @Override
    public R setAssigneeByAdmin(AdminHandOverDto adminHandOverDto) {
        String userId = UserUtil.getCurrentUserId();

        UserDto u = ApiStrategyFactory.getStrategy().getUser(userId, null);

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
        String userId = UserUtil.getCurrentUserId();
        R<TaskResultDto> r = CoreHttpUtil.queryTask(taskId, userId);
        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }
        TaskResultDto taskResultDto = r.getData();
        String flowId = taskResultDto.getFlowId();
        String nodeId = taskResultDto.getNodeId();

        Node node = paramDataService.getNode(flowId, nodeId).getData();
        Dict set = Dict.create()
                .set("nodeType", node.getType())
                .set("processInstanceId", taskResultDto.getProcessInstanceId())
                .set("flowId", taskResultDto.getFlowId())
                .set("currentTask", taskResultDto.getCurrentTask());

        return R.success(set);
    }
}
