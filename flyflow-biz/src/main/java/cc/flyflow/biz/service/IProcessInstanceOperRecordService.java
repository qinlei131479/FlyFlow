package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.ProcessInstanceOperRecord;
import cc.flyflow.biz.vo.apilog.ProcessInstanceOperRecordResultVO;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.TaskParamDto;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-11-03 17:45
 */
public interface IProcessInstanceOperRecordService extends IService<ProcessInstanceOperRecord> {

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
    R<Object> saveRecord(String userId, TaskParamDto taskParamDto, String operType, String desc, String processTenantId);

    /**
     * 撤销流程
     *
     * @param userId
     * @param processInstanceId
     * @return
     */
    R<Object> saveCancelProcessRecord(String userId, String processInstanceId);

    /**
     * 管理员撤销流程
     *
     * @param userId
     * @param processInstanceId
     * @param reason
     * @return
     */
    R<Object> saveAdminCancelProcessRecord(String userId, String processInstanceId, String reason);

    /**
     * 发起流程
     *
     * @param userId
     * @param processInstanceId
     * @param flowId
     * @return
     */
    R<Object> saveStartProcessRecord(String userId, String processInstanceId, String flowId);

    /**
     * 查询列表
     *
     * @param processInstanceId
     * @return
     */
    R<List<ProcessInstanceOperRecordResultVO>> queryList(String processInstanceId);

}
