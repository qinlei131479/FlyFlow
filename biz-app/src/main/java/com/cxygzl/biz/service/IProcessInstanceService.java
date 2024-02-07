package com.cxygzl.biz.service;

import com.cxygzl.biz.vo.ProcessDataQueryVO;
import com.cxygzl.common.dto.*;

/**
 * 流程实例进程
 */
public interface IProcessInstanceService  {
    /**
     * 消息通知事件
     * @param messageDto
     * @return
     */
    R notifyMsgEvent(NotifyMessageDto messageDto);
    /**
     * 启动流程
     *
     * @param processInstanceParamDto
     * @return
     */
    R startProcessInstance(ProcessInstanceParamDto processInstanceParamDto);

    /**
     * 查询当前登录用户的待办任务
     *
     * @param pageVO
     * @return
     */
    R queryMineTask(PageDto pageVO);

    /**
     *  查询已办任务
     * @param pageVO
     * @return
     */
    R queryMineEndTask(ProcessDataQueryVO pageVO);

    /**
     *  查询已办任务的流程实例
     * @param pageVO
     * @return
     */
    R queryMineDoneProcessInstance(ProcessDataQueryVO pageVO);

    /**
     * 流程结束
     *
     * @param processInstanceParamDto
     * @return
     */
    R end(ProcessInstanceParamDto processInstanceParamDto);

    /**
     * 变量修改了事件
     * @param processInstanceVariableDto 流程实例变量对象
     * @return
     */
    R variableUpdatedEvent(ProcessInstanceVariableDto processInstanceVariableDto);

    /**
     * 查询我发起的
     * @param pageDto
     * @return
     */
    R queryMineStarted(ProcessDataQueryVO pageDto);

    /**
     * 查询流程实例
     * @param pageDto
     * @return
     */
    R queryList(ProcessDataQueryVO pageDto);

    /**
     * 查询流程实例详情
     * @param processInstanceId
     * @return
     */
    R queryDetailByProcessInstanceId(String processInstanceId);

    /**
     * 查询抄送给我的
     * @param pageDto
     * @return
     */
    R queryMineCC(ProcessDataQueryVO pageDto);

    /**
     * 显示流程实例图片
     *
     * @param procInsId
     * @return
     */
    R showImg(String procInsId);




    /**
     * 导出流程实例数据
     * @param processInstanceId
     * @return
     */
    R export(String processInstanceId);

    /**
     * 批量导出
     * @param processInstanceParamDto
     * @return
     */
    R exportBatch(ProcessInstanceParamDto processInstanceParamDto);

    /**
     * 终止流程
     * @param processInstanceId
     * @return
     */
    R stopProcessInstance(String processInstanceId);
    /**
     * 催办
     * @param taskParamDto
     * @return
     */
    R urgeProcessInstance(TaskParamDto taskParamDto);

    /**
     * 查询处理中的任务
     * @param processInstanceId
     * @return
     */
    R queryTaskListInProgress(String processInstanceId);



}
