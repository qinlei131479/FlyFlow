package cc.flyflow.common.dto.third;

import lombok.Data;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/16 21:24
 */
@Data
public class UserDetailDto extends UserDto{
    /**
     * 是部门主管的部门id列表
     */
    private List<String> isLeaderDeptIdList;
    /**
     * 用户的角色id集合
     */
    private List<String> roleIdList;

}
