package cc.flyflow.biz.service;

import cc.flyflow.biz.vo.ProcessDataQueryVO;
import cc.flyflow.biz.vo.node.NodeImageVO;
import cc.flyflow.common.dto.*;
import cc.flyflow.common.dto.flow.FormItemVO;

import java.util.List;

/**
 * 流程实例进程
 */
public interface IProcessInstanceService  {
    /**
     * 消息通知事件
     * @param messageDto
     * @return
     */
    R notifyMsgEvent(ProcessNotifyMessageDto messageDto);
    /**
     * 启动流程
     *
     * @param processInstanceParamDto
     * @return
     */
    R startProcessInstance(ProcessInstanceParamDto processInstanceParamDto);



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
    R processEndEvent(ProcessInstanceParamDto processInstanceParamDto);

    /**
     * 变量修改了事件
     * @param processInstanceVariableDto 流程实例变量对象
     * @return
     */
    R variableUpdatedEvent(ProcessInstanceVariableDto processInstanceVariableDto);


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
     * 显示流程实例图片
     *
     * @param procInsId
     * @return
     */
    R showImg(String procInsId);

    /**
     * 显示logicflow流程图
     * @param procInsId
     * @return
     */
    R<NodeImageVO> showLogicFlowImage(String procInsId);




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

    /**
     * 查询流程实例变量
     * @param processInstanceId
     * @return
     */
    R<List<FormItemVO>> queryFormValue(String processInstanceId);

    /**
     * 修改流程变量
     * @param taskParamDto
     * @return
     */
    R editFormValue(TaskParamDto taskParamDto);

    /**
     * 挂起流程实例
     * @param processInstanceId
     * @return
     */
    R suspend(String processInstanceId);

    /**
     * 激活挂起的流程实例
     * @param processInstanceId
     * @return
     */
    R active(String processInstanceId);

}
