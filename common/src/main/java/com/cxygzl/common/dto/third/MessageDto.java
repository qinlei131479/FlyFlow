package com.cxygzl.common.dto.third;

import com.cxygzl.common.constants.MessageTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;

/**
 * <p>
 * 通知消息
 * </p>
 *
 * @author cxygzl
 * @since 2023-07-25
 */
@ApiModel(description = "<p> 通知消息 </p>")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageDto   implements Serializable {


    /**
     * 类型
     * {@link MessageTypeEnum}
     */
    @ApiModelProperty(value = "类型 {@link MessageTypeEnum}", position = 1)
    private String type;

    /**
     * 是否已读
     */
    @ApiModelProperty(value = "是否已读", position = 2)
    private Boolean readed;

    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id", position = 3)
    private String userId;

    /**
     * 唯一id
     */
    @ApiModelProperty(value = "唯一id", position = 4)
    private String uniqueId;

    /**
     * 消息参数
     */
    @ApiModelProperty(value = "消息参数", position = 5)
    private String param;

    /**
     * 消息内容
     */
    @ApiModelProperty(value = "消息内容", position = 6)
    private String content;

    /**
     * 消息头
     */
    @ApiModelProperty(value = "消息头", position = 7)
    private String title;
    /**
     * 流程id
     */
    @ApiModelProperty(value = "流程id", position = 8)
    private String flowId;
    /**
     *  流程实例id
     */
    @ApiModelProperty(value = "流程实例id", position = 9)
    private String processInstanceId;
}
