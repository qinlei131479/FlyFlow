package com.cxygzl.biz.form.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.cxygzl.biz.form.FormStrategy;
import com.cxygzl.common.constants.FormTypeEnum;
import com.cxygzl.common.dto.R;
import com.cxygzl.common.dto.flow.FormItemVO;
import com.cxygzl.common.dto.flow.NodeUser;
import com.cxygzl.common.utils.JsonUtil;
import org.anyline.metadata.Column;
import org.anyline.metadata.Index;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class SelectDeptFormStrategyImpl implements InitializingBean, FormStrategy {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FormTypeEnum.SELECT_DEPT.getType());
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

        {
            Column column = new Column(StrUtil.format("{}_id", formItemVO.getId()), "varchar", 100);
            column.setNullable(true);
            column.setComment(formItemVO.getName());

            list.add(column);
        }


        {
            Column column = new Column(StrUtil.format("{}_name", formItemVO.getId()), "longtext", 0);
            column.setNullable(true);
            column.setComment(formItemVO.getName());

            list.add(column);
        }

        {
            Column column = new Column(StrUtil.format("{}_type", formItemVO.getId()), "varchar", 100);
            column.setNullable(true);
            column.setComment(formItemVO.getName());

            list.add(column);
        }

        {
            Column column = new Column(StrUtil.format("{}", formItemVO.getId()), "longtext", 0);
            column.setNullable(true);
            column.setComment(formItemVO.getName());

            list.add(column);
        }

        return list;
    }
    /**
     * 获取索引
     *
     * @param formItemVO
     * @return
     */
    @Override
    public List<Index> getDbInex(FormItemVO formItemVO) {
        org.anyline.metadata.Index value = new org.anyline.metadata.Index();
        String key = StrUtil.format("{}_id", formItemVO.getId());
        value.addColumn(key);
        value.setUnique(false);
        value.setName(StrUtil.format("idx_{}",key));
        return CollUtil.newArrayList(value);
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
                StrUtil.format("{}_id", formItemVO.getId()),
                StrUtil.format("{}_name", formItemVO.getId()),
                StrUtil.format("{}_type", formItemVO.getId()),
                StrUtil.format("{}",
                        formItemVO.getId()));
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

        List<NodeUser> nodeUserList = BeanUtil.copyToList(com.cxygzl.common.utils.JsonUtil.toList(value), NodeUser.class);

        if (CollUtil.isEmpty(nodeUserList)) {
            return null;
        }
        String id = nodeUserList.stream().map(w -> w.getId()).collect(Collectors.joining("||"));
        String name = nodeUserList.stream().map(w -> w.getName()).collect(Collectors.joining("||"));
        String type = nodeUserList.stream().map(w -> w.getType()).collect(Collectors.joining("||"));

        return CollUtil.newArrayList(id, name, type, JsonUtil.toJSONString(nodeUserList));
    }

    /**
     * 检查字段格式
     *
     * @param value
     * @return
     */
    @Override
    public R checkValue(Object value) {
        try {
            List<NodeUser> nodeUserList = BeanUtil.copyToList(com.cxygzl.common.utils.JsonUtil.toList(value), NodeUser.class);
            if(nodeUserList.size()>1){
                return R.fail("字段格式错误");
            }
            return R.success();

        } catch (Exception e) {

        }
        return R.fail("字段格式错误");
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
        List<NodeUser> nodeUserList = BeanUtil.copyToList(com.cxygzl.common.utils.JsonUtil.toList(value), NodeUser.class);
        if(CollUtil.isEmpty(nodeUserList)){
            return null;
        }
        if (nodeUserList.size() < 3) {
            return nodeUserList.stream().map(w -> w.getName()).collect(Collectors.joining(","));
        }
        String collect = nodeUserList.subList(0, 2).stream().map(w -> w.getName()).collect(Collectors.joining(","));
        return StrUtil.format("{} 等{}个",collect,nodeUserList.size());
    }

    /**
     * 数据的长度
     *
     * @param s
     * @return
     */
    @Override
    public int length(String s) {
        List<NodeUser> nodeUserList = JsonUtil.parseArray(s, NodeUser.class);

        return nodeUserList.size();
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
        List<NodeUser> nodeUserList = JsonUtil.parseArray(s, NodeUser.class);

        return nodeUserList.get(index).getName();
    }

    /**
     * 获取流程详情 excel显示
     *
     * @param s
     * @return
     */
    @Override
    public String getProcessInstanceExcelShow(String s) {
        List<NodeUser> nodeUserList = JsonUtil.parseArray(s, NodeUser.class);
        return nodeUserList.stream().map(w->w.getName()).collect(Collectors.joining(","));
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
        if(value==null){
            return true;
        }
        List<NodeUser> nodeUserList = JsonUtil.parseArray(value.toString(), NodeUser.class);

        return CollUtil.isEmpty(nodeUserList);
    }
}
