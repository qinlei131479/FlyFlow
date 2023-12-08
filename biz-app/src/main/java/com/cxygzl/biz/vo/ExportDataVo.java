package com.cxygzl.biz.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 导出对象
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExportDataVo {
    /**
     * 数据记录
     */
    private List records;

    /**
     * 流程id
     */
    private String flowId;
    /**
     * 唯一表单id
     */
    private String uniqueFormId;

}
