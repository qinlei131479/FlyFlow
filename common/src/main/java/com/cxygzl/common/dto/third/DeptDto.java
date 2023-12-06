package com.cxygzl.common.dto.third;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@ApiModel
@Data
@Builder
public class DeptDto {
    /**
     * 部门id 不能为空
     */
    @ApiModelProperty(value = "部门id 不能为空", position = 1)
    private String id;
    /**
     * 部门名字 不能为空
     */
    @ApiModelProperty(value = "部门名字 不能为空", position = 2)
    private String name;
    /**
     * 部门上级id 不能为空 若为顶级 则是0
     */
    @ApiModelProperty(value = "部门上级id 不能为空 若为顶级 则是0", position = 3)
    private String parentId;
    /**
     * 部门主管的userId 可以为空
     */
    @ApiModelProperty(value = "部门主管的userId 可以为空", position = 4)
    private List<String> leaderUserIdList;
    /**
     * 部门状态 0 禁用 1启用
     */
    @ApiModelProperty(value = "部门状态 0 禁用 1启用", position = 5)
    private Integer status;


}
