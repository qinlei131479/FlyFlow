package cc.flyflow.biz.strategy.report;

import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.FormItemVO;
import cc.flyflow.common.dto.third.PageResultDto;
import cn.hutool.core.convert.Convert;
import cn.hutool.extra.spring.SpringUtil;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


public class ReportStrategyFactory {

    private static final Map<String, ReportStrategy> STRATEGY_CONCURRENT_HASH_MAP = new ConcurrentHashMap<>();

    /**
     * 提供获取策略的方法
     *
     * @return
     */
    private static ReportStrategy getStrategy() {
        String key = SpringUtil.getProperty("report.store");
        ReportStrategy sendService = STRATEGY_CONCURRENT_HASH_MAP.get(key);
        return sendService;
    }

    /**
     * 在Bean属性初始化后执行该方法
     *
     * @param key                  批次类型枚举
     * @param nodeConditionHandler 表达式处理接口
     */
    public static void register(String key, ReportStrategy nodeConditionHandler) {
        STRATEGY_CONCURRENT_HASH_MAP.put(key, nodeConditionHandler);
    }


    /**
     * 创建数据库表
     *
     * @param formItemVOList
     * @param processName
     * @param uniqueId
     * @return
     */
    public static void createDbTable(List<FormItemVO> formItemVOList, String processName, String uniqueId) {
        String key = SpringUtil.getProperty("report.enable");
        Boolean bool = Convert.toBool(key, true);
        if(!bool){
            return;
        }

        getStrategy().createDbTable(formItemVOList, processName, uniqueId);
    }

    /**
     * 修改表结构
     *
     * @param formItemVOList
     * @param processName
     * @param uniqueId
     * @return
     */
    public static void updateDbTable(List<FormItemVO> formItemVOList, String processName, String uniqueId) {
        String key = SpringUtil.getProperty("report.enable");
        Boolean bool = Convert.toBool(key, true);
        if(!bool){
            return;
        }
        getStrategy().updateDbTable(formItemVOList, processName, uniqueId);

    }

    /**
     * 保存报表数据到数据库
     *
     * @param formItemVOList
     * @param processInstanceRecord
     * @param uniqueId
     * @param paramMap
     * @return
     */
    public static void saveDataToDb(List<FormItemVO> formItemVOList, ProcessInstanceRecord processInstanceRecord,
                                    String uniqueId,
                                    Map<String, Object> paramMap) {
        String key = SpringUtil.getProperty("report.enable");
        Boolean bool = Convert.toBool(key, true);
        if(!bool){
            return;
        }
        getStrategy().saveDataToDb(formItemVOList, processInstanceRecord, uniqueId, paramMap);
    }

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
    public static void updateDataToDb(List<FormItemVO> formItemVOList, String flowId, String processInstanceId,
                                      String uniqueId,
                                      Map<String, Object> paramMap, Integer status, Integer result, Date finishTime) {
        String key = SpringUtil.getProperty("report.enable");
        Boolean bool = Convert.toBool(key, true);
        if(!bool){
            return;
        }
        getStrategy().updateDataToDb(formItemVOList, flowId, processInstanceId, uniqueId, paramMap, status, result, finishTime);
    }


    /**
     * 查询数据列表
     *
     * @param param
     * @param process
     * @param pageNum
     * @param pageSize
     * @return
     */
    public static R<PageResultDto<Map<String, Object>>> queryDataList(Map param, Process process, int pageNum,
                                                                      int pageSize) {
        String key = SpringUtil.getProperty("report.enable");
        Boolean bool = Convert.toBool(key, true);
        if(!bool){
            return R.success(new PageResultDto<>(0L,new ArrayList<>()));
        }
        return getStrategy().queryDataList(param, process, pageNum, pageSize);
    }


}
