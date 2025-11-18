package cc.flyflow.upms.convert;

import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.upms.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.ArrayList;
import java.util.List;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/10/15 9:11
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserConvert {


    /**
     * 源类型 目标类型 成员变量相同类型 相同变量名 不用写{@link org.mapstruct.Mapping}来映射
     *
     * @param dept the dept
     * @return the dept dto
     */
    UserDto toDto(User user);

    default List<UserDto> toDtoList(List<User> userList) {
        List<UserDto> userDtoList = new ArrayList<>(userList.size());
        for (User user : userList) {
            userDtoList.add(toDto(user));
        }
        return userDtoList;
    }
}
