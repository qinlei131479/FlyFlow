package cc.flyflow.outer.api.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户节点类型枚举
 */
@Getter
@AllArgsConstructor
public enum NodeUserTypeEnum implements IBaseEnum<String> {

    USER("user", "用户"),
    DEPT("dept", "部门"),
    ROLE("role", "角色"),
    POST("post", "岗位"),
    ;

    private String value;

    private String label;


}
