package cc.flyflow.biz.form;

import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.FormItemVO;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.row.Row;
import org.anyline.entity.DataRow;
import org.anyline.entity.OriginRow;
import org.anyline.metadata.Column;
import org.anyline.metadata.Index;
import org.anyline.metadata.Table;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


public class FormStrategyFactory {

    private static final Map<String, FormStrategy> STRATEGY_CONCURRENT_HASH_MAP = new ConcurrentHashMap<>();

    /**
     * 提供获取策略的方法
     *
     * @param key
     * @return
     */
    public static FormStrategy getStrategy(String key) {
        FormStrategy formStrategy = STRATEGY_CONCURRENT_HASH_MAP.get(key);
        return formStrategy;
    }

    /**
     * 在Bean属性初始化后执行该方法
     *
     * @param key          表单类型
     * @param formStrategy 表单实现类
     */
    public static void register(String key, FormStrategy formStrategy) {
        STRATEGY_CONCURRENT_HASH_MAP.put(key, formStrategy);
    }

    /**
     * 获取索引
     *
     * @param formItemVOList
     * @param uniqueId
     * @return
     */
    public static List<org.anyline.metadata.Index> getDbIndexList(List<FormItemVO> formItemVOList, String uniqueId) {
        //添加索引
        List<org.anyline.metadata.Index> indexList = new ArrayList<>();
        {
            org.anyline.metadata.Index value = new org.anyline.metadata.Index();
            value.addColumn("finish_time");
            value.setUnique(false);
            value.setName("idx_finish_time");
            indexList.add(value);
        }
        {
            org.anyline.metadata.Index value = new org.anyline.metadata.Index();
            value.addColumn("create_time");
            value.setUnique(false);
            value.setName("idx_create_time");
            indexList.add(value);
        }
        {
            org.anyline.metadata.Index value = new org.anyline.metadata.Index();
            value.addColumn("process_instance_id");
            value.setUnique(false);
            value.setName("idx_process_instance_id");
            indexList.add(value);
        }

        {
            org.anyline.metadata.Index value = new org.anyline.metadata.Index();
            value.addColumn("flow_id");
            value.setUnique(false);
            value.setName("idx_flow_id");

            indexList.add(value);

        }

        {
            org.anyline.metadata.Index value = new org.anyline.metadata.Index();
            value.addColumn("tenant_id");
            value.setUnique(false);
            value.setName("idx_tenant_id");

            indexList.add(value);

        }

        {
            org.anyline.metadata.Index value = new org.anyline.metadata.Index();
            value.addColumn("user_id");
            value.setUnique(false);
            value.setName("idx_user_id");

            indexList.add(value);

        }

        {
            org.anyline.metadata.Index value = new org.anyline.metadata.Index();
            value.addColumn("status");
            value.setUnique(false);
            value.setName("idx_status");

            indexList.add(value);

        }

        {
            org.anyline.metadata.Index value = new org.anyline.metadata.Index();
            value.addColumn("result");
            value.setUnique(false);
            value.setName("idx_result");
            indexList.add(value);

        }

        for (FormItemVO formItemVO : formItemVOList) {
            FormStrategy strategy = getStrategy(formItemVO.getType());
            if (strategy == null) {
                continue;
            }
            List<Index> dbInex = strategy.getDbInex(formItemVO);
            indexList.addAll(dbInex);

        }


        return indexList;
    }


    /**
     * 获取创建sql语句
     *
     * @param formItemVOList
     * @param uniqueId
     * @param processName
     * @return
     */
    public static Table buildDDLSql(List<FormItemVO> formItemVOList, String uniqueId, String processName) {

        Table table = new Table(StrUtil.format("tb_{}", uniqueId));
        table.setComment(processName);
        table.addColumn("id", "varchar").setPrecision(100).setPrimaryKey(true).setComment("id主键");
        table.addColumn("create_time", "datetime").setComment("创建时间");
        table.addColumn("update_time", "datetime").setComment("修改时间");
        table.addColumn("finish_time", "datetime").setComment("结束时间");
        table.addColumn("del_flag", "tinyint").setComment("是否删除").setPrecision(1).setDefaultValue(0);
        table.addColumn("process_instance_id", "varchar").setComment("流程实例id").setPrecision(100).setNullable(false).setIndex(true);
        table.addColumn("flow_id", "varchar").setPrecision(100).setComment("流程id").setNullable(false).setIndex(true);
        table.addColumn("tenant_id", "varchar").setComment("租户id").setPrecision(100).setNullable(false).setIndex(true);
        table.addColumn("user_id", "varchar").setComment("发起人id").setPrecision(100).setNullable(false).setIndex(true);
        table.addColumn("status", "int").setPrecision(11).setComment("流程状态").setNullable(false).setIndex(true);
        table.addColumn("result", "int").setPrecision(11).setComment("流程结果").setNullable(true).setIndex(true);


        for (FormItemVO formItemVO : formItemVOList) {
            FormStrategy strategy = getStrategy(formItemVO.getType());
            if (strategy == null) {
                continue;
            }
            List<Column> columnList = strategy.getDbDDLColumn(formItemVO);
            for (Column column : columnList) {
                table.addColumn(column);
            }
        }


        return table;
    }

    /**
     * 检查字段格式
     *
     * @param formItemVOList
     * @param paramMap
     * @return
     */
    public static R checkValue(List<FormItemVO> formItemVOList, Map<String, Object> paramMap) {
        for (FormItemVO formItemVO : formItemVOList) {
            FormStrategy strategy = FormStrategyFactory.getStrategy(formItemVO.getType());
            if (strategy == null) {
                continue;
            }
            Object o = paramMap.get(formItemVO.getId());
            if (o == null || StrUtil.isBlankIfStr(o)) {
                continue;
            }
            R r = strategy.checkValue(o, formItemVO);
            if (!r.isOk()) {
                return R.fail(StrUtil.format("{}格式校验错误：{}", formItemVO.getName(), r.getMsg()));
            }
        }
        return R.success();
    }

