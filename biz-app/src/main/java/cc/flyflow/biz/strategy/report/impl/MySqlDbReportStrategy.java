package cc.flyflow.biz.strategy.report.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.biz.strategy.report.ReportStrategy;
import cc.flyflow.common.constants.FormTypeEnum;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.FormItemVO;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.third.PageResultDto;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.anyline.entity.DataRow;
import org.anyline.entity.DataSet;
import org.anyline.entity.DefaultPageNavi;
import org.anyline.entity.PageNavi;
import org.anyline.metadata.Column;
import org.anyline.metadata.Index;
import org.anyline.metadata.Table;
import org.anyline.service.AnylineService;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
public class MySqlDbReportStrategy implements ReportStrategy, InitializingBean {



    @Resource
    public AnylineService anylineService;

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet("mysql");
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

        Table table = FormStrategyFactory.buildDDLSql(formItemVOList, uniqueId, StrUtil.format("流程报表：{}",processName));
        anylineService.ddl().create(table);

        //添加索引
        List<Index> dbIndexList = FormStrategyFactory.getDbIndexList(formItemVOList, uniqueId);
        for (Index index : dbIndexList) {
            index.setTable(table);


            anylineService.ddl().add(index);
        }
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


        Table table = anylineService.metadata().table(StrUtil.format("tb_{}", uniqueId));
        if (table == null) {
            //表不存在
            createDbTable(formItemVOList, uniqueId, processName);
            table = anylineService.metadata().table(StrUtil.format("tb_{}", uniqueId));
        }
        for (FormItemVO formItemVO : formItemVOList) {
            Column column = table.getColumn(formItemVO.getId());
            if (column != null) {
                continue;
            }
            //新增字段
            List<Column> dbDDLColumn = FormStrategyFactory.getStrategy(formItemVO.getType()).getDbDDLColumn(formItemVO);
            for (Column c : dbDDLColumn) {
                table.addColumn(c);
                anylineService.ddl().alter(table);


            }
            List<Index> dbInex = FormStrategyFactory.getStrategy(formItemVO.getType()).getDbInex(formItemVO);
            if(CollUtil.isNotEmpty(dbInex)){
                for (Index index : dbInex) {
                    index.setTable(table);
                    anylineService.ddl().add(index);
                }
            }
        }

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
        DataRow dataRow = FormStrategyFactory.buildInsertSql(formItemVOList, processInstanceRecord.getFlowId(),
                processInstanceRecord.getProcessInstanceId(),
                paramMap, processInstanceRecord.getTenantId(),
                processInstanceRecord.getStatus(), processInstanceRecord.getUserId());

        anylineService.insert(StrUtil.format("tb_{}",uniqueId), dataRow);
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
    @Override
    public void updateDataToDb(List<FormItemVO> formItemVOList, String flowId, String processInstanceId, String uniqueId, Map<String, Object> paramMap, Integer status, Integer result, Date finishTime) {
        String tenantId = TenantUtil.get();

        //查询报表行数据
        DataRow dataRow = anylineService.query(StrUtil.format("tb_{}",uniqueId),
                StrUtil.format("process_instance_id:{}", processInstanceId),
                StrUtil.format("tenant_id:{}", tenantId)
        );
        FormStrategyFactory.buildUpdateSql(formItemVOList,
                paramMap, status,
                result, dataRow, finishTime
        );
        anylineService.update(dataRow);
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
    public R<PageResultDto<Map<String, Object>>> queryDataList(Map param, Process process, int pageNum, int pageSize) {


        String formItems = process.getFormItems();
        List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItems, FormItemVO.class);


        String uniqueId = process.getUniqueId();
        PageNavi navi = new DefaultPageNavi(pageNum, pageSize);


        //处理sql条件

        List<String> queryConditionList = buildSqlConditionList(param, formItemVOList);

        queryConditionList.add("order by create_time desc");

        DataSet dataSet = anylineService.querys(StrUtil.format("tb_{}", uniqueId), navi,
                ArrayUtil.toArray(queryConditionList, String.class)
        );
        List<DataRow> rows = dataSet.getRows();

        List<Map<String,Object>> records = new ArrayList();
        int index = 1;
        for (DataRow row : rows) {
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
                    List headList = new ArrayList();
                    {
                        headList.add(Dict.create()
                                .set("id", "index")
                                .set("name", "序号")
                                .set("type", "index")
                        );
                    }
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
            Date createTime = row.getDate("create_time");
            Date finishTime = row.getDate("finish_time");
            String userId = row.getString("user_id");
            dict.set("userId",userId);
            dict.set("createTime", DateUtil.formatDateTime(createTime));
            dict.set("finishTime", DateUtil.formatDateTime(finishTime));
            UserDto user = ApiStrategyFactory.getStrategy().getUser(userId, null);
            dict.set("startUserName", user.getName());
            records.add(dict);
            index++;
        }

        PageResultDto<Map<String, Object>> pageResultDto=new PageResultDto<>(dataSet.total(),records);
        return R.success(pageResultDto);
    }


