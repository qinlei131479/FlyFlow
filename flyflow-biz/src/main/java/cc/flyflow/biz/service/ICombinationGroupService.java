package cc.flyflow.biz.service;


import cc.flyflow.biz.vo.FormGroupVo;
import cc.flyflow.biz.vo.ProcessDataQueryVO;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.TodoTaskQueryParamDto;
import cc.flyflow.outer.api.dto.task.QueryFinishedTaskParamDto;

import java.util.List;

/**
 * 聚合接口
 */
public interface ICombinationGroupService {


    /**
     * 查询表单组包含流程
     *
     * @return 表单组数据
     */
    R<List<FormGroupVo>> listGroupWithProcess(Boolean hidden);

    /**
     * 查询流程组和主流程
     *
     * @return
     */
    R<List<FormGroupVo>> listGroupWithProcessMain();

    /**
     * 搜索流程
     *
     * @param word 关键词
     * @return
     */
    R<List<FormGroupVo.FlowVo>> searchFlowList(String word);

    /**
     * 查询所有我可以发起的表单组
     *
     * @return
     */
    R<List<FormGroupVo>> listCurrentUserStartGroup();

    /**
     * 删除主流程
     *
     * @param uniqueId
     * @return
     */
    R<Object> deleteProcessMain(String uniqueId);

    /**
     * 清理所有流程
     *
     * @param uniqueId 流程唯一id
     * @return 成功或者失败
     */
    R<Object> clear(String uniqueId);

    /**
     * 删除流程实例
     *
     * @param processInstanceId
     * @return
     */
    R<Object> deleteProcessInstance(String processInstanceId);

    /**
     * 查询当前登录用户的待办任务
     *
     * @param pageVO
     * @return
     */
    R<Object> queryTodoTaskList(TodoTaskQueryParamDto pageVO);

    /**
     * 查询已办任务
     *
     * @param pageVO
     * @return
     */
    R<Object> queryFinishedTaskList(QueryFinishedTaskParamDto pageVO);

    /**
     * 查询我发起的
     *
     * @param pageDto
     * @return
     */
    R<Object> queryInitiatedTaskList(ProcessDataQueryVO pageDto);

    /**
     * 查询抄送给我的
     *
     * @param pageDto
     * @return
     */
    R<Object> queryCopiedTaskList(ProcessDataQueryVO pageDto);

}
