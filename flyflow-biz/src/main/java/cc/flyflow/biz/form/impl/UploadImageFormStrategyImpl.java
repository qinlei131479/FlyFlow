package cc.flyflow.biz.form.impl;

import cc.flyflow.biz.form.FormStrategy;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.FormTypeEnum;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.dto.form.UploadValue;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import org.anyline.metadata.Column;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class UploadImageFormStrategyImpl implements InitializingBean, FormStrategy {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FormTypeEnum.UPLOAD_IMAGE.getValue());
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
        List<UploadValue> list1 = JsonUtil.parseArray(jsonString1, UploadValue.class);
        List<UploadValue> list2 = JsonUtil.parseArray(jsonString2, UploadValue.class);
        if (list1.size() != list2.size()) {
            //数量不一致 肯定不匹配
            return false;
        }
        for (int i = 0; i < list1.size(); i++) {
            //挨个判断每个值
            UploadValue relatedProcessValue1 = list1.get(i);
            UploadValue relatedProcessValue2 = list2.get(i);
            if (!relatedProcessValue1.getUrl().equals(relatedProcessValue2.getUrl())) {
                return false;
            }
        }


        return true;
    }

    /**
     * 任务列表：待办任务 我的发起等 显示表单列表
     *
     * @param formItemVO        表单项目
     * @param s                 表单值 字符串格式
     * @param formValueShowList
     * @param permMap           表单权限集合
     * @return
     */
    @Override
    public void buildTaskListFormShow(FormItemVO formItemVO, String s, List<Dict> formValueShowList, Map<String, String> permMap) {
        if (CharSequenceUtil.isBlank(s)) {
            formValueShowList.add(Dict.create().set("key", formItemVO.getName()).set("label", ""));
            return;
        }
        String perm = permMap.get(formItemVO.getId());
        if (CharSequenceUtil.isBlank(perm) || FlyFlowConstant.FormPermClass.HIDE.equals(perm)) {
            return;
        }

        List<UploadValue> uploadValueList = BeanUtil.copyToList(JsonUtil.toList(s), UploadValue.class);

        if (CollUtil.isEmpty(uploadValueList)) {
            formValueShowList.add(Dict.create().set("key", formItemVO.getName()).set("label", ""));

            return;
        }

        formValueShowList.add(Dict.create().set("key", formItemVO.getName()).set("label", StrUtil.format("{}个图片",uploadValueList.size())));
    }

    /**
     * 获取表单空值
     *
     * @param formItemVO
     * @return
     */
    @Override
    public Object getBlankValue(FormItemVO formItemVO) {
        return new ArrayList<>();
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


        Column columnUrl = new Column(CharSequenceUtil.format("{}_url", formItemVO.getId()), "text", 0);
        columnUrl.setNullable(true);
        columnUrl.setComment(formItemVO.getName());

        list.add(columnUrl);

        Column columnName = new Column(CharSequenceUtil.format("{}_name", formItemVO.getId()), "text", 0);
        columnName.setNullable(true);
        columnName.setComment(formItemVO.getName());

        list.add(columnName);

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
                CharSequenceUtil.format("{}_url", formItemVO.getId()),
                CharSequenceUtil.format("{}_name", formItemVO.getId()),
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

        List<UploadValue> uploadValueList = BeanUtil.copyToList(JsonUtil.toList(value), UploadValue.class);

        if (CollUtil.isEmpty(uploadValueList)) {
            return new ArrayList<>();
        }
        String url = uploadValueList.stream().map(UploadValue::getUrl).collect(Collectors.joining("||"));
        String name = uploadValueList.stream().map(UploadValue::getName).collect(Collectors.joining("||"));

        return CollUtil.newArrayList(url, name, JsonUtil.toJSONString(uploadValueList));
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
        List<UploadValue> uploadValueList = BeanUtil.copyToList(JsonUtil.toList(value), UploadValue.class);
        if (CollUtil.isEmpty(uploadValueList)) {
            return null;
        }

        return CharSequenceUtil.format("{}个", uploadValueList.size());
    }

    /**
     * 数据的长度
     *
     * @param s
     * @return
     */
    @Override
    public int length(String s) {
        List<UploadValue> list = JsonUtil.parseArray(s, UploadValue.class);

        return list.size();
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
        List<UploadValue> list = JsonUtil.parseArray(s, UploadValue.class);

        return list.get(index).getUrl();
    }

    /**
     * 获取流程详情 excel显示
     *
     * @param s
     * @return
     */
    @Override
    public String getProcessInstanceExcelShow(String s) {
        List<UploadValue> list = JsonUtil.parseArray(s, UploadValue.class);

        return list.stream().map(UploadValue::getUrl).collect(Collectors.joining("\r\n\r\n\r\n\r\n"));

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
        List<UploadValue> nodeUserList = JsonUtil.parseArray(JsonUtil.toJSONString(value), UploadValue.class);

        return CollUtil.isEmpty(nodeUserList);
    }
}
