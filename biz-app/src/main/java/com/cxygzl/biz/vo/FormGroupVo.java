package com.cxygzl.biz.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 流程组
 */
@ApiModel(description = "流程组")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FormGroupVo {
    /**
     * id
     */
    @ApiModelProperty(value = "id", position = 1)
    private Long id;
    /**
     * 名字
     */
    @ApiModelProperty(value = "名字", position = 2)
    private String name;

    /**
     * 流程
     */
    @ApiModelProperty(value = "流程", position = 3)
    private List<FlowVo> items;

    /**
     * 流程对象
     */
    @ApiModel(description = "流程对象")
    @Data
    @Builder
    @AllArgsConstructor
    public static class FlowVo {
        /**
         * 流程id
         */
        @ApiModelProperty(value = "流程id", position = 1)
        private String flowId;

        /**
         * 发起范围
         */
        @ApiModelProperty(value = "发起范围", position = 2)
        private String rangeShow;
        /**
         * 名字
         */
        @ApiModelProperty(value = "名字", position = 3)
        private String name;
        /**
         * 图标
         */
        @ApiModelProperty(value = "图标", position = 4)
        private String logo;
        /**
         * 是否已停止
         */
        @ApiModelProperty(value = "是否已停止", position = 5)
        private Boolean stop;
        /**
         * 备注
         */
        @ApiModelProperty(value = "备注", position = 6)
        private String remark;
        /**
         * 更新日期
         */
        @ApiModelProperty(value = "更新日期", position = 7)
        private Date updated;
        /**
         * 是否记录报表
         */
        @ApiModelProperty(value = "是否记录报表", position = 8)
        private Boolean dbRecordEnable;
    }


}
