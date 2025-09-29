package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.ProcessInstanceRecord;
import com.mybatisflex.core.service.IService;

/**
 * <p>
 * 流程记录 服务类
 * </p>
 *
 * @author Vincent
 * @since 2023-05-07
 */
public interface IProcessInstanceRecordService extends IService<ProcessInstanceRecord> {

    /**
     * 根据流程实例id查询流程记录
     *
     * @param processInstanceId 流程实例id
     * @return 流程实例
     */
    ProcessInstanceRecord getByProcessInstanceId(String processInstanceId);

    ProcessInstanceRecord getByProcessInstanceIdWithoutLargeData(String processInstanceId);

    ProcessInstanceRecord getByProcessInstanceId(String processInstanceId, String tenantId);

    ProcessInstanceRecord getByProcessInstanceIdWithoutLargeData(String processInstanceId, String tenantId);

    /**
     * 激活流程实例
     *
     * @param processInstanceId
     */
    void activeProcessInstanceId(String processInstanceId);

    /**
     * 挂起流程实例
     *
     * @param processInstanceId
     */
    void suspendProcessInstanceId(String processInstanceId);

    /**
     * 从核心引擎构建流程实例
     *
     * @param processInstanceId
     * @param tenantId
     * @return
     */
    ProcessInstanceRecord buildFromCoreEngine(String processInstanceId, String tenantId);
}
