package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.constants.ProcessInstanceAssignUserRecordStatusEnum;
import cc.flyflow.biz.entity.ProcessInstanceAssignUserRecord;
import cc.flyflow.biz.mapper.ProcessInstanceAssignUserRecordMapper;
import cc.flyflow.biz.service.IProcessClearService;
import cc.flyflow.biz.service.IProcessInstanceAssignUserRecordService;
import cc.flyflow.outer.api.dto.ProcessInstanceAssignUserRecordParamDto;
import cc.flyflow.outer.api.dto.R;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 流程节点记录-执行人 服务实现类
 * </p>
 *
 * @author xiaoge
 * @since 2023-05-10
 */
@Slf4j
@Service
public class ProcessInstanceAssignUserRecordServiceImpl extends ServiceImpl<ProcessInstanceAssignUserRecordMapper, ProcessInstanceAssignUserRecord>
        implements IProcessInstanceAssignUserRecordService, IProcessClearService {

    /**
     * 设置执行人
     *
     * @param processInstanceAssignUserRecordParamDto
     * @return
     */
    @Override
    public R createTaskEvent(ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto) {
        {

            //在委派或者转办时 会有一个任务 不同的执行人 所以要更新状态为从进行中为已结束
            this.updateChain()
                    .eq(ProcessInstanceAssignUserRecord::getTaskId, processInstanceAssignUserRecordParamDto.getTaskId())
                    .eq(ProcessInstanceAssignUserRecord::getExecutionId, processInstanceAssignUserRecordParamDto.getExecutionId())
                    .eq(ProcessInstanceAssignUserRecord::getStatus, ProcessInstanceAssignUserRecordStatusEnum.JXZ.getValue())
                    .set(ProcessInstanceAssignUserRecord::getStatus,
                            ProcessInstanceAssignUserRecordStatusEnum.YJS.getValue())
                    .set(ProcessInstanceAssignUserRecord::getTaskType,
                            processInstanceAssignUserRecordParamDto.getTaskType())
                    .set(ProcessInstanceAssignUserRecord::getEndTime, new Date())
                    .update();
        }

        //新增一条数据
        //如果是抢单之后的退单 则没有用户id
        if (StrUtil.isNotBlank(processInstanceAssignUserRecordParamDto.getUserId())) {
            ProcessInstanceAssignUserRecord processInstanceAssignUserRecord = BeanUtil.copyProperties(processInstanceAssignUserRecordParamDto, ProcessInstanceAssignUserRecord.class);
            processInstanceAssignUserRecord.setStartTime(new Date());
            processInstanceAssignUserRecord.setStatus(ProcessInstanceAssignUserRecordStatusEnum.JXZ.getValue());
            processInstanceAssignUserRecord.setTaskType("");
            this.save(processInstanceAssignUserRecord);
        } else {
            //没有用户--说明退单了 删除该任务
            this
                    .remove(QueryWrapper.create().eq(ProcessInstanceAssignUserRecord::getTaskId,
                            processInstanceAssignUserRecordParamDto.getTaskId()));
        }


        return R.success();
    }

    /**
     * 添加一个取消的任务--主要场景是节点审批人和发起人一致 不处理 但是要显示
     *
     * @param processInstanceAssignUserRecordParamDto
     * @return
     */
    @Override
    public R addCanceledTask(ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto) {
        ProcessInstanceAssignUserRecord processInstanceAssignUserRecord = BeanUtil.copyProperties(processInstanceAssignUserRecordParamDto, ProcessInstanceAssignUserRecord.class);
        processInstanceAssignUserRecord.setStartTime(new Date());
        processInstanceAssignUserRecord.setEndTime(new Date());
        processInstanceAssignUserRecord.setStatus(ProcessInstanceAssignUserRecordStatusEnum.WCL.getValue());
        processInstanceAssignUserRecord.setTaskType("");
        this.save(processInstanceAssignUserRecord);


        return R.success();
    }

    /**
     * 任务完成通知
     *
     * @param processInstanceAssignUserRecordParamDto
     * @return
     */
    @Override
    public R taskCompletedEvent(ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto) {
        this.updateChain()
                .eq(ProcessInstanceAssignUserRecord::getTaskId, processInstanceAssignUserRecordParamDto.getTaskId())
                .eq(ProcessInstanceAssignUserRecord::getUserId, processInstanceAssignUserRecordParamDto.getUserId())
                .eq(ProcessInstanceAssignUserRecord::getProcessInstanceId, processInstanceAssignUserRecordParamDto.getProcessInstanceId())
                .eq(ProcessInstanceAssignUserRecord::getStatus, ProcessInstanceAssignUserRecordStatusEnum.JXZ.getValue())

                .set(ProcessInstanceAssignUserRecord::getStatus,
                        ProcessInstanceAssignUserRecordStatusEnum.YJS.getValue(), !processInstanceAssignUserRecordParamDto.getAuto())
                .set(ProcessInstanceAssignUserRecord::getStatus,
                        ProcessInstanceAssignUserRecordStatusEnum.WCL.getValue(), processInstanceAssignUserRecordParamDto.getAuto())
                .set(ProcessInstanceAssignUserRecord::getEndTime, new Date())
                .set(ProcessInstanceAssignUserRecord::getData, processInstanceAssignUserRecordParamDto.getData())
                .set(ProcessInstanceAssignUserRecord::getLocalData, processInstanceAssignUserRecordParamDto.getLocalData())
                .set(ProcessInstanceAssignUserRecord::getTaskType, processInstanceAssignUserRecordParamDto.getTaskType())
                .set(ProcessInstanceAssignUserRecord::getAuto, processInstanceAssignUserRecordParamDto.getAuto())
                .update();


        return R.success();
    }

    /**
     * 任务结束
     *
     * @param processInstanceAssignUserRecordParamDto
     * @return
     */
    @Override
    public R taskEndEvent(ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto) {
        ProcessInstanceAssignUserRecord processInstanceAssignUserRecord = this.getOne(QueryWrapper.create()
                .eq(ProcessInstanceAssignUserRecord::getTaskId, processInstanceAssignUserRecordParamDto.getTaskId())
                .eq(ProcessInstanceAssignUserRecord::getUserId, processInstanceAssignUserRecordParamDto.getUserId())
                .eq(ProcessInstanceAssignUserRecord::getProcessInstanceId, processInstanceAssignUserRecordParamDto.getProcessInstanceId())
                .eq(ProcessInstanceAssignUserRecord::getStatus,
                        ProcessInstanceAssignUserRecordStatusEnum.JXZ.getValue()));
        if (processInstanceAssignUserRecord != null) {
            processInstanceAssignUserRecord.setStatus(ProcessInstanceAssignUserRecordStatusEnum.WCL.getValue());
            processInstanceAssignUserRecord.setEndTime(new Date());
            processInstanceAssignUserRecord.setData(processInstanceAssignUserRecordParamDto.getData());
            processInstanceAssignUserRecord.setLocalData(processInstanceAssignUserRecordParamDto.getLocalData());
            processInstanceAssignUserRecord.setTaskType(processInstanceAssignUserRecordParamDto.getTaskType());
            this.updateById(processInstanceAssignUserRecord);
        }

        return R.success();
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

        TenantManager.withoutTenantCondition(() -> {
            this

                    .remove(QueryWrapper.create().in(ProcessInstanceAssignUserRecord::getFlowId, flowIdList, CollUtil.isNotEmpty(flowIdList))
                            .in(ProcessInstanceAssignUserRecord::getProcessInstanceId, processInstanceIdList, CollUtil.isNotEmpty(processInstanceIdList))
                            .eq(ProcessInstanceAssignUserRecord::getProcessTenantId, tenantId));
        });


    }
}
