package cc.flyflow.biz.service;

import cc.flyflow.biz.vo.ProcessDataQueryVO;
import cc.flyflow.biz.vo.ProcessInstanceRecordVO;
import cc.flyflow.biz.vo.node.NodeImageVO;
import cc.flyflow.outer.api.dto.*;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.dto.processinstance.StartProcessInstanceParam;
import cc.flyflow.outer.api.dto.third.PageResultDto;

import java.util.List;

/**
 * 流程实例进程
 */
public interface IProcessInstanceService {
    /**
     * 消息通知事件
     *
     * @param processNotifyReceiveTaskDto
     * @return
     */
    R<Object> notifyReceiveTask(ProcessNotifyReceiveTaskDto processNotifyReceiveTaskDto);

    /**
     * 启动流程
     *
     * @param processInstanceParamDto
     * @return
     */
    R<Object> startProcessInstance(StartProcessInstanceParam processInstanceParamDto);


    /**
     * 查询已办任务的流程实例
     *
     * @param pageVO
     * @return
     */
    R<PageResultDto<ProcessInstanceDto>> queryMineDoneProcessInstance(ProcessDataQueryVO pageVO);

    /**
     * 流程结束
     *
     * @param processInstanceParamDto
     * @return
     */
    R<Object> processEndEvent(ProcessInstanceParamDto processInstanceParamDto);

    /**
     * 变量修改了事件
     *
     * @param processInstanceVariableDto 流程实例变量对象
     * @return
     */
    R<Object> variableUpdatedEvent(ProcessInstanceVariableDto processInstanceVariableDto);


    /**
     * 查询流程实例
     *
     * @param pageDto
     * @return
     */
    R<PageResultDto<ProcessInstanceRecordVO>> queryList(ProcessDataQueryVO pageDto);

    /**
     * 查询流程实例详情
     *
     * @param processInstanceId
     * @return
     */
    R<ProcessInstanceRecordVO> queryDetailByProcessInstanceId(String processInstanceId);


    /**
     * 显示流程实例图片
     *
     * @param procInsId
     * @return
     */
    R<NodeImageVO> showImg(String procInsId);


    /**
     * 导出流程实例数据
     *
     * @param processInstanceId
     * @return
     */
    R<String> export(String processInstanceId);

    /**
     * 批量导出
     *
     * @param processInstanceParamDto
     * @return
     */
    R<String> exportBatch(ProcessInstanceParamDto processInstanceParamDto);

    /**
     * 终止流程
     *
     * @param processInstanceId
     * @return
     */
    R<Object> stopProcessInstance(String processInstanceId);

    /**
     * 催办
     *
     * @param taskParamDto
     * @return
     */
    R<Object> urgeProcessInstance(TaskParamDto taskParamDto);

    /**
     * 查询处理中的任务
     *
     * @param processInstanceId
     * @return
     */
    R< List<TaskDto>> queryTaskListInProgress(String processInstanceId);

    /**
     * 查询流程实例变量
     *
     * @param processInstanceId
     * @return
     */
    R<List<FormItemVO>> queryFormValue(String processInstanceId);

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

}
