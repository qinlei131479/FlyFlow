package cc.flyflow.biz.form.impl;

import cc.flyflow.biz.form.FormStrategy;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.inner.api.utils.UserUtil;
import cc.flyflow.outer.api.constants.FormTypeEnum;
import cc.flyflow.outer.api.constants.NodeUserTypeEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.third.DeptDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import org.anyline.metadata.Column;
import org.anyline.metadata.Index;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class SelectDeptFormStrategyImpl implements InitializingBean, FormStrategy {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FormTypeEnum.SELECT_DEPT.getValue());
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
        if (StrUtil.isAllBlank(jsonString1, jsonString2)) {
            return true;
        }
        //至少有一个不为空
        //如果有一个空的 肯定不一致
        if (StrUtil.isBlank(jsonString1) || StrUtil.isBlank(jsonString2)) {
            return false;
        }
        List<NodeUser> list1 = JsonUtil.parseArray(jsonString1, NodeUser.class);
        List<NodeUser> list2 = JsonUtil.parseArray(jsonString2, NodeUser.class);
        if (list1.size() != list2.size()) {
            //数量不一致 肯定不匹配
            return false;
        }
        for (int i = 0; i < list1.size(); i++) {
            //挨个判断每个值
            NodeUser relatedProcessValue1 = list1.get(i);
            NodeUser relatedProcessValue2 = list2.get(i);
            if (!relatedProcessValue1.getId().equals(relatedProcessValue2.getId())) {
                return false;
            }
        }


        return true;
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

        {
            Column column = new Column(StrUtil.format("{}_id", formItemVO.getId()), "varchar", 100);
            column.setNullable(true);
            column.setComment(formItemVO.getName());

            list.add(column);
        }


        {
            Column column = new Column(StrUtil.format("{}_name", formItemVO.getId()), "text", 0);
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
            Column column = new Column(StrUtil.format("{}", formItemVO.getId()), "text", 0);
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
        value.setName(StrUtil.format("idx_{}", key));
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
    public List<Object> getDbInsertValue(FormItemVO formItemVO, Object value) {

        List<NodeUser> nodeUserList = BeanUtil.copyToList(JsonUtil.toList(value), NodeUser.class);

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
     * @param formItemVO
     * @return
     */
    @Override
    public R checkValue(Object value, FormItemVO formItemVO) {
        if (value == null) {
            return R.success();
        }
        List<NodeUser> nodeUserList = JsonUtil.toList(NodeUser.class, value);
        if (CollUtil.isEmpty(nodeUserList)) {
            return R.success();
        }
        if (nodeUserList.size() > 1) {
            return R.fail("数量不能超过1个");
        }
        long count = nodeUserList.stream().filter(Objects::isNull).count();
        if (count > 0) {
            return R.fail("字段值不能为空");
        }
        count = nodeUserList.stream().filter(w -> StrUtil.hasBlank(w.getId())).count();
        if (count > 0) {
            return R.fail("字段值不能为空");
        }
        return R.success();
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
        List<NodeUser> nodeUserList = BeanUtil.copyToList(JsonUtil.toList(value), NodeUser.class);
        if (CollUtil.isEmpty(nodeUserList)) {
            return null;
        }
        if (nodeUserList.size() < 3) {
            return nodeUserList.stream().map(w -> w.getName()).collect(Collectors.joining(","));
        }
        String collect = nodeUserList.subList(0, 2).stream().map(w -> w.getName()).collect(Collectors.joining(","));
        return StrUtil.format("{} 等{}个", collect, nodeUserList.size());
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
        return nodeUserList.stream().map(w -> w.getName()).collect(Collectors.joining(","));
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
        List<NodeUser> nodeUserList = JsonUtil.parseArray(JsonUtil.toJSONString(value), NodeUser.class);

        return CollUtil.isEmpty(nodeUserList);
    }

    /**
     * 处理发起表单 默认值是发起人相关的 或者发起时间
     *
     * @param formItemVO
     */
    @Override
    public void handleStartNodeDefaultValue(FormItemVO formItemVO) {

        FormItemVO.Props formItemVOProps = formItemVO.getProps();

        Boolean defaultRoot = formItemVOProps.getDefaultRoot();
        if (defaultRoot != null && defaultRoot) {
            //处理默认值
            UserDto user = ApiStrategyFactory.getStrategy().getUser(UserUtil.getCurrentUserId(), null);
            List<String> deptIdList = user.getDeptIdList();
            List<DeptDto> deptList = ApiStrategyFactory.getStrategy().getDeptList(deptIdList);
            List<NodeUser> nodeUserList = new ArrayList<>();
            for (DeptDto deptDto : deptList) {
                NodeUser nodeUserDto = new NodeUser();
                nodeUserDto.setId(String.valueOf(deptDto.getId()));
                nodeUserDto.setName(deptDto.getName());
                nodeUserDto.setType(NodeUserTypeEnum.DEPT.getValue());
                nodeUserDto.setSelected(true);

                nodeUserList.add(nodeUserDto);
            }


            formItemVOProps.setValue(CollUtil.newArrayList(nodeUserList.get(0)));


        }
    }
}
