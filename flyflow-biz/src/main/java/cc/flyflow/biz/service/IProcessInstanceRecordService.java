package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.ProcessInstanceRecord;
import com.github.yulichang.base.MPJBaseService;

/**
 * <p>
 * 流程记录 服务类
 * </p>
 *
 * @author Vincent
 * @since 2023-05-07
 */
public interface IProcessInstanceRecordService extends MPJBaseService<ProcessInstanceRecord> {

    /**
     * 根据流程实例id查询流程记录
     * @param processInstanceId 流程实例id
     * @return 流程实例
     */
    ProcessInstanceRecord getByProcessInstanceId(String processInstanceId);

    /**
     * 激活流程实例
     * @param processInstanceId
     */
    void activeProcessInstanceId(String processInstanceId);

    /**
     * 挂起流程实例
     * @param processInstanceId
     */
    void suspendProcessInstanceId(String processInstanceId);
}