    private static List<String> buildSqlConditionList(Map param, List<FormItemVO> formItemVOList) {
        List<String> queryConditionList = new ArrayList<>();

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
                    String collect = nodeUserList.stream().map(w -> StrUtil.format("'{}'", w.getId())).collect(Collectors.joining(","));
                    queryConditionList.add(StrUtil.format("{} in({})", k, collect));

                }

            } else if (StrUtil.equalsAny(k, "status", "result")) {

                List<String> nodeUserList = JsonUtil.toList(String.class, o);

                if (CollUtil.isNotEmpty(nodeUserList)) {
                    String collect = nodeUserList.stream().collect(Collectors.joining(","));
                    queryConditionList.add(StrUtil.format("{} in({})", k, collect));

                }

            } else if (StrUtil.equalsAny(k, "create_time", "finish_time")) {


                List<String> list = JsonUtil.toList(String.class, o);


                if (CollUtil.isNotEmpty(list)) {
                    queryConditionList.add(StrUtil.format("{} >=('{}')", k, list.get(0)));
                    queryConditionList.add(StrUtil.format("{} <=('{}')", k, list.get(1)));

                }

            } else {
                FormItemVO formItemVO = formItemVOList.stream().filter(w -> StrUtil.equals(w.getId(), k)).findFirst().orElse(null);

                if (formItemVO == null) {
                    continue;
                }
                if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.SINGLE_SELECT.getValue()
                )) {
                    //多选
                    List<String> nodeUserList = JsonUtil.toList(String.class, o);

                    if (CollUtil.isNotEmpty(nodeUserList)) {
                        String collect = nodeUserList.stream().collect(Collectors.joining(","));
                        queryConditionList.add(StrUtil.format("{}_key in({})", k, collect));

                    }
                }
                if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.SELECT_USER.getValue(),
                        FormTypeEnum.SELECT_DEPT.getValue()
                )) {

                    List<NodeUser> nodeUserList = JsonUtil.toList(NodeUser.class, o);

                    if (CollUtil.isNotEmpty(nodeUserList)) {
                        String collect = nodeUserList.stream().map(w -> StrUtil.format("'{}'", w.getId())).collect(Collectors.joining(","));
                        queryConditionList.add(StrUtil.format("{}_id in({})", k, collect));

                    }
                }
                if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.DATE.getValue(), FormTypeEnum.DATE_TIME.getValue()
                )) {
                    List<String> list = JsonUtil.toList(String.class, o);


                    if (CollUtil.isNotEmpty(list)) {
                        queryConditionList.add(StrUtil.format("{} >=('{}')", k, list.get(0)));
                        queryConditionList.add(StrUtil.format("{} <=('{}')", k, list.get(1)));

                    }
                }
                if (StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.TIME.getValue()
                )) {
                    List<String> list = JsonUtil.toList(String.class, o);


                    if (CollUtil.isNotEmpty(list)) {
                        queryConditionList.add(StrUtil.format("{}_db >=('2000-01-01 {}')", k, list.get(0)));
                        queryConditionList.add(StrUtil.format("{}_db <=('2000-01-01 {}')", k, list.get(1)));

                    }
                }

            }
        }
        return queryConditionList;
    }

}
