package cc.flyflow.biz.strategy.report.impl;

import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.biz.strategy.report.ReportStrategy;
import cc.flyflow.outer.api.constants.FormTypeEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.form.SelectValue;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.row.Row;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.frameworkset.elasticsearch.boot.BBossESStarter;
import org.frameworkset.elasticsearch.client.ClientInterface;
import org.frameworkset.elasticsearch.entity.ESDatas;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
@ConditionalOnProperty(name = "report.store", havingValue = "es", matchIfMissing = false)
public class EsReportStrategy implements ReportStrategy, InitializingBean {


    @Autowired
    private BBossESStarter bbossESStarter;


    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet("es");
    }

    /**
     * 创建数据库表
     *
     * @param formItemVOList
     * @param processName
     * @param uniqueId
     * @return
     */
    @SneakyThrows
    @Override
    public void createDbTable(List<FormItemVO> formItemVOList, String processName, String uniqueId) {
        ClientInterface clientUtil = bbossESStarter.getRestClient();


    }


    /**
     * 修改表结构
     *
     * @param formItemVOList
     * @param processName
     * @param uniqueId
     * @return
     */
    @SneakyThrows
    @Override
    public void updateDbTable(List<FormItemVO> formItemVOList, String processName, String uniqueId) {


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
    @Override
    public void saveDataToDb(List<FormItemVO> formItemVOList, ProcessInstanceRecord processInstanceRecord, String uniqueId, Map<String, Object> paramMap) {
        Row dataRow = FormStrategyFactory.buildInsertSql(formItemVOList, processInstanceRecord.getFlowId(),
                processInstanceRecord.getProcessInstanceId(),
                paramMap, processInstanceRecord.getTenantId(),
                processInstanceRecord.getStatus(), processInstanceRecord.getUserId());


        Map map = new HashMap();
        for (Map.Entry<String, Object> entry : dataRow.entrySet()) {
            map.put(entry.getKey(), entry.getValue());
        }



        log.info("es添加数据参数：{}", JsonUtil.toJSONString(map));
        ClientInterface clientUtil = bbossESStarter.getRestClient();
        String s = clientUtil.addDocument(uniqueId, uniqueId, map,
                processInstanceRecord.getProcessInstanceId(),
                "refresh" +
                        "=true");
        log.info("es添加数据返回值：{}", s);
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
    @Override
    public void updateDataToDb(List<FormItemVO> formItemVOList, String flowId, String processInstanceId,
                               String uniqueId, Map<String, Object> paramMap, Integer status, Integer result, Date finishTime, String userId) {
        Row row = FormStrategyFactory.buildInsertSql(formItemVOList, flowId,
                processInstanceId,
                paramMap, TenantUtil.get(),
                status, userId);

        Map map = new HashMap();
        for (Map.Entry<String, Object> entry : row.entrySet()) {
            map.put(entry.getKey(), entry.getValue());
        }


        if (result != null) {
            map.put("result", result);
        }
        map.put("update_time", new Date());
        if (finishTime != null) {
            map.put("finish_time", finishTime);
        }

        log.info("es修改数据参数：{}", JsonUtil.toJSONString(map));

        ClientInterface clientUtil = bbossESStarter.getRestClient();
        String s = clientUtil.addDocument(uniqueId, uniqueId, map, processInstanceId, "refresh=true");
        log.info("es修改数据返回值：{}", s);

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
    @SneakyThrows
    @Override
    public R<PageResultDto<Map>> queryDataList(Map param, Process process, int pageNum, int pageSize) {


        String formItems = process.getFormItems();
        List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItems, FormItemVO.class);

        List<Object> queryConditionList = buildSqlConditionList(param, formItemVOList);

        Dict query = Dict.create()
                .set("from", (pageNum - 1) * pageSize)
                .set("size", pageSize)
                .set("sort", CollUtil.newArrayList(Dict.create().set("create_time", "desc")));
        if (CollUtil.isNotEmpty(queryConditionList)) {
            query.set("query", Dict.create().set("bool", Dict.create().set("must", queryConditionList)));
        } else {
            query.set("query", Dict.create().set("bool", Dict.create().set("must",
                    CollUtil.newArrayList(Dict.create().set("match_all", new HashMap<>())))));

        }

        String jsonString = JsonUtil.toJSONString(query);
        ClientInterface clientUtil = bbossESStarter.getRestClient();
        ESDatas<Map> mapESDatas = clientUtil.searchList(StrUtil.format("{}/_search", process.getUniqueId()), jsonString, Map.class);


        long totalSize = mapESDatas.getTotalSize();
        List<Map> datas = mapESDatas.getDatas();

        PageResultDto<Map> pageResultDto = new PageResultDto<>(totalSize, datas == null ? new ArrayList<>() : datas);
        return R.success(pageResultDto);
    }

    private static List<Object> buildSqlConditionList(Map param, List<FormItemVO> formItemVOList) {
        List<Object> queryConditionList = new ArrayList<>();

        for (Object key : param.keySet()) {
            String k = key.toString();
            if (StrUtil.equalsAny(k, "pageNum", "pageSize")) {
                continue;
            }
            Object o = param.get(k);
            if (o == null) {
                continue;
            }
            if (StrUtil.equalsAny(k, "user_id")) {

                List<NodeUser> nodeUserList = JsonUtil.toList(NodeUser.class, o);

                if (CollUtil.isNotEmpty(nodeUserList)) {
                    List<String> collect = nodeUserList.stream().map(NodeUser::getId).collect(Collectors.toList());
                    Dict set = Dict.create().set("terms", Dict.create().set(k, collect));
                    queryConditionList.add((set));

                }

            } else if (StrUtil.equalsAny(k, "status", "result")) {

                List<SelectValue> list = JsonUtil.toList(SelectValue.class, o);

                if (CollUtil.isNotEmpty(list)) {

                    Dict set = Dict.create().set("terms", Dict.create().set(k, list.stream().map(SelectValue::getKey).collect(Collectors.toSet())));


                    queryConditionList.add((set));


                }

            } else if (StrUtil.equalsAny(k, "create_time", "finish_time")) {


                List<String> list = JsonUtil.toList(String.class, o);


                if (CollUtil.isNotEmpty(list)) {

                    //TODO 这里减8个小时 是因为es默认时区是格林尼治

                    Dict set = Dict.create().set("range", Dict.create().set(StrUtil.format("{}", k),
                            Dict.create().set("from",
                                    DateUtil.format(DateUtil.offsetHour(DateUtil.parseDateTime(list.get(0)),
                                                    -8),
                                            DatePattern.UTC_MS_PATTERN)
                            ).set("to",
                                    DateUtil.format(DateUtil.offsetHour(DateUtil.parseDateTime(list.get(1)),
                                            -8), DatePattern.UTC_MS_PATTERN)

                            )));


                    queryConditionList.add((set));

                }

            } else {
                FormItemVO formItemVO = formItemVOList.stream().filter(w -> StrUtil.equals(w.getId(), k)).findFirst().orElse(null);

                if (formItemVO == null) {
                    continue;
                }
                if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.SINGLE_SELECT.getValue()
                )) {
                    //多选
                    List<String> list = JsonUtil.toList(String.class, o);

                    if (CollUtil.isNotEmpty(list)) {
                        Dict set = Dict.create().set("terms", Dict.create().set(StrUtil.format("{}_key", k), list));


                        queryConditionList.add((set));


                    }
                }
                if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.SELECT_USER.getValue(),
                        FormTypeEnum.SELECT_DEPT.getValue()
                )) {

                    List<NodeUser> nodeUserList = JsonUtil.toList(NodeUser.class, o);

                    if (CollUtil.isNotEmpty(nodeUserList)) {
                        List<String> collect = nodeUserList.stream().map(NodeUser::getId).collect(Collectors.toList());

                        Dict set = Dict.create().set("terms", Dict.create().set(StrUtil.format("{}_id", k), collect));


                        queryConditionList.add((set));

                    }
                }
                if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.DATE.getValue(), FormTypeEnum.DATE_TIME.getValue()
                )) {
                    List<String> list = JsonUtil.toList(String.class, o);


                    if (CollUtil.isNotEmpty(list)) {

                        //TODO 这里减8个小时 是因为es默认时区是格林尼治

                        Dict set = Dict.create().set("range", Dict.create().set(StrUtil.format("{}_db", k),
                                Dict.create().set("from",
                                        DateUtil.format(DateUtil.offsetHour(DateUtil.parseDateTime(list.get(0)),
                                                        -8),
                                                DatePattern.UTC_MS_PATTERN)
                                ).set("to",
                                        DateUtil.format(DateUtil.offsetHour(DateUtil.parseDateTime(list.get(1)),
                                                -8), DatePattern.UTC_MS_PATTERN)

                                )));


                        queryConditionList.add((set));

                    }
                }
                if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.TIME.getValue()
                )) {
                    List<String> list = JsonUtil.toList(String.class, o);


                    if (CollUtil.isNotEmpty(list)) {

                        //TODO 这里减8个小时 是因为es默认时区是格林尼治

                        Dict set = Dict.create().set("range", Dict.create().set(StrUtil.format("{}_db", k),
                                Dict.create().set("from",
                                        DateUtil.format(DateUtil.offsetHour(DateUtil.parseDateTime(StrUtil.format("2000-01-01 {}",
                                                list.get(0))), -8), DatePattern.UTC_MS_PATTERN)
                                ).set("to",
                                        DateUtil.format(DateUtil.offsetHour(DateUtil.parseDateTime(StrUtil.format("2000-01-01 {}",
                                                list.get(1))), -8), DatePattern.UTC_MS_PATTERN)
                                )));


                        queryConditionList.add((set));
                    }
                }

            }
        }
        return queryConditionList;
    }


}
