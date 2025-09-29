package cc.flyflow.biz.service;

import cc.flyflow.outer.api.dto.R;

import java.util.Map;

public interface IReportService {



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