    /**
     * 构建插入sql'语句
     *
     * @param formItemVOList
     * @param flowId
     * @param processInstanceId
     * @param paramMap
     * @param tenantId
     * @param processInstanceStatus
     * @param userId
     * @return
     */
    public static DataRow buildInsertSql(List<FormItemVO> formItemVOList, String flowId, String processInstanceId,
                                         Map<String, Object> paramMap, String tenantId, int processInstanceStatus,
                                         String userId) {
        DataRow dataRow = new OriginRow();

        for (FormItemVO formItemVO : formItemVOList) {
            Object value = paramMap.get(formItemVO.getId());
            if (value == null || StrUtil.isBlankIfStr(value)) {
                continue;
            }

            FormStrategy strategy = FormStrategyFactory.getStrategy(formItemVO.getType());
            if (strategy == null) {
                continue;
            }
            List<String> fieldList = strategy.getDbInsertField(formItemVO);
            List<Object> valueList = strategy.getDbInsertValue(formItemVO,
                    value);

            if (CollUtil.isEmpty(valueList)) {
                continue;
            }

            int index = 0;
            for (String s : fieldList) {
                dataRow.put(s, valueList.get(index));
                index++;
            }


        }


        dataRow.put("process_instance_id", processInstanceId);
        dataRow.put("flow_id", flowId);
        dataRow.put("tenant_id", tenantId);
        dataRow.put("user_id", userId);
        dataRow.put("status", processInstanceStatus);
        dataRow.put("create_time", new Date());
        dataRow.put("update_time",new Date());


        return dataRow;
    }

    /**
     * 构建修改的sql'语句
     *
     * @param formItemVOList
     * @param paramMap
     * @param processInstanceStatus
     * @param result
     * @param finishTime
     * @return
     */
    public static void buildUpdateSql(List<FormItemVO> formItemVOList,
                                      Map<String, Object> paramMap, Integer processInstanceStatus, Integer result,
                                      DataRow dataRow, Date finishTime) {

        for (FormItemVO formItemVO : formItemVOList) {
            Object value = paramMap.get(formItemVO.getId());
            if (value == null || StrUtil.isBlankIfStr(value)) {
                continue;
            }

            FormStrategy strategy = FormStrategyFactory.getStrategy(formItemVO.getType());
            if (strategy == null) {
                continue;
            }
            List<String> fieldList = strategy.getDbInsertField(formItemVO);
            List<Object> valueList = strategy.getDbInsertValue(formItemVO,
                    value);

            if (CollUtil.isEmpty(valueList)) {
                continue;
            }

            int index = 0;
            for (String s : fieldList) {
                Object value1 = valueList.get(index);
                dataRow.set(s, value1);
                index++;
            }


        }
        if (processInstanceStatus != null) {
            dataRow.set("status", processInstanceStatus);
        }
        if (result != null) {
            dataRow.set("result", result);
        }
        dataRow.set("update_time", new Date());
        if (finishTime != null) {
            dataRow.set("finish_time", finishTime);
        }

    }

    /**
     * 构建修改的sql'语句
     *
     * @param formItemVOList
     * @param paramMap
     * @param processInstanceStatus
     * @param result
     * @param finishTime
     * @return
     */
    public static void buildUpdateSql(List<FormItemVO> formItemVOList,
                                      Map<String, Object> paramMap, Integer processInstanceStatus, Integer result,
                                      Row dataRow, Date finishTime) {

        for (FormItemVO formItemVO : formItemVOList) {
            Object value = paramMap.get(formItemVO.getId());
            if (value == null || StrUtil.isBlankIfStr(value)) {
                continue;
            }

            FormStrategy strategy = FormStrategyFactory.getStrategy(formItemVO.getType());
            if (strategy == null) {
                continue;
            }
            List<String> fieldList = strategy.getDbInsertField(formItemVO);
            List<Object> valueList = strategy.getDbInsertValue(formItemVO,
                    value);

            if (CollUtil.isEmpty(valueList)) {
                continue;
            }

            int index = 0;
            for (String s : fieldList) {
                Object value1 = valueList.get(index);

                if(dataRow.get(s.toUpperCase())!=null){
                    dataRow.set(s.toUpperCase(), value1);

                }else{
                    dataRow.set(s, value1);
                }

                index++;
            }


        }
        if (processInstanceStatus != null) {
            String s="status";

            if(dataRow.get(s.toUpperCase())!=null){
                dataRow.set(s.toUpperCase(), processInstanceStatus);

            }else{
                dataRow.set(s, processInstanceStatus);
            }
        }
        if (result != null) {

            String s="result";

            if(dataRow.get(s.toUpperCase())!=null){
                dataRow.set(s.toUpperCase(), result);

            }else{
                dataRow.set(s, result);
            }

        }
        {
            String s="update_time";

            if(dataRow.get(s.toUpperCase())!=null){
                dataRow.set(s.toUpperCase(), new Date());

            }else{
                dataRow.set(s, new Date());
            }
        }
        if (finishTime != null) {
            String s="finish_time";
            if(dataRow.get(s.toUpperCase())!=null){
                dataRow.set(s.toUpperCase(), finishTime);

            }else{
                dataRow.set(s, finishTime);
            }
        }

    }

    /**
     * 数据长度
     *
     * @param s
     * @param formType
     * @return
     */
    public static int length(String s, String formType) {
        if (StrUtil.isBlank(s)) {
            return 0;
        }
        return getStrategy(formType).length(s);
    }


}
