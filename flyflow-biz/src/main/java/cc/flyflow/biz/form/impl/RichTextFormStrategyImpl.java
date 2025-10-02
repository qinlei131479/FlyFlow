package cc.flyflow.biz.form.impl;

import cc.flyflow.biz.form.FormStrategy;
import cc.flyflow.outer.api.constants.FormTypeEnum;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.dto.form.RichTextValue;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import org.anyline.metadata.Column;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class RichTextFormStrategyImpl implements InitializingBean, FormStrategy {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FormTypeEnum.RICHTEXT.getValue());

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
        String jsonString1 = JsonUtil.toJSONString(v1);
        String jsonString2 = JsonUtil.toJSONString(v2);

        //都为空
        if (CharSequenceUtil.isAllBlank(jsonString1, jsonString2)) {
            return true;
        }
        //至少有一个不为空
        //如果有一个空的 肯定不一致
        if (CharSequenceUtil.isBlank(jsonString1) || CharSequenceUtil.isBlank(jsonString2)) {
            return false;
        }


        return CharSequenceUtil.equals(jsonString1, jsonString2);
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


        Column columnText = new Column(CharSequenceUtil.format("{}_text", formItemVO.getId()), "text", 0);
        columnText.setNullable(true);
        columnText.setComment(formItemVO.getName());

        list.add(columnText);

        Column columnHtml = new Column(CharSequenceUtil.format("{}_html", formItemVO.getId()), "text", 0);
        columnHtml.setNullable(true);
        columnHtml.setComment(formItemVO.getName());

        list.add(columnHtml);

        Column column = new Column(CharSequenceUtil.format("{}", formItemVO.getId()), "text", 0);
        column.setNullable(true);
        column.setComment(formItemVO.getName());
        list.add(column);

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
        return CollUtil.newArrayList(
                CharSequenceUtil.format("{}_text", formItemVO.getId()),
                CharSequenceUtil.format("{}_html", formItemVO.getId()),
                CharSequenceUtil.format("{}", formItemVO.getId())
        );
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
        if (value == null) {
            return new ArrayList<>();
        }

        RichTextValue richTextValue = JsonUtil.parseObject(JsonUtil.toJSONString(value), RichTextValue.class);

        assert richTextValue != null;
        return CollUtil.newArrayList(richTextValue.getText(), richTextValue.getHtml(),
                JsonUtil.toJSONString(value));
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

        RichTextValue richTextValue = JsonUtil.parseObject(JsonUtil.toJSONString(value), RichTextValue.class);
        return richTextValue.getHtml();
    }

    /**
     * 数据的长度
     *
     * @param s
     * @return
     */
    @Override
    public int length(String s) {
        return 1;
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


        RichTextValue richTextValue = JsonUtil.parseObject(s, RichTextValue.class);
        return richTextValue.getHtml();
    }

    /**
     * 获取流程详情 excel显示
     *
     * @param s
     * @return
     */
    @Override
    public String getProcessInstanceExcelShow(String s) {
        RichTextValue richTextValue = JsonUtil.parseObject(s, RichTextValue.class);
        return richTextValue.getHtml();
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

        RichTextValue richTextValue = JsonUtil.parseObject(JsonUtil.toJSONString(value), RichTextValue.class);
        return StrUtil.isBlankIfStr(richTextValue.getText());
    }
}
