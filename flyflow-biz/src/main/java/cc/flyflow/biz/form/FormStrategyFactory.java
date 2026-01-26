package cc.flyflow.biz.form;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.row.Row;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.anyline.metadata.Column;
import org.anyline.metadata.Index;
import org.anyline.metadata.MasterTable;
import org.anyline.metadata.Table;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static cc.flyflow.outer.api.constants.DbKeyWordPool.*;

/**
 * @author xiaoge
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class FormStrategyFactory {

    private static final Map<String, FormStrategy> STRATEGY_CONCURRENT_HASH_MAP = new ConcurrentHashMap<>();

    /**
     * 提供获取策略的方法
     *
     * @param key
     * @return
     */
    public static FormStrategy getStrategy(String key) {
        return STRATEGY_CONCURRENT_HASH_MAP.get(key);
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
     * 获取创建sql语句
     *
     * @param formItemVOList
     * @param uniqueId
     * @param processName
     * @return
     */
    public static Table<MasterTable> buildDDLSql(List<FormItemVO> formItemVOList, String uniqueId, String processName) {

        Table<MasterTable> table = new Table<>(CharSequenceUtil.format("tb_{}", uniqueId));
        table.setComment(processName);
        table.addColumn("id", VARCHAR).setPrecision(100).setPrimaryKey(true).setComment("id主键");
        table.addColumn("create_time", DATE_TIME).setComment("创建时间");
        table.addColumn(UPDATE_TIME, DATE_TIME).setComment("修改时间");
        table.addColumn("finish_time", DATE_TIME).setComment("结束时间");
        table.addColumn("del_flag", "tinyint").setComment("是否删除").setPrecision(1).setDefaultValue(0);
        table.addColumn("process_instance_id", VARCHAR).setComment("流程实例id").setPrecision(100).setNullable(false).setIndex(true);
        table.addColumn("flow_id", VARCHAR).setPrecision(100).setComment("流程id").setNullable(false).setIndex(true);
        table.addColumn("tenant_id", VARCHAR).setComment("租户id").setPrecision(100).setNullable(false).setIndex(true);
        table.addColumn("user_id", VARCHAR).setComment("发起人id").setPrecision(100).setNullable(false).setIndex(true);
        table.addColumn(STATUS, "int").setPrecision(11).setComment("流程状态").setNullable(false).setIndex(true);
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
        //添加索引
        Index idx_process_instance_id = new Index(StrUtil.format("idx_process_instance_id_{}_{}", RandomUtil.randomString(5),System.currentTimeMillis()));
        idx_process_instance_id.addColumn("process_instance_id");
        table.add(idx_process_instance_id);

        //添加索引
        Index idx_flow_id = new Index(StrUtil.format("idx_flow_id_{}_{}", RandomUtil.randomString(5),System.currentTimeMillis()));
        idx_flow_id.addColumn("flow_id");
        table.add(idx_flow_id);

        //添加索引
        Index idx_result = new Index(StrUtil.format("idx_result_{}_{}", RandomUtil.randomString(5),System.currentTimeMillis()));
        idx_result.addColumn("result");
        table.add(idx_result);

        //添加索引
        Index idx_user_id = new Index(StrUtil.format("idx_user_id_{}_{}", RandomUtil.randomString(5),System.currentTimeMillis()));
        idx_user_id.addColumn("user_id");
        table.add(idx_user_id);


        return table;
    }

    /**
     * 检查字段格式
     *
     * @param formItemVOList
     * @param paramMap
     * @return
     */
    public static R<Object> checkValue(List<FormItemVO> formItemVOList, Map<String, Object> paramMap) {
        for (FormItemVO formItemVO : formItemVOList) {
            FormStrategy strategy = FormStrategyFactory.getStrategy(formItemVO.getType());
            Object o = paramMap.get(formItemVO.getId());
            if (strategy == null || StrUtil.isBlankIfStr(o)) {
                continue;
            }
            R<Object> r = strategy.checkValue(o, formItemVO);
            if (!r.isOk()) {
                return R.fail(CharSequenceUtil.format("{}格式校验错误：{}", formItemVO.getName(), r.getMsg()));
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
    public static Row buildInsertSql(List<FormItemVO> formItemVOList, String flowId, String processInstanceId,
                                     Map<String, Object> paramMap, String tenantId, int processInstanceStatus,
                                     String userId) {
        Row dataRow = new Row();

        for (FormItemVO formItemVO : formItemVOList) {
            Object value = paramMap.get(formItemVO.getId());
            FormStrategy strategy = FormStrategyFactory.getStrategy(formItemVO.getType());
            if (StrUtil.isBlankIfStr(value) || strategy == null) {
                continue;
            }


            List<String> fieldList = strategy.getDbInsertField(formItemVO);
            List<Object> valueList = strategy.getDbInsertValue(formItemVO,
                    value);

            if (CollUtil.isNotEmpty(valueList)) {
                int index = 0;
                for (String s : fieldList) {
                    dataRow.put(s, valueList.get(index));
                    index++;
                }
            }


        }


        dataRow.put("process_instance_id", processInstanceId);
        dataRow.put("flow_id", flowId);
        dataRow.put("tenant_id", tenantId);
        dataRow.put("user_id", userId);
        dataRow.put(STATUS, processInstanceStatus);
        dataRow.put("create_time", new Date());
        dataRow.put(UPDATE_TIME, new Date());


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
                                      Row dataRow, Date finishTime) {

        for (FormItemVO formItemVO : formItemVOList) {
            Object value = paramMap.get(formItemVO.getId());
            FormStrategy strategy = FormStrategyFactory.getStrategy(formItemVO.getType());
            if (StrUtil.isBlankIfStr(value) || strategy == null) {
                continue;
            }


            List<String> fieldList = strategy.getDbInsertField(formItemVO);
            List<Object> valueList = strategy.getDbInsertValue(formItemVO,
                    value);

            if (CollUtil.isNotEmpty(valueList)) {
                int index = 0;
                for (String s : fieldList) {
                    Object value1 = valueList.get(index);

                    if (dataRow.get(s.toUpperCase()) != null) {
                        dataRow.set(s.toUpperCase(), value1);

                    } else {
                        dataRow.set(s, value1);
                    }

                    index++;
                }
            }


        }
        handleProcessInstanceStatus(processInstanceStatus, dataRow);
        handleResult(result, dataRow);


        handleUpdateTime(dataRow, UPDATE_TIME, new Date());

        handleUpdateTime(dataRow, "finish_time", finishTime);


    }

    private static void handleUpdateTime(Row dataRow, String updateTime, Date value) {
        if (value == null) {
            return;
        }
        if (dataRow.get(updateTime.toUpperCase()) != null) {
            dataRow.set(updateTime.toUpperCase(), value);

        } else {
            dataRow.set(updateTime, value);
        }
    }

    private static void handleResult(Integer result, Row dataRow) {
        if (result != null) {

            String s = "result";

            if (dataRow.get(s.toUpperCase()) != null) {
                dataRow.set(s.toUpperCase(), result);

            } else {
                dataRow.set(s, result);
            }

        }
    }

    private static void handleProcessInstanceStatus(Integer processInstanceStatus, Row dataRow) {
        if (processInstanceStatus != null) {


            if (dataRow.get(STATUS.toUpperCase()) != null) {
                dataRow.set(STATUS.toUpperCase(), processInstanceStatus);

            } else {
                dataRow.set(STATUS, processInstanceStatus);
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
        if (CharSequenceUtil.isBlank(s)) {
            return 0;
        }
        return getStrategy(formType).length(s);
    }


}
