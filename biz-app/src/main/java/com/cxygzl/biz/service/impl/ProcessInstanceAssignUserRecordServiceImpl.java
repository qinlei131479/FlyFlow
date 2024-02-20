package com.cxygzl.biz.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxygzl.biz.api.ApiStrategyFactory;
import com.cxygzl.biz.constants.ProcessInstanceAssignUserRecordStatusEnum;
import com.cxygzl.biz.entity.Process;
import com.cxygzl.biz.entity.ProcessInstanceAssignUserRecord;
import com.cxygzl.biz.entity.ProcessInstanceRecord;
import com.cxygzl.biz.mapper.ProcessInstanceAssignUserRecordMapper;
import com.cxygzl.biz.service.IClearService;
import com.cxygzl.biz.service.IProcessInstanceAssignUserRecordService;
import com.cxygzl.biz.service.IProcessInstanceRecordService;
import com.cxygzl.biz.service.IProcessService;
import com.cxygzl.common.dto.ProcessInstanceAssignUserRecordParamDto;
import com.cxygzl.common.dto.R;
import com.cxygzl.common.dto.third.TaskParamDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 流程节点记录-执行人 服务实现类
 * </p>
 *
 * @author cxygzl
 * @since 2023-05-10
 */
@Slf4j
@Service
public class ProcessInstanceAssignUserRecordServiceImpl extends ServiceImpl<ProcessInstanceAssignUserRecordMapper, ProcessInstanceAssignUserRecord>
        implements IProcessInstanceAssignUserRecordService, IClearService {

    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;
    @Resource
    private IProcessService processService;

    /**
     * 设置执行人
     *
     * @param processInstanceAssignUserRecordParamDto
     * @return
     */
    @Override
    public R addAssignUser(ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto) {
        {
            List<ProcessInstanceAssignUserRecord> list = this.lambdaQuery()
                    .eq(ProcessInstanceAssignUserRecord::getTaskId, processInstanceAssignUserRecordParamDto.getTaskId())
                    .eq(ProcessInstanceAssignUserRecord::getExecutionId, processInstanceAssignUserRecordParamDto.getExecutionId())
                    .eq(ProcessInstanceAssignUserRecord::getStatus, ProcessInstanceAssignUserRecordStatusEnum.JXZ.getCode())
                    .orderByDesc(ProcessInstanceAssignUserRecord::getCreateTime)
                    .list();

            if (!list.isEmpty()) {
                ProcessInstanceAssignUserRecord processInstanceAssignUserRecord = list.get(0);
                processInstanceAssignUserRecord.setTaskType(processInstanceAssignUserRecordParamDto.getTaskType());
                processInstanceAssignUserRecord.setStatus(ProcessInstanceAssignUserRecordStatusEnum.YJS.getCode());
                processInstanceAssignUserRecord.setEndTime(new Date());
                this.updateById(processInstanceAssignUserRecord);

                //处理任务
                List<com.cxygzl.common.dto.third.TaskParamDto> taskParamDtoList=new ArrayList<>();
                com.cxygzl.common.dto.third.TaskParamDto taskParamDto = new com.cxygzl.common.dto.third.TaskParamDto();
                taskParamDto.setProcessInstanceId(processInstanceAssignUserRecord.getProcessInstanceId());
                taskParamDto.setUserId(processInstanceAssignUserRecord.getUserId());
                taskParamDto.setTaskId(processInstanceAssignUserRecord.getTaskId());
                taskParamDtoList.add(taskParamDto);
                ApiStrategyFactory.getStrategy().handleTask(taskParamDtoList, processInstanceAssignUserRecord.getTaskType());

            }


        }


        ProcessInstanceAssignUserRecord processInstanceAssignUserRecord = BeanUtil.copyProperties(processInstanceAssignUserRecordParamDto, ProcessInstanceAssignUserRecord.class);
        processInstanceAssignUserRecord.setStartTime(new Date());
        processInstanceAssignUserRecord.setStatus(ProcessInstanceAssignUserRecordStatusEnum.JXZ.getCode());
        processInstanceAssignUserRecord.setTaskType("");
        this.save(processInstanceAssignUserRecord);

        //根据流程实例id获取流程实例
        String processInstanceId = processInstanceAssignUserRecord.getProcessInstanceId();

        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.lambdaQuery()
                .eq(ProcessInstanceRecord::getProcessInstanceId, processInstanceId)
                .eq(ProcessInstanceRecord::getTenantId, processInstanceAssignUserRecord.getTenantId())
                .one();
        //根据流程id获取流程信息
        Process process = processService.getByFlowId(processInstanceRecord.getFlowId());

        //添加待办 通知api接口触发
        com.cxygzl.common.dto.third.TaskParamDto taskParamDto = new TaskParamDto();
        taskParamDto.setProcessInstanceId(processInstanceId);
        taskParamDto.setNodeId(processInstanceAssignUserRecord.getNodeId());
        taskParamDto.setTaskId(processInstanceAssignUserRecord.getTaskId());
        taskParamDto.setUserId(processInstanceAssignUserRecord.getUserId());
        taskParamDto.setFlowId(processInstanceAssignUserRecord.getFlowId());
        taskParamDto.setGroupName(processInstanceRecord.getGroupName());
        taskParamDto.setFlowName(process.getName());
        ApiStrategyFactory.getStrategy().addWaitTask(CollUtil.newArrayList(taskParamDto));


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
        ProcessInstanceAssignUserRecord processInstanceAssignUserRecord = this.lambdaQuery()
                .eq(ProcessInstanceAssignUserRecord::getTaskId, processInstanceAssignUserRecordParamDto.getTaskId())
                .eq(ProcessInstanceAssignUserRecord::getUserId, processInstanceAssignUserRecordParamDto.getUserId())
                .eq(ProcessInstanceAssignUserRecord::getProcessInstanceId, processInstanceAssignUserRecordParamDto.getProcessInstanceId())
                .eq(ProcessInstanceAssignUserRecord::getStatus, ProcessInstanceAssignUserRecordStatusEnum.JXZ.getCode())
                .one();
        processInstanceAssignUserRecord.setStatus(ProcessInstanceAssignUserRecordStatusEnum.YJS.getCode());
        if(processInstanceAssignUserRecordParamDto.getAuto()){
            //自动完成的
            processInstanceAssignUserRecord.setStatus(ProcessInstanceAssignUserRecordStatusEnum.WCL.getCode());

        }
        processInstanceAssignUserRecord.setEndTime(new Date());
        processInstanceAssignUserRecord.setData(processInstanceAssignUserRecordParamDto.getData());
        processInstanceAssignUserRecord.setLocalData(processInstanceAssignUserRecordParamDto.getLocalData());
        processInstanceAssignUserRecord.setTaskType(processInstanceAssignUserRecordParamDto.getTaskType());
        processInstanceAssignUserRecord.setAuto(processInstanceAssignUserRecordParamDto.getAuto());
        this.updateById(processInstanceAssignUserRecord);

        //通知第三方
        com.cxygzl.common.dto.third.TaskParamDto taskParamDto = new com.cxygzl.common.dto.third.TaskParamDto();
        taskParamDto.setProcessInstanceId(processInstanceAssignUserRecord.getProcessInstanceId());
        taskParamDto.setUserId(processInstanceAssignUserRecord.getUserId());
        taskParamDto.setTaskId(processInstanceAssignUserRecord.getTaskId());

        ApiStrategyFactory.getStrategy().handleTask(CollUtil.newArrayList(taskParamDto), processInstanceAssignUserRecord.getTaskType());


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
        ProcessInstanceAssignUserRecord processInstanceAssignUserRecord = this.lambdaQuery()
                .eq(ProcessInstanceAssignUserRecord::getTaskId, processInstanceAssignUserRecordParamDto.getTaskId())
                .eq(ProcessInstanceAssignUserRecord::getUserId, processInstanceAssignUserRecordParamDto.getUserId())
                .eq(ProcessInstanceAssignUserRecord::getProcessInstanceId, processInstanceAssignUserRecordParamDto.getProcessInstanceId())
                .eq(ProcessInstanceAssignUserRecord::getStatus, ProcessInstanceAssignUserRecordStatusEnum.JXZ.getCode())
                .one();
        if(processInstanceAssignUserRecord !=null) {
            processInstanceAssignUserRecord.setStatus(ProcessInstanceAssignUserRecordStatusEnum.WCL.getCode());
            processInstanceAssignUserRecord.setEndTime(new Date());
            processInstanceAssignUserRecord.setData(processInstanceAssignUserRecordParamDto.getData());
            processInstanceAssignUserRecord.setLocalData(processInstanceAssignUserRecordParamDto.getLocalData());
            processInstanceAssignUserRecord.setTaskType(processInstanceAssignUserRecordParamDto.getTaskType());
            this.updateById(processInstanceAssignUserRecord);

            //通知第三方
            com.cxygzl.common.dto.third.TaskParamDto taskParamDto = new com.cxygzl.common.dto.third.TaskParamDto();
            taskParamDto.setProcessInstanceId(processInstanceAssignUserRecord.getProcessInstanceId());
            taskParamDto.setUserId(processInstanceAssignUserRecord.getUserId());
            taskParamDto.setTaskId(processInstanceAssignUserRecord.getTaskId());

            ApiStrategyFactory.getStrategy().handleTask(CollUtil.newArrayList(taskParamDto), processInstanceAssignUserRecord.getTaskType());
        }

        return R.success();
    }


    /**
     * 清理数据
     *
     * @param uniqueId      流程唯一id
     * @param flowIdList    process表 流程id集合
     * @param processIdList process表的注解id集合
     * @param tenantId      租户id
     */
    @Override
    public void clearProcess(String uniqueId, List<String> flowIdList, List<Long> processIdList, String tenantId) {
        this.lambdaUpdate()
                .in(ProcessInstanceAssignUserRecord::getFlowId, flowIdList)
                .eq(ProcessInstanceAssignUserRecord::getTenantId, tenantId)
                .remove();

    }
}
