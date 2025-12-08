package cc.flyflow.upms.dto.request;

import cc.flyflow.outer.api.dto.PageQueryDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author xiaoge
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UserListQueryVO extends PageQueryDto {
    /**
     * 用户状态 1在职 2离职
     */
    private Integer status;
    /**
     * 姓名
     */
    private String name;
    /**
     * 关键字
     */
    private String keywords;
    /**
     * 部门id集合
     */
    private List<String> deptIdList;
    /**
     * 部门id
     */
    private String deptId;

    /**
     * 标签id
     */
    private List<String> labelValueList;

}
