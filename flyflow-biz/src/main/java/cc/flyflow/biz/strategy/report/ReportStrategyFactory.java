package cc.flyflow.biz.strategy.report;

import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.constants.FormTypeEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.map.MapUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author huiju
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ReportStrategyFactory {

    private static final Map<String, ReportStrategy> STRATEGY_CONCURRENT_HASH_MAP = new ConcurrentHashMap<>();

    /**
     * 提供获取策略的方法
     *
     * @return
     */
    private static ReportStrategy getStrategy() {
        String key = SpringUtil.getProperty("report.store");
        return  STRATEGY_CONCURRENT_HASH_MAP.get(key);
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
        if (!bool.booleanValue()) {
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
        if (!bool.booleanValue()) {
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
        if (!bool.booleanValue()) {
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
     * @param userId
     * @return
     */
    public static void updateDataToDb(List<FormItemVO> formItemVOList, String flowId, String processInstanceId,
                                      String uniqueId,
                                      Map<String, Object> paramMap, Integer status, Integer result, Date finishTime,
                                      String userId) {
        String key = SpringUtil.getProperty("report.enable");
        Boolean bool = Convert.toBool(key, true);
        if (!bool.booleanValue()) {
            return;
        }
        getStrategy().updateDataToDb(formItemVOList, flowId, processInstanceId, uniqueId, paramMap, status, result,
                finishTime, userId);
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
    public static R<PageResultDto<Map<String, Object>>> queryDataList(Map<String,Object> param, Process process, int pageNum,
                                                                      int pageSize) {

        String formItems = process.getFormItems();
        List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItems, FormItemVO.class);

        String enable = SpringUtil.getProperty("report.enable");
        Boolean bool = Convert.toBool(enable, true);
        if (!bool.booleanValue()) {
            return R.success(new PageResultDto<>(0L, new ArrayList<>()));
        }
        R<PageResultDto<Map<String, Object>>> pageResultDtoR = getStrategy().queryDataList(param, process, pageNum, pageSize);


        List<Map<String, Object>> records = new ArrayList<>();

        PageResultDto<Map<String, Object>> pageResultDtoData = pageResultDtoR.getData();
        List<Map<String,Object>> rows = pageResultDtoData.getRecords();

        int index = 1;
        for (Map<String,Object> row : rows) {
            Dict dict = Dict.create();
            dict.set("index", (pageNum - 1) * pageSize + index);
            dict.set("status", row.get("status"));
            dict.set("result", row.get("result"));

            for (FormItemVO formItemVO : formItemVOList) {
                dict.set(formItemVO.getId(), row.get(formItemVO.getId()));
                if (formItemVO.getType().equals(FormTypeEnum.LAYOUT.getValue())) {
                    //明细
                    Object oriForm = formItemVO.getProps().getOriForm();
                    List<FormItemVO> subFormItemVoList = JsonUtil.toList(FormItemVO.class, oriForm);
                    List<Dict> headList = new ArrayList<>();

                        headList.add(Dict.create()
                                .set("id", "index")
                                .set("name", "序号")
                                .set("type", "index")
                        );

                    for (FormItemVO formItemVOSub : subFormItemVoList) {
                        Dict set = Dict.create()
                                .set("id", formItemVOSub.getId())
                                .set("name", formItemVOSub.getName())
                                .set("type", formItemVOSub.getType());
                        headList.add(set);
                    }
                    Object v = row.get(formItemVO.getId());
                    List<Map<Object, Object>> jsonArray = v == null ? new ArrayList<>() :
                            (v instanceof String ? JsonUtil.parseArrayOfMap(v.toString()) : JsonUtil.parseArrayOfMap(JsonUtil.toJSONString(v)));

                    int subIndex = 1;
                    for (Map<Object, Object> jsonObject : jsonArray) {

                        jsonObject.put("index", subIndex);
                        for (Map.Entry<Object, Object> entry : jsonObject.entrySet()) {
                            Object key = entry.getKey();
                            Object value1 = entry.getValue();
                            if (value1 == null || value1 instanceof String) {
                                continue;
                            }
                            jsonObject.put(key, JsonUtil.toJSONString(value1));
                        }
                        subIndex++;
                    }

                    Dict set = Dict.create().set("headList", headList).set("dataList", jsonArray);
                    dict.set(formItemVO.getId(), set);


                }
                if (formItemVO.getType().equals(FormTypeEnum.CHILD_FORM_LAYOUT.getValue())) {
                    //明细
                    Object oriForm = formItemVO.getProps().getOriForm();
                    List<List<List<FormItemVO>>> formList = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm), new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                    });

                    List<FormItemVO> subFormItemVoList = new ArrayList<>();

                    for (List<List<FormItemVO>> lists : formList) {
                        for (List<FormItemVO> list : lists) {
                            for (FormItemVO itemVO : list) {
                                if (!itemVO.getType().equals(FormTypeEnum.EMPTY.getValue())) {
                                    subFormItemVoList.add(itemVO);
                                }
                            }
                        }
                    }
                    List<Dict> headList = new ArrayList<>();

                        headList.add(Dict.create()
                                .set("id", "index")
                                .set("name", "序号")
                                .set("type", "index")
                        );

                    for (FormItemVO formItemVOSub : subFormItemVoList) {
                        Dict set = Dict.create()
                                .set("id", formItemVOSub.getId())
                                .set("name", formItemVOSub.getName())
                                .set("type", formItemVOSub.getType());
                        headList.add(set);
                    }
                    Object v = row.get(formItemVO.getId());
                    List<Map<Object, Object>> jsonArray = v == null ? new ArrayList<>() :
                            (v instanceof String ? JsonUtil.parseArrayOfMap(v.toString()) : JsonUtil.parseArrayOfMap(JsonUtil.toJSONString(v)));

                    int subIndex = 1;
                    for (Map<Object, Object> jsonObject : jsonArray) {

                        jsonObject.put("index", subIndex);
                        for (Map.Entry<Object, Object> entry : jsonObject.entrySet()) {
                            Object key = entry.getKey();
                            Object value1 = entry.getValue();
                            if (value1 == null || value1 instanceof String) {
                                continue;
                            }
                            jsonObject.put(key, JsonUtil.toJSONString(value1));
                        }
                        subIndex++;
                    }

                    Dict set = Dict.create().set("headList", headList).set("dataList", jsonArray);
                    dict.set(formItemVO.getId(), set);


                }
            }
            Date createTime = MapUtil.getDate(row, "create_time");
            Date finishTime = MapUtil.getDate(row, "finish_time");
            String userId = MapUtil.getStr(row, "user_id");
            String processInstanceId = MapUtil.getStr(row, "process_instance_id");
            dict.set("userId", userId);
            dict.set("processInstanceId", processInstanceId);
            dict.set("createTime", DateUtil.formatDateTime(createTime));
            dict.set("finishTime", DateUtil.formatDateTime(finishTime));
            UserDto user = ApiStrategyFactory.getStrategy().getUser(userId, null);
            dict.set("startUserName", user.getName());
            records.add(dict);
            index++;
        }
        PageResultDto<Map<String, Object>> pageResultDto = new PageResultDto<>(pageResultDtoData.getTotal(), records);
        return R.success(pageResultDto);
    }


}
