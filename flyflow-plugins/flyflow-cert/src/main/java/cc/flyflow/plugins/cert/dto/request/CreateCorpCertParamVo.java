package cc.flyflow.plugins.cert.dto.request;

import cc.flyflow.outer.api.dto.form.NodeUser;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 *
 * 创建企业签章参数
 *
 * @className: CreateCoprCertParamVo
 * @author: xiaoge
 * @date: 2025/9/20 17:00
 * @Version: 1.0
 * @description:
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class CreateCorpCertParamVo {

    private String corpName;
    private String middleText;

    private String topText;
    /**
     * 印章类型
     */
    private String sealType;
    /**
     * 印章管理员
     */
    private List<NodeUser> admin;

    private Integer type;

    private String url;

}
