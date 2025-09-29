package cc.flyflow.biz.form.impl;

import cc.flyflow.biz.form.FormStrategy;
import cc.flyflow.outer.api.constants.FormTypeEnum;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cn.hutool.core.lang.Dict;
import org.anyline.metadata.Column;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 处理空表单
 */
@Component
public class EmptyFormStrategyImpl implements InitializingBean, FormStrategy {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FormTypeEnum.EMPTY.getValue());

    }

    /**
     * 判断两个值是否一致
     *
     * @param v1 第一个值
     * @param v2 第二个值
     * @return true表示一致
     */
    @Override
    public boolean isSameValue(Object v1, Object v2) {
        return true;
    }

    /**
     * 获取创建表的列
     *
     * @param formItemVO
     * @return
     */
    @Override
    public List<Column> getDbDDLColumn(FormItemVO formItemVO) {
        List<Column> list = new ArrayList<>();


        return list;
    }

    /**
     * 查询sql的表字段
     *
     * @param formItemVO
     * @return
     */
    @Override
    public List<String> getDbInsertField(FormItemVO formItemVO) {
        return new ArrayList<>();
    }

    /**
     * 处理发起节点表单
     *
     * @param formItemVO
     * @param processParamMap
     * @param flowId
     * @param processInstanceId
     * @param formPerms
     */
    @Override
    public void handleStartNodeForm(FormItemVO formItemVO, Map<String, Object> processParamMap, String flowId, String processInstanceId, Map<String, String> formPerms) {

    }

    @Override
    public void handleFormBlankValue(FormItemVO formItemVO, Map<String, Object> variableMap) {

    }

    /**
     * 标记表单是否是空值
     *
     * @param formItemVO
     */
    @Override
    public void markFormIsBlank(FormItemVO formItemVO) {

    }

    /**
     * 设置表单值
     *
     * @param formItemVO
     * @param processParamMap
     */
    @Override
    public void handFormValue(FormItemVO formItemVO, Map<String, Object> processParamMap) {

    }

    /**
     * 插入sql的值
     *
     * @param formItemVO
     * @param value
     * @return
     */
    @Override
    public List<Object> getDbInsertValue(FormItemVO formItemVO, Object value) {
        return new ArrayList<>();
    }

    /**
     * 打印显示内容
     *
     * @param formItemVO
     * @param value
     * @return
     */
    @Override
    public String printShow(FormItemVO formItemVO, Object value) {
        return "";
    }

    /**
     * 数据的长度
     *
     * @param s
     * @return
     */
    @Override
    public int length(String s) {
        return 0;
    }

    /**
     * 获取excel显示内容
     *
     * @param s
     * @param index
     * @return
     */
    @Override
    public String getExcelDataShow(String s, int index) {
        return s;
    }

    /**
     * 获取流程详情 excel显示
     *
     * @param s
     * @return
     */
    @Override
    public String getProcessInstanceExcelShow(String s) {
        return s;
    }

    /**
     * 任务列表：待办任务 我的发起等 显示表单列表
     *
     * @param formItemVO
     * @param s
     * @param formValueShowList
     * @param permMap
     * @return
     */
    @Override
    public void buildTaskListFormShow(FormItemVO formItemVO, String s, List<Dict> formValueShowList, Map<String, String> permMap) {

    }

    /**
     * 判断是否为空
     *
     * @param value
     * @param formItemVO
     * @param paramMap
     * @return
     */
    @Override
    public boolean isBlank(Object value, FormItemVO formItemVO, Map<String, Object> paramMap) {
        return true;
    }

    /**
     * 从表单里获取表单值的map集合
     *
     * @param formItemVO
     * @return
     */
    @Override
    public Object getFormMapValue(FormItemVO formItemVO) {
         return null;
    }
}
