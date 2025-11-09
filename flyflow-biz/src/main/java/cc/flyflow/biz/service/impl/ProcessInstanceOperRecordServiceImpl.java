package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.convert.ProcessInstanceOperRecordConvert;
import cc.flyflow.biz.entity.ProcessInstanceOperRecord;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.mapper.ProcessInstanceOperRecordMapper;
import cc.flyflow.biz.service.IProcessClearService;
import cc.flyflow.biz.service.IProcessInstanceNodeRecordService;
import cc.flyflow.biz.service.IProcessInstanceOperRecordService;
import cc.flyflow.biz.service.IProcessInstanceRecordService;
import cc.flyflow.biz.utils.CoreHttpUtil;
import cc.flyflow.biz.vo.apilog.ProcessInstanceOperRecordResultVO;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.constants.IBaseEnum;
import cc.flyflow.outer.api.constants.OperTypeEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.TaskParamDto;
import cc.flyflow.outer.api.dto.TaskResultDto;
import cc.flyflow.outer.api.dto.form.UploadValue;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.text.CharSequenceUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.START_NODE;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-11-03 17:46
 */
@Service
@Slf4j
public class ProcessInstanceOperRecordServiceImpl extends ServiceImpl<ProcessInstanceOperRecordMapper, ProcessInstanceOperRecord>
        implements IProcessInstanceOperRecordService, IProcessClearService {

    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;

    @Resource
    private IProcessInstanceNodeRecordService processInstanceNodeRecordService;

    @Resource
    private ProcessInstanceOperRecordConvert processInstanceOperRecordConvert;

    /**
     * 保存记录
     *
     * @param userId
     * @param taskParamDto
     * @param operType
     * @param desc
     * @param processTenantId
     * @return
     */
    @Override
    public R<Object> saveRecord(String userId, TaskParamDto taskParamDto, String operType, String desc, String processTenantId) {
        UserDto user = ApiStrategyFactory.getStrategy().getUser(userId, TenantUtil.get());

        ProcessInstanceOperRecord processInstanceOperRecord = new ProcessInstanceOperRecord();
        processInstanceOperRecord.setUserId(userId);
        processInstanceOperRecord.setProcessInstanceId(taskParamDto.getProcessInstanceId());
        processInstanceOperRecord.setComment(taskParamDto.getApproveDesc());
        processInstanceOperRecord.setTitle(desc);

        R<TaskResultDto> taskResultDtoR = CoreHttpUtil.queryTask(taskParamDto.getTaskId(), null, processTenantId);
        if (!taskResultDtoR.isOk()) {
            return R.fail(taskResultDtoR.getMsg());
        }

        TaskResultDto taskResultDto = taskResultDtoR.getData();

        Assert.notBlank(Convert.toStr(taskResultDto.getNodeUniqueId()));


        processInstanceOperRecord.setNodeId(taskResultDto.getNodeId());
        processInstanceOperRecord.setMainNodeId(taskResultDto.getMainNodeId());
        processInstanceOperRecord.setNodeName(taskResultDto.getNodeName());
        processInstanceOperRecord.setFlowId(taskResultDto.getFlowId());
        processInstanceOperRecord.setContractUrl(taskParamDto.getContractUrl());

        List<UploadValue> approveImageList = taskParamDto.getApproveImageList();
        List<UploadValue> approveFileList = taskParamDto.getApproveFileList();


        processInstanceOperRecord.setImageList(JsonUtil.toJSONString(approveImageList));
        processInstanceOperRecord.setFileList(JsonUtil.toJSONString(approveFileList));

        processInstanceOperRecord.setOperType(operType);
        processInstanceOperRecord.setTenantId(TenantUtil.get());
        processInstanceOperRecord.setProcessTenantId(CharSequenceUtil.blankToDefault(processTenantId, TenantUtil.get()));
        processInstanceOperRecord.setOperDesc(CharSequenceUtil.format("{}[{}] / {} / {} / {} / {} / {} ", user.getName(),
                userId,
                taskResultDto.getNodeName(), DateUtil.formatDateTime(new Date()), desc,
                IBaseEnum.getLabelByValue(operType, OperTypeEnum.class),
                CharSequenceUtil.blankToDefault(taskParamDto.getApproveDesc()
                        , "")

        ));
        String signUrl = taskParamDto.getSignUrl();
        processInstanceOperRecord.setSignUrl(signUrl);
        processInstanceOperRecord.setTaskId(taskParamDto.getTaskId());

        this.save(processInstanceOperRecord);
        return R.success();
    }

    /**
     * 撤销流程
     *
     * @param userId
     * @param processInstanceId
     * @return
     */
    @Override
    public R<Object> saveCancelProcessRecord(String userId, String processInstanceId) {


        ProcessInstanceRecord processInstanceRecord =
                processInstanceRecordService.getByProcessInstanceIdWithoutLargeData(processInstanceId);


        UserDto user = ApiStrategyFactory.getStrategy().getUser(userId, null);

        ProcessInstanceOperRecord processInstanceOperRecord = new ProcessInstanceOperRecord();
        processInstanceOperRecord.setUserId(userId);
        processInstanceOperRecord.setTenantId(TenantUtil.get());
        processInstanceOperRecord.setProcessInstanceId(processInstanceId);
        processInstanceOperRecord.setFlowId(processInstanceRecord.getFlowId());


        processInstanceOperRecord.setOperType(OperTypeEnum.CANCEL.getValue());
        processInstanceOperRecord.setOperDesc(CharSequenceUtil.format("{}[{}] / {} / {} / {} /", user.getName(),
                userId,
               DateUtil.formatDateTime(new Date()), "撤销流程",
                OperTypeEnum.CANCEL.getLabel()

        ));


        this.save(processInstanceOperRecord);
        return R.success();
    }

    /**
     * 管理员撤销流程
     *
     * @param userId
     * @param processInstanceId
     * @param reason
     * @return
     */
    @Override
    public R<Object> saveAdminCancelProcessRecord(String userId, String processInstanceId, String reason) {

        ProcessInstanceRecord processInstanceRecord =
                processInstanceRecordService.getByProcessInstanceIdWithoutLargeData(processInstanceId);


        UserDto user = ApiStrategyFactory.getStrategy().getUser(userId, null);

        ProcessInstanceOperRecord processInstanceOperRecord = new ProcessInstanceOperRecord();
        processInstanceOperRecord.setUserId(userId);
        processInstanceOperRecord.setTenantId(TenantUtil.get());
        processInstanceOperRecord.setProcessInstanceId(processInstanceId);
        processInstanceOperRecord.setFlowId(processInstanceRecord.getFlowId());
        processInstanceOperRecord.setComment(reason);

        processInstanceOperRecord.setOperType(OperTypeEnum.ADMIN_CANCEL.getValue());
        processInstanceOperRecord.setOperDesc(CharSequenceUtil.format("{}[{}] /   {} / {}  / {}", user.getName(),
                userId,
                 DateUtil.formatDateTime(new Date()), "管理员撤销流程",
               reason

        ));


        this.save(processInstanceOperRecord);
        return R.success();
    }

    /**
     * 发起流程
     *
     * @param userId
     * @param processInstanceId
     * @param flowId
     * @return
     */
    @Override
    public R<Object> saveStartProcessRecord(String userId, String processInstanceId, String flowId) {

        UserDto user = ApiStrategyFactory.getStrategy().getUser(userId, null);

        ProcessInstanceOperRecord processInstanceOperRecord = new ProcessInstanceOperRecord();
        processInstanceOperRecord.setUserId(userId);
        processInstanceOperRecord.setProcessInstanceId(processInstanceId);
        processInstanceOperRecord.setFlowId(flowId);
        processInstanceOperRecord.setNodeId(START_NODE);
        processInstanceOperRecord.setMainNodeId(START_NODE);
        processInstanceOperRecord.setProcessTenantId(TenantUtil.get());
        processInstanceOperRecord.setTenantId(TenantUtil.get());
        processInstanceOperRecord.setNodeName("开始");
        processInstanceOperRecord.setTitle("发起流程");



        processInstanceOperRecord.setOperType(OperTypeEnum.START.getValue());
        processInstanceOperRecord.setOperDesc(CharSequenceUtil.format("{}[{}] / {} / {} / {} / {} / {}", user.getName(),
                userId,
                "开始节点", DateUtil.formatDateTime(new Date()), "发起流程",
                OperTypeEnum.START.getLabel(), ""

        ));


        this.save(processInstanceOperRecord);
        return R.success();
    }

    /**
     * 查询列表
     *
     * @param processInstanceId
     * @return
     */
    @Override
    public R<List<ProcessInstanceOperRecordResultVO> > queryList(String processInstanceId) {


        List<ProcessInstanceOperRecord> list = TenantManager.withoutTenantCondition(() -> this.queryChain().eq(ProcessInstanceOperRecord::getProcessInstanceId, processInstanceId)
                .orderBy(ProcessInstanceOperRecord::getCreateTime, true)
                .list());

        if (CollUtil.isEmpty(list)) {
            return R.success(CollUtil.newArrayList());
        }


        //组装用户数据

        List<ProcessInstanceOperRecordResultVO> dtoList = processInstanceOperRecordConvert.toDtoList(list);


        for (ProcessInstanceOperRecordResultVO processInstanceOperRecordResultVO : dtoList) {
            String userId = processInstanceOperRecordResultVO.getUserId();
            UserDto userDto = ApiStrategyFactory.getStrategy().getUser(userId, processInstanceOperRecordResultVO.getTenantId());
            if (userDto != null) {
                processInstanceOperRecordResultVO.setUserName(userDto.getName());
                processInstanceOperRecordResultVO.setUserAvatarUrl(userDto.getAvatarUrl());
            }
            String labelByValue = IBaseEnum.getLabelByValue(processInstanceOperRecordResultVO.getOperType(), OperTypeEnum.class);
            processInstanceOperRecordResultVO.setOperTypeLabel(labelByValue);
        }

        return R.success(dtoList);
    }

    /**
     * 清理数据
     *
     * @param uniqueId              流程唯一id
     * @param flowIdList            process表 流程id集合
     * @param processIdList         process表的注解id集合
     * @param tenantId              租户id
     * @param processInstanceIdList
     */
    @Override
    public void clearProcess(String uniqueId, List<String> flowIdList, List<String> processIdList, String tenantId, List<String> processInstanceIdList) {

        this

                .remove(QueryWrapper.create().in(ProcessInstanceOperRecord::getFlowId, flowIdList, CollUtil.isNotEmpty(flowIdList))
                        .in(ProcessInstanceOperRecord::getProcessInstanceId,
                                processInstanceIdList, CollUtil.isNotEmpty(processInstanceIdList))
                        .eq(ProcessInstanceOperRecord::getTenantId, tenantId));

    }
}
