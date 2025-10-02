package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.ProcessInstanceNodeRecord;
import cc.flyflow.outer.api.dto.ProcessInstanceNodeRecordParamDto;
import cc.flyflow.outer.api.dto.R;
import com.mybatisflex.core.service.IService;

/**
 * <p>
 * 流程节点记录 服务类
 * </p>
 *
 * @author xiaoge
 * @since 2023-05-10
 */
public interface IProcessInstanceNodeRecordService extends IService<ProcessInstanceNodeRecord> {
    /**
     * 节点开始
     *
     * @param processInstanceNodeRecordParamDto
     * @return
     */
    R<Object> startNodeEvent(ProcessInstanceNodeRecordParamDto processInstanceNodeRecordParamDto);

    /**
     * 节点结束
     *
     * @param processInstanceNodeRecordParamDto
     * @return
     */
    R<Object> endNodeEvent(ProcessInstanceNodeRecordParamDto processInstanceNodeRecordParamDto);

    /**
     * 节点取消
     *
     * @param processInstanceNodeRecordParamDto
     * @return
     */
    R<Object> cancelNodeEvent(ProcessInstanceNodeRecordParamDto processInstanceNodeRecordParamDto);
}
