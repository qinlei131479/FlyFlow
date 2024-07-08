package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.FormItemVO;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface IReportService {
    /**
     * 创建数据库表
     *
     * @param formItemVOList
     * @param processName
     * @param uniqueId
     * @return
     */
    R createDbTable(List<FormItemVO> formItemVOList,String processName,String uniqueId );

    /**
     * 修改表结构
     * @param formItemVOList
     * @param processName
     * @param uniqueId
     * @return
     */
    R updateDbTable(List<FormItemVO> formItemVOList,String processName,String uniqueId );
    /**
     * 保存报表数据到数据库
     *
     * @param formItemVOList
     * @param processInstanceRecord
     * @param uniqueId
     * @param paramMap
     * @return
     */
    R saveDataToDb(List<FormItemVO> formItemVOList, ProcessInstanceRecord processInstanceRecord,String uniqueId, Map<String,Object> paramMap);

    /**
     * 修改报表数据
     *
     * @param formItemVOList
     * @param flowId
     * @param processInstanceId
     * @param uniqueId
     * @param paramMap
     * @param status
     * @param result
     * @param finishTime
     * @return
     */
    R updateDataToDb(List<FormItemVO> formItemVOList, String flowId, String processInstanceId, String uniqueId,
                     Map<String,Object> paramMap, Integer status, Integer result, Date finishTime);


    /**
     * 查询数据列表
     *
     * @param param
     * @return
     */
    R queryDataList(Map param);

    /**
     * 查询表头
     *
     * @param flowId
     * @return
     */
    R queryHeaderList(String flowId);

    /**
     * 查询可以显示的查询条件
     *
     * @param flowId
     * @return
     */
    R queryConditionList(String flowId);


    /**
     * 导出数据报表
     *
     * @param param
     * @return
     */
    R exportDataList(Map param);
}
