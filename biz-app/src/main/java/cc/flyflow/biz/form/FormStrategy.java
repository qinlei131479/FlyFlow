package cc.flyflow.biz.form;

import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.FormItemVO;
import org.anyline.metadata.Column;
import org.anyline.metadata.Index;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 表单接口
 */
public interface FormStrategy {

    /**
     * 策略注册方法
     *
     * @param key
     */
    default void afterPropertiesSet(String key) {
        FormStrategyFactory.register(key, this);
    }

    /**
     * 判断两个值是否一致
     * @param v1 第一个值
     * @param v2 第二个值
     * @return true表示一致
     */
    boolean isSameValue(Object v1,Object v2);

    /**
     * 获取创建表的列
     *
     * @param formItemVO
     * @return
     */
    List<Column> getDbDDLColumn(FormItemVO formItemVO);

    /**
     * 获取索引
     *
     * @param formItemVO
     * @return
     */
    default List<Index> getDbInex(FormItemVO formItemVO) {
        return new ArrayList<>();
    }

    /**
     * 处理空值
     *
     * @param value
     * @return
     */
    default Object handleBlankValue(Object value) {
        return value;
    }

    /**
     * 查询sql的表字段
     *
     * @param formItemVO
     * @return
     */
    List<String> getDbInsertField(FormItemVO formItemVO);

    /**
     * 插入sql的值
     *
     * @param formItemVO
     * @param value
     * @return
     */
    List<String> getDbInsertValue(FormItemVO formItemVO, Object value);

    /**
     * 检查字段格式
     *
     * @param value
     * @return
     */
    default R checkValue(Object value) {
        return R.success();
    }

    /**
     * 打印显示内容
     *
     * @param formItemVO
     * @param value
     * @return
     */
    String printShow(FormItemVO formItemVO, Object value);

    /**
     * 数据的长度
     *
     * @param s
     * @return
     */
    int length(String s);

    /**
     * 获取报表excel显示内容
     *
     * @param s
     * @param index
     * @return
     */
    String getExcelDataShow(String s, int index);

    /**
     * 获取流程详情 excel显示
     *
     * @param s
     * @return
     */
    String getProcessInstanceExcelShow(String s);

    /**
     * 判断是否为空
     *
     * @param value
     * @param formItemVO
     * @param paramMap
     * @return
     */
    default boolean isBlank(Object value, FormItemVO formItemVO, Map<String,Object> paramMap) {
        return value == null;
    }

}
