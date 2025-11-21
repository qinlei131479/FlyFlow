package cc.flyflow.plugins.cert.dto.response;

import cc.flyflow.outer.api.dto.form.NodeUser;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 页面显示证书信息
 *
 * @className: PageShowCertVo
 * @author: xiaoge
 * @date: 2025/9/20 22:16
 * @Version: 1.0
 * @description:
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class QueryAllCorpCertVo {

    private String id;
    /**
     * 印章类型
     */
    @Schema(description = "印章类型")
    private String sealType;
    /**
     * 印章管理员id
     */
    @Schema(description = "印章管理员id")
    private String adminId;
    /**
     * 企业名称
     */
    private String corpName;


    private List<NodeUser> admin;

    /**
     * 印章顶部文字
     */
    @Schema(description = "印章顶部文字")
    private String topText;
    /**
     * 印章中间文字
     */
    @Schema(description = "印章中间文字")
    private String middleText;

    /**
     * 印章图片地址
     */
    @com.mybatisflex.annotation.Column("url_col")
    private String url;


}
