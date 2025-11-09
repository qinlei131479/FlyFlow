package cc.flyflow.upms.convert;

import cc.flyflow.outer.api.dto.third.DeptDto;
import cc.flyflow.upms.entity.Dept;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-11-09T22:35:06+0800",
    comments = "version: 1.6.2, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
)
@Component
public class DeptConvertImpl implements DeptConvert {

    @Override
    public DeptDto toDto(Dept dept) {
        if ( dept == null ) {
            return null;
        }

        DeptDto.DeptDtoBuilder deptDto = DeptDto.builder();

        deptDto.id( dept.getId() );
        deptDto.name( dept.getName() );
        deptDto.parentId( dept.getParentId() );
        deptDto.status( dept.getStatus() );
        deptDto.sort( dept.getSort() );

        return deptDto.build();
    }
}
