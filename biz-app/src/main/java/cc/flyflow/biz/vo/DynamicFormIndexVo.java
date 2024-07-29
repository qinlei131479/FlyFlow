package cc.flyflow.biz.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/7/26 20:27
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DynamicFormIndexVo {
    /**
     * 表单顺序索引
     */
    private Integer formIndex;
    /**
     * 表示的是在明细表单里第几条数据
     */
    private Integer layoutArrayIndex;

    private String formId;

    private String parentFormId;



}
