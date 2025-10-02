package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.ProcessInstanceAssignUserRecord;
import cc.flyflow.outer.api.dto.ProcessInstanceAssignUserRecordParamDto;
import cc.flyflow.outer.api.dto.R;
import com.mybatisflex.core.service.IService;

/**
 * <p>
 * 流程节点记录-执行人 服务类
 * </p>
 *
 * @author xiaoge
 * @since 2023-05-10
 */
public interface IProcessInstanceAssignUserRecordService extends IService<ProcessInstanceAssignUserRecord> {
    /**
     * 设置执行人
     *
     * @param processInstanceAssignUserRecordParamDto
     * @return
     */
    R<Object> createTaskEvent(ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto);

    /**
     * 添加一个取消的任务--主要场景是节点审批人和发起人一致 不处理 但是要显示
     *
     * @param processInstanceAssignUserRecordParamDto
     * @return
     */
    R<Object> addCanceledTask(ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto);

    /**
     * 任务完成通知
     *
     * @param processInstanceAssignUserRecordParamDto
     * @return
     */
    R<Object> taskCompletedEvent(ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto);

    /**
     * 任务结束
     *
     * @param processInstanceAssignUserRecordParamDto
     * @return
     */
    R<Object> taskEndEvent(ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto);


}
