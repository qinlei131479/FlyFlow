package com.cxygzl.biz.vo;

import cn.hutool.core.lang.Dict;
import com.cxygzl.biz.entity.ProcessInstanceRecord;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-07-28 15:23
 */
@ApiModel(description = "")
@Data
public class ProcessInstanceRecordVO extends ProcessInstanceRecord {

    /**
     *  表单值显示
     */
    @ApiModelProperty(value = "表单值显示", position = 1)
    private List<Dict> formValueShowList;

    /**
     * 发起人名字
     */
    @ApiModelProperty(value = "发起人名字", position = 2)
    private String rootUserName;
    /**
     * 发起人头像
     */
    @ApiModelProperty(value = "发起人头像", position = 3)
    private String rootUserAvatarUrl;
    /**
     * 是否允许撤销
     */
    @ApiModelProperty(value = "是否允许撤销", position = 4)
    private Boolean cancelEnable;
    /**
     * 正在处理的人员显示
     */
    @ApiModelProperty(value = "正在处理的人员显示", position = 5)
    private String taskAssignShow;
}
