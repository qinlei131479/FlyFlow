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
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.row.Db;
import com.mybatisflex.core.row.Row;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.anyline.metadata.Column;
import org.anyline.metadata.MasterTable;
import org.anyline.metadata.Table;
import org.anyline.service.AnylineService;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
@ConditionalOnProperty(name = "report.store", havingValue = "mysql", matchIfMissing = false)
public class MySqlDbReportStrategy implements ReportStrategy, InitializingBean {


    @Resource
    public AnylineService<?> anylineService;

    /**
     * 构建mybatis-flex的查询条件
     *
     * @param param
     * @param formItemVOList
     * @return
     */
    private static QueryWrapper buildSqlConditionListOfMF(Map<String, Object> param, List<FormItemVO> formItemVOList) {

        QueryWrapper queryWrapper = QueryWrapper.create();

        for (Map.Entry<String, Object> entry : param.entrySet()) {
            String k = entry.getKey();
            Object o = entry.getValue();

            if (CharSequenceUtil.equalsAny(k, "pageNum", "pageSize") || o == null) {
                continue;
            }

            if (CharSequenceUtil.equalsAny(k, "user_id")) {

                List<NodeUser> nodeUserList = JsonUtil.toList(NodeUser.class, o);

                if (CollUtil.isNotEmpty(nodeUserList)) {
                    List<String> collect = nodeUserList.stream().map(NodeUser::getId).toList();
                    queryWrapper.in(k, collect);

                }

            } else if (CharSequenceUtil.equalsAny(k, "status", "result")) {
                List<SelectValue> list = JsonUtil.toList(SelectValue.class, o);
                if (CollUtil.isNotEmpty(list)) {
                    queryWrapper.in(k, list.stream().map(SelectValue::getKey).collect(Collectors.toSet()));
                }

            } else if (CharSequenceUtil.equalsAny(k, "create_time", "finish_time")) {
                List<String> list = JsonUtil.toList(String.class, o);
                if (CollUtil.isNotEmpty(list)) {
                    queryWrapper.ge(CharSequenceUtil.format("{}", k), list.get(0));
                    queryWrapper.le(CharSequenceUtil.format("{}", k), list.get(1));
                }

            } else {
                FormItemVO formItemVO = formItemVOList.stream().filter(w -> CharSequenceUtil.equals(w.getId(), k)).findFirst().orElse(null);

                if (formItemVO == null) {
                    continue;
                }
                if (CharSequenceUtil.equalsAny(formItemVO.getType(), FormTypeEnum.SINGLE_SELECT.getValue()
                )) {
                    //多选
                    List<SelectValue> list = JsonUtil.toList(SelectValue.class, o);

                    if (CollUtil.isNotEmpty(list)) {

                        queryWrapper.in(CharSequenceUtil.format("{}_key", k), list.stream().map(SelectValue::getKey).collect(Collectors.toSet()));
                    }
                }
                if (CharSequenceUtil.equalsAny(formItemVO.getType(), FormTypeEnum.SELECT_USER.getValue(),
                        FormTypeEnum.SELECT_DEPT.getValue()
                )) {

                    List<NodeUser> nodeUserList = JsonUtil.toList(NodeUser.class, o);

                    if (CollUtil.isNotEmpty(nodeUserList)) {
                        List<String> collect = nodeUserList.stream().map(NodeUser::getId).toList();

                        queryWrapper.in(CharSequenceUtil.format("{}_id", k), collect);


                    }
                }
                if (CharSequenceUtil.equalsAny(formItemVO.getType(), FormTypeEnum.DATE.getValue())) {
                    List<String> list = JsonUtil.toList(String.class, o);


                    if (CollUtil.isNotEmpty(list)) {
                        queryWrapper.ge(k, DateUtil.parseDate(list.get(0)));
                        queryWrapper.le(k, DateUtil.endOfDay(DateUtil.parseDate(list.get(1))));

                    }
                }
                if (CharSequenceUtil.equalsAny(formItemVO.getType(), FormTypeEnum.DATE_TIME.getValue()
                )) {
                    List<String> list = JsonUtil.toList(String.class, o);


                    if (CollUtil.isNotEmpty(list)) {
                        queryWrapper.ge(k, DateUtil.parseDateTime(list.get(0)));
                        queryWrapper.le(k, DateUtil.parseDateTime(list.get(1)));

                    }
                }
                if (CharSequenceUtil.equalsAny(formItemVO.getType(), FormTypeEnum.TIME.getValue()
                )) {
                    List<String> list = JsonUtil.toList(String.class, o);
                    if (CollUtil.isNotEmpty(list)) {
                        queryWrapper.ge(CharSequenceUtil.format("{}_db", k),
                                DateUtil.parseDateTime(CharSequenceUtil.format("2000-01-01 {}", list.get(0))));
                        queryWrapper.le(CharSequenceUtil.format("{}_db", k),
                                DateUtil.parseDateTime(CharSequenceUtil.format("2000-01-01 {}", list.get(1))));

                    }
                }

            }
        }
        return queryWrapper;
    }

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

