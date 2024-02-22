package com.cxygzl.common.dto.third;

import com.cxygzl.common.dto.PageDto;
import lombok.Data;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: 查询用户参数
 * @date 2024/2/22 17:13
 */
@Data
public class UserQueryDto extends PageDto {
    /**
     * 部门id
     */
    private String deptId;
    /**
     * 搜索词
     */
    private String keywords;
    /**
     * 用户状态
     */
    private Integer status;

    private String name;

    private List<String> depIdList;
}
