package cc.flyflow.biz.service;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.PageResultDto;

import java.util.Map;

public interface IReportService {


    /**
     * 查询数据列表
     *
     * @param param
     * @return
     */
    R<PageResultDto<Map<String, Object>>> queryDataList(Map<String,Object> param);

    /**
     * 查询表头
     *
     * @param flowId
     * @return
     */
    R<Object> queryHeaderList(String flowId);

    /**
     * 查询可以显示的查询条件
     *
     * @param flowId
     * @return
     */
    R<Object> queryConditionList(String flowId);


    /**
     * 导出数据报表
     *
     * @param param
     * @return
     */
    R<String> exportDataList(Map<String,Object> param);
}
