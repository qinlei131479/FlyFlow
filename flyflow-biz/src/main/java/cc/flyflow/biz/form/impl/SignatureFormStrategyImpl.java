package cc.flyflow.biz.form.impl;

import cc.flyflow.biz.entity.SignatureRecord;
import cc.flyflow.biz.form.FormStrategy;
import cc.flyflow.biz.service.ISignatureRecordService;
import cc.flyflow.biz.utils.UserUtil;
import cc.flyflow.common.constants.FormTypeEnum;
import cc.flyflow.common.dto.flow.FormItemVO;
import cc.flyflow.common.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.mybatisflex.core.query.QueryWrapper;
import org.anyline.metadata.Column;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class SignatureFormStrategyImpl implements InitializingBean, FormStrategy {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FormTypeEnum.SIGNATURE.getValue());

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
        if(StrUtil.isAllBlank(jsonString1,jsonString2)){
            return true;
        }
        //至少有一个不为空
        //如果有一个空的 肯定不一致
        if(StrUtil.isBlank(jsonString1)||StrUtil.isBlank(jsonString2)){
            return false;
        }


        return StrUtil.equals(jsonString1,jsonString2);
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
            Column column = new Column(StrUtil.format("{}", formItemVO.getId()), "longtext", 0);
            column.setNullable(true);
            column.setComment(formItemVO.getName());
            list.add(column);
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
        return CollUtil.newArrayList(StrUtil.format("{}", formItemVO.getId()));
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
        return value == null ? CollUtil.newArrayList("") : CollUtil.newArrayList(value.toString());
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
        if(StrUtil.isBlankIfStr(value)){
            return "";
        }
       return StrUtil.format("<img height=\"100\" src=\"{}\" />",value);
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
     * 判断是否为空
     *
     * @param value
     * @param formItemVO
     * @param paramMap
     * @return
     */
    @Override
    public boolean isBlank(Object value, FormItemVO formItemVO, Map<String, Object> paramMap) {
        return StrUtil.isBlankIfStr(value);
    }

    /**
     * 处理发起表单 默认值是发起人相关的 或者发起时间
     *
     * @param formItemVO
     */
    @Override
    public void handleStartNodeDefaultValue(FormItemVO formItemVO) {
        FormItemVO.Props formItemVOProps = formItemVO.getProps();

        if (formItemVOProps.getLastContent() && StrUtil.isBlankIfStr(formItemVOProps.getValue())) {

            ISignatureRecordService bean = SpringUtil.getBean(ISignatureRecordService.class);

            List<SignatureRecord> signatureRecordList = bean

                    .list(QueryWrapper.create().eq(SignatureRecord::getUserId, UserUtil.getCurrentUserId())
                            .orderBy(SignatureRecord::getCreateTime,false));
            if (CollUtil.isNotEmpty(signatureRecordList)) {
                SignatureRecord signatureRecord = signatureRecordList.get(0);
                formItemVOProps.setValue(signatureRecord.getUrl());

            }

        }


    }
}
