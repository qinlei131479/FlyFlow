package cc.flyflow.biz.vo;

import cn.hutool.core.lang.Dict;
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
    private List<Dict> records;

    /**
     * 流程id
     */
    private String flowId;
    /**
     * 唯一表单id
     */
    private String uniqueFormId;

}
