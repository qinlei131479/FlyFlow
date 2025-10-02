package cc.flyflow.biz.service;

import cc.flyflow.biz.vo.FormRemoteSelectOptionParamVo;
import cc.flyflow.biz.vo.QueryFormListParamVo;
import cc.flyflow.biz.vo.form.DynamicFormListParamVo;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.form.FormItemVO;

import java.util.List;
import java.util.Map;

/**
 * 表单服务
 */
public interface IFormService {
    /**
     * 远程请求下拉选项
     *
     * @param formRemoteSelectOptionParamVo
     * @return
     */
    R<Object> selectOptions(FormRemoteSelectOptionParamVo formRemoteSelectOptionParamVo);

    /**
     * 获取级联下拉选项
     *
     * @param formRemoteSelectOptionParamVo
     * @return
     */
    R<Object> selectCascadeOptions(FormRemoteSelectOptionParamVo formRemoteSelectOptionParamVo);

    /**
     * 获取表单数据
     *
     * @param taskDto
     * @return
     */
    R<List<FormItemVO>> getFormList(QueryFormListParamVo taskDto);

    /**
     * 表单详情
     *
     * @param taskDto
     * @return
     */
    R<Object> getFormDetail(QueryFormListParamVo taskDto);

    /**
     * 动态表单
     *
     * @param taskDto
     * @return
     */
    R<Map<String, Object>> dynamicFormList(DynamicFormListParamVo taskDto);

}
