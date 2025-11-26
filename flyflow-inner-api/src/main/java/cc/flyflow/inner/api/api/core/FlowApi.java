package cc.flyflow.inner.api.api.core;

import cc.flyflow.inner.api.dto.process_instance.StartProcessInstanceParamOfInner;
import cc.flyflow.inner.api.dto.request.process.CreateFlowDto;
import cc.flyflow.outer.api.dto.*;
import cc.flyflow.outer.api.dto.task.QueryFinishedTaskParamDto;
import cc.flyflow.outer.api.dto.third.PageResultDto;

/**
 * @author xiaoge
 * @description
 * @date 2023-08-04 16:40
 */
public interface FlowApi {

    /**
     * 创建流程模型
     *
     * @param createFlowDto
     * @return
     */
    R<String> create(CreateFlowDto createFlowDto);

    /**
     * 发起流程
     *
     * @param processInstanceParamDto
     * @return
     */
    R<String> start(StartProcessInstanceParamOfInner processInstanceParamDto);

    /**
     * 消息唤醒异步触发器
     *
     * @param processNotifyReceiveTaskDto
     * @return
     */
    R<Object> notifyReceiveTask(ProcessNotifyReceiveTaskDto processNotifyReceiveTaskDto);

    /**
     * 清理所有的流程
     *
     * @param clearProcessParamDto 清理数据对象
     * @return 成功失败
     */
    R<Object> clearProcess(ClearProcessParamDto clearProcessParamDto);

    /**
     * 查询用户待办任务
     *
     * @param taskQueryParamDto
     * @return
     */
    R<PageResultDto<TaskDto>> queryTodoTask(TodoTaskQueryParamDto taskQueryParamDto);

    /**
     * 查询用户已办任务
     *
     * @param taskQueryParamDto
     * @return
     */
    R<PageResultDto<TaskDto>> queryCompletedTask(QueryFinishedTaskParamDto taskQueryParamDto);

    /**
     * 获取我已办的流程实例
     *
     * @param processQueryParamDto
     * @return
     */
    R<PageResultDto<String>> queryCompletedProcessInstance(ProcessQueryParamDto processQueryParamDto);
}
