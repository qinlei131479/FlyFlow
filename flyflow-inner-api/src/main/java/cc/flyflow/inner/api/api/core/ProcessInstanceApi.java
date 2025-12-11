package cc.flyflow.inner.api.api.core;

import cc.flyflow.outer.api.dto.*;

import java.util.Map;

/**
 * @author xiaoge
 * @description
 * @date 2023-08-04 16:40
 */
public interface ProcessInstanceApi {

    /**
     * 删除流程
     *
     * @param processInstanceParamDto
     * @return
     */
    R<Object> delete(ProcessInstanceParamDto processInstanceParamDto);


    /**
     * 查询统计数据
     *
     * @param userId
     * @return
     */
    R<IndexPageStatistics> querySimpleData(String userId);

    /**
     * 查询变量
     *
     * @param paramDto
     * @return
     */
    R<Map<String, Object>> queryVariables(VariableQueryParamDto paramDto);

    /**
     * 查询进行中的执行变量
     *
     * @param paramDto
     * @param nodeUniqueId
     * @return
     */
    R<Map<String, Object>> queryExecutionVariablesOfProcessing(String processInstanceId, String nodeUniqueId);

    /**
     * 修改流程变量
     *
     * @param taskParamDto
     * @return
     */
    R<Object> editFormValue(TaskParamDto taskParamDto);

    /**
     * 挂起流程实例
     *
     * @param processInstanceId
     * @return
     */
    R<Object> suspend(String processInstanceId);

    /**
     * 激活挂起的流程实例
     *
     * @param processInstanceId
     * @return
     */
    R<Object> active(String processInstanceId);

    /**
     * 查询流程实例参数
     *
     * @param processInstanceId
     * @param tenantId
     * @return
     */
    R<ProcessInstanceRecordParamDto> queryProcessInstanceRecord(String processInstanceId, String tenantId);

    /**
     * 渲染图片显示
     * @param processInstanceId 流程示例id
     * @return
     */
    R<byte[]> renderImage(String processInstanceId);
}
