package cc.flyflow.common.dto.flow.node;

import cc.flyflow.common.dto.flow.HttpSettingData;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.UploadValue;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.IOException;
import java.io.Serial;
import java.util.List;

/**
 * 签署合同节点配置
 * @author zhj
 * @version 1.0
 * @description:
 * @date 2024/4/3 16:56
 */
@Schema(description = "签署合同节点配置:")
@JsonTypeName("12")
@Data
public class SignContractNode extends SuperUserNode {
    @Schema(hidden = true)
    private static final long serialVersionUID = 1L;

    /**
     * 模板url
     */
    @Schema(description = "模板url")
    private UploadValue template;
    /**
     * 生成的pdfurl
     * 若是doc文件  并且没有参数需要传递  则在创建模型的时候  直接生成pdf
     */
    @Schema(description = "生成的pdfurl 若是doc文件  并且没有参数需要传递  则在创建模型的时候  直接生成pdf")
    private String pdfUrl;
    /**
     * 参数列表
     */
    @Schema(description = "参数列表")
    private List<HttpSettingData> paramList;
    /**
     * 是否可以拒签---签署合同
     */
    @Schema(description = "是否可以拒签---签署合同")
    private Boolean refuseAble;


    /**
     * 签署类型
     * 1、根据关键字 2、根据坐标 3、自由盖章
     */

    @Schema(description = "签署类型 1、根据关键字 2、根据坐标 3、自由盖章")
    private Integer sealMethod;
    /**
     * 关键字盖章配置
     */
    @Schema(description = "关键字盖章配置")
    private List<KeywordsConfig> keywordsConfigList;
    /**
     * 坐标盖章配置
     */
    @Schema(description = "坐标盖章配置")
    private List<CoordinatesConfig> coordinatesConfigList;
    /**
     * 自由盖章配置
     */
    @Schema(description = "自由盖章配置")
    private List<FreeConfig> freeConfigList;

    @Schema
    @Data
    public static class KeywordsConfig extends FreeConfig{
        @Schema(hidden = true)
        private String keyword;

    }
    @Schema
    @Data
    public static class CoordinatesConfig extends FreeConfig{
        /**
         * 坐标 逗号分隔
         */
        private String position;

        @Schema(hidden = true)
        private Integer page;

    }
    @Schema
    @Data
    public static class FreeConfig{
        /**
         * 如果是个人盖章  则要指定到具体人
         */
        @Schema(description = "如果是个人盖章  则要指定到具体人")
        private List<NodeUser> user;

        /**
         * 印章类型 公章  法人章 财务章啥的
         */
        @Schema(description = "印章类型 公章  法人章 财务章啥的")
        private String sealType;
    }
    @Serial
    private void writeObject(java.io.ObjectOutputStream stream)
            throws IOException {
        stream.defaultWriteObject();
    }

    @Serial
    private void readObject(java.io.ObjectInputStream stream)
            throws IOException, ClassNotFoundException {
        stream.defaultReadObject();
    }
}
