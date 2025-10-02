package cc.flyflow.biz.strategy.report;

import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.dto.third.PageResultDto;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 节点策略
 */
public interface ReportStrategy {

    /**
     * 策略注册方法
     *
     * @param key
     */
    default void afterPropertiesSet(String key) {
        ReportStrategyFactory.register(key, this);
    }

    /**
     * 创建数据库表
     *
     * @param formItemVOList
     * @param processName
     * @param uniqueId
     * @return
     */
    void createDbTable(List<FormItemVO> formItemVOList, String processName, String uniqueId);

    /**
     * 修改表结构
     *
     * @param formItemVOList
     * @param processName
     * @param uniqueId
     * @return
     */
    void updateDbTable(List<FormItemVO> formItemVOList, String processName, String uniqueId);

    /**
     * 保存报表数据到数据库
     *
     * @param formItemVOList
     * @param processInstanceRecord
     * @param uniqueId
     * @param paramMap
     * @return
     */
    void saveDataToDb(List<FormItemVO> formItemVOList, ProcessInstanceRecord processInstanceRecord, String uniqueId, Map<String, Object> paramMap);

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
     * @param userId
     * @return
     */
    void updateDataToDb(List<FormItemVO> formItemVOList, String flowId, String processInstanceId, String uniqueId,
                        Map<String, Object> paramMap, Integer status, Integer result, Date finishTime, String userId);


    /**
     * 查询数据列表
     *
     * @param param
     * @param process
     * @param pageNum
     * @param pageSize
     * @return
     */
    R<PageResultDto<Map<String, Object>>> queryDataList(Map<String,Object> param, Process process, int pageNum, int pageSize);

}
