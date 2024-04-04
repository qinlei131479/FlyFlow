package cc.flyflow.common.dto.flow.node;

import cc.flyflow.common.dto.flow.HttpSetting;
import cc.flyflow.common.dto.flow.Node;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/4/3 16:56
 */
@JsonTypeName("0")
@Data
public class RootNode extends Node {

    /**
     * 表单权限
     */
    @ApiModelProperty("表单权限")
    private Map<String, String> formPerms;
    /**
     * 动态表单配置
     */
    @ApiModelProperty("动态表单配置")
    private HttpSetting dynamicFormConfig;

    /**
     * 操作列表
     */
    @ApiModelProperty("操作列表")
    private List operList;
    /**
     * 多人审批方式
     */
    @ApiModelProperty("多人审批方式")
    private Integer multipleMode;

}
