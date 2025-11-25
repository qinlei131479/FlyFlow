package cc.flyflow.plugins.contract.dto.response;

import lombok.Data;

import java.util.List;

/**
 * 页面查询签约合同信息
 *
 * @className: QuerySignContractInfoResult
 * @author: xiaoge
 * @date: 2025/9/13 11:37
 * @Version: 1.0
 * @description:
 */
@Data
public class QuerySignContractInfo {
    /**
     * 合同pdf文件地址
     */
    private String pdfUrl;
    /**
     * 合同图片地址
     */
    private List<String> imgUrlList;
    /**
     * 是否可以编辑签署
     */
    private Boolean editable;
    /**
     * 节点唯一id
     */
    private String nodeUniqueId;
    /**
     * 签署类型
     */
    private String sealType;

}