        Table<MasterTable> table = FormStrategyFactory.buildDDLSql(formItemVOList, uniqueId, CharSequenceUtil.format("流程报表：{}", processName));
        anylineService.ddl().create(table);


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


        Table<MasterTable> table = anylineService.metadata().table(CharSequenceUtil.format("tb_{}", uniqueId));
        if (table == null) {
            //表不存在
            createDbTable(formItemVOList, processName, uniqueId);
            table = anylineService.metadata().table(CharSequenceUtil.format("tb_{}", uniqueId));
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
        Row row = FormStrategyFactory.buildInsertSql(formItemVOList, processInstanceRecord.getFlowId(),
                processInstanceRecord.getProcessInstanceId(),
                paramMap, processInstanceRecord.getTenantId(),
                processInstanceRecord.getStatus(), processInstanceRecord.getUserId());


        long snowflakeNextId = IdUtil.getSnowflakeNextId();
        row.put("id", Convert.toStr(snowflakeNextId));


        Db.insert(CharSequenceUtil.format("tb_{}", uniqueId), row);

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
    public void updateDataToDb(List<FormItemVO> formItemVOList, String flowId, String processInstanceId, String uniqueId, Map<String, Object> paramMap, Integer status, Integer result, Date finishTime, String userId) {
        String tenantId = TenantUtil.get();

        //查询报表行数据
        String tableName = CharSequenceUtil.format("tb_{}", uniqueId);

        Row row = Db.selectOneByMap(tableName, Dict.create().set("process_instance_id", processInstanceId).set("tenant_id",
                tenantId));
        FormStrategyFactory.buildUpdateSql(formItemVOList,
                paramMap, status,
                result, row, finishTime
        );


        String key = "id";
        Object id = row.get("id");
        if (id == null) {
            id = row.get("ID");
            key = "ID";
        }
        Db.updateByQuery(tableName, row, QueryWrapper.create().eq(key, id));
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
    public R<PageResultDto<Map<String, Object>>> queryDataList(Map<String, Object> param, Process process, int pageNum, int pageSize) {
        String uniqueId = process.getUniqueId();

        String tableName = CharSequenceUtil.format("tb_{}", uniqueId);


        String formItems = process.getFormItems();
        List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItems, FormItemVO.class);
        //构建查询条件
        QueryWrapper queryWrapper = buildSqlConditionListOfMF(param, formItemVOList).orderBy("create_time", false);

        Page<Row> paginated = Db.paginate(tableName, new Page<>(pageNum, pageSize), queryWrapper);


        List<Row> rows = paginated.getRecords();

        List<Map<String, Object>> records = new ArrayList<>();

        for (Row row : rows) {

            Map<String, Object> map = new HashMap<>();
            for (Map.Entry<String, Object> entry : row.entrySet()) {

                //默认去小写 mysql8返回了大写
                Object value = entry.getValue();
                log.debug("报表数据类型：{}", value == null ? null : value.getClass().getCanonicalName());
                map.put(entry.getKey().toLowerCase(), value);
            }
            records.add(map);

        }

        PageResultDto<Map<String, Object>> pageResultDto = new PageResultDto<>(paginated.getTotalRow(), records);
        return R.success(pageResultDto);
    }

}
