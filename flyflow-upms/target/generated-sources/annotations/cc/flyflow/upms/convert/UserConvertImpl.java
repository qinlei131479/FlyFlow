package cc.flyflow.upms.convert;

import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.upms.entity.User;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-11-09T22:35:05+0800",
    comments = "version: 1.6.2, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
)
@Component
public class UserConvertImpl implements UserConvert {

    @Override
    public UserDto toDto(User user) {
        if ( user == null ) {
            return null;
        }

        UserDto.UserDtoBuilder userDto = UserDto.builder();

        userDto.id( user.getId() );
        userDto.parentId( user.getParentId() );
        userDto.email( user.getEmail() );
        userDto.name( user.getName() );
        userDto.avatarUrl( user.getAvatarUrl() );
        userDto.status( user.getStatus() );
        userDto.phone( user.getPhone() );
        userDto.tenantId( user.getTenantId() );
        userDto.fsAccount( user.getFsAccount() );
        userDto.ddAccount( user.getDdAccount() );
        userDto.qwAccount( user.getQwAccount() );

        return userDto.build();
    }
}
