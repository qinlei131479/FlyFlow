package cc.flyflow.biz.form.impl;

import cc.flyflow.biz.form.FormStrategy;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.common.constants.FormTypeEnum;
import cc.flyflow.common.dto.flow.FormItemVO;
import cc.flyflow.common.utils.JsonUtil;
import org.anyline.metadata.Column;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class ArrangementFormStrategyImpl implements InitializingBean, FormStrategy {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FormTypeEnum.ARRANGEMENT.getType());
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

        Object oriForm = formItemVO.getProps().getOriForm();
        List<List<FormItemVO>> formList = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });
        List<Column> list = new ArrayList<>();

        for (List<FormItemVO> formItemVOS : formList) {
            for (FormItemVO itemVO : formItemVOS) {
                List<Column> dbDDLColumn = FormStrategyFactory.getStrategy(itemVO.getType()).getDbDDLColumn(itemVO);
                list.addAll(dbDDLColumn);
            }
        }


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

        Object oriForm = formItemVO.getProps().getOriForm();
        List<List<FormItemVO>> formList = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });
        List<String> list = new ArrayList<>();

        for (List<FormItemVO> formItemVOS : formList) {
            for (FormItemVO itemVO : formItemVOS) {
                List<String> dbDDLColumn = FormStrategyFactory.getStrategy(itemVO.getType()).getDbInsertField(itemVO);
                list.addAll(dbDDLColumn);
            }
        }
        return list;
    }

    /**
     * 插入sql的值
     *
     * @param formItemVO
     * @param value
     * @return
     */
    @Override
    public List<String> getDbInsertValue(FormItemVO formItemVO, Object value) {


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
        if (value == null) {
            return null;
        }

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
        return null;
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
        if (value == null) {
            return true;
        }

        List<Map<String, Object>> valueMapList = JsonUtil.parseObject(JsonUtil.toJSONString(value), new JsonUtil.TypeReference<List<Map<String, Object>>>() {
        });

        Object oriForm = formItemVO.getProps().getOriForm();
        List<List<FormItemVO>> formList = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });

        boolean allBlank = true;

        int index = 0;
//只要有一个不为空 就是不为空
        for (List<FormItemVO> formItemVOS : formList) {

            Map<String, Object> map = valueMapList.get(index);

            for (FormItemVO itemVO : formItemVOS) {
                FormStrategy strategy = FormStrategyFactory.getStrategy(itemVO.getType());
                boolean blank = strategy.isBlank(map.get(itemVO.getId()),
                        itemVO, map);
                if (!blank) {
                    allBlank = false;
                    break;
                }

            }
            index++;
        }
        return allBlank;
    }
}
