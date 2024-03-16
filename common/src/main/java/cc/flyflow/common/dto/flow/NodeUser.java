package cc.flyflow.common.dto.flow;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 节点用户对象
 */
@ApiModel(description = "节点用户对象")
@NoArgsConstructor
@Data
@Builder
@AllArgsConstructor
public class NodeUser {

    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id", position = 1)
    private String id;
    /**
     * 用户名称
     */
    @ApiModelProperty(value = "用户名称", position = 2)
    private String name;
    /**
     * 类型
     */
    @ApiModelProperty(value = "类型", position = 3)
    private String type;
    /**
     * 选择
     */
    @ApiModelProperty(value = "选择", position = 4)
    private Boolean selected;

    /**
     * 头像
     */
    @ApiModelProperty(value = "头像", position = 5)
    private String avatar;



}
