package cc.flyflow.biz.service;


import cc.flyflow.biz.vo.FormGroupVo;
import cc.flyflow.biz.vo.ProcessDataQueryVO;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.TodoTaskQueryParamDto;
import cc.flyflow.common.dto.task.QueryFinishedTaskParamDto;
import cc.flyflow.common.dto.third.UserPropertyDto;

import java.util.List;

/**
 * 聚合接口
 */
public interface ICombinationGroupService {

    /**
     * 根据部门id集合和角色id集合 获取用户列表
     *
     * @param deptIdList  部门id集合
     * @param roleKeyList 角色key集合
     * @param postIdList
     * @param labelIdList
     * @return
     */
    R<List<UserPropertyDto>> queryUserListByDeptIdListAndRoleIdList(List<String> deptIdList, List<String> roleKeyList,
                                                                    List<String> postIdList,
                                                                    List<List<String>> labelIdList
                                                           );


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
    R deleteProcessMain(String uniqueId);

    /**
     * 清理所有流程
     *
     * @param uniqueId 流程唯一id
     * @return 成功或者失败
     */
    R clear(String uniqueId);

    /**
     * 删除流程实例
     * @param processInstanceId
     * @return
     */
    R deleteProcessInstance(String processInstanceId);

    /**
     * 查询当前登录用户的待办任务
     *
     * @param pageVO
     * @return
     */
    R queryTodoTaskList(TodoTaskQueryParamDto pageVO);

    /**
     * 查询已办任务
     *
     * @param pageVO
     * @return
     */
    R queryFinishedTaskList(QueryFinishedTaskParamDto pageVO);

    /**
     * 查询我发起的
     *
     * @param pageDto
     * @return
     */
    R queryInitiatedTaskList(ProcessDataQueryVO pageDto);

    /**
     * 查询抄送给我的
     *
     * @param pageDto
     * @return
     */
    R queryCopiedTaskList(ProcessDataQueryVO pageDto);

}
