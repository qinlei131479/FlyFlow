package cc.flyflow.outer.api.dto.third;

import cc.flyflow.outer.api.dto.PageQueryDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author xiaoge
 * @version 1.0
 * @description: 查询用户参数
 * @date 2024/2/22 17:13
 */
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class UserQueryDto extends PageQueryDto {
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
    /**
     * 名称
     */
    private String name;
    /**
     * 部门id集合
     */
    private List<String> deptIdList;
    /**
     * 角色key集合
     */
    private List<String> roleIdList;
    /**
     * 岗位key集合
     */
    private List<String> postIdList;
    /**
     * 标签id集合
     */
    private List<List<String>> labelIdList;
    /**
     * 标签id
     */
    private String labelKey;
    /**
     * 标签组id
     */
    private String labelGroupKey;
}
