package cc.flyflow.upms.dto.response;

import cc.flyflow.outer.api.dto.third.UserDto;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

/**
 * UserDtoExtension类扩展了UserDto，提供了额外的用户信息字段
 * 包含部门名称、角色、权限等扩展属性，用于用户信息的完整传输
 *
 * @author xiaoge
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
public class CurrentUserDetail extends UserDto {


    /**
     * 用户角色集合
     */
    private Set<String> roles;

    /**
     * 用户权限集合
     */
    private Set<String> perms;


}

