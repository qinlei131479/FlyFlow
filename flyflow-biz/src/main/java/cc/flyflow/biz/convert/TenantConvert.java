package cc.flyflow.biz.convert;

import cc.flyflow.biz.dto.response.tenant.OtherTenantDto;
import cc.flyflow.biz.entity.Tenant;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/10/15 9:11
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING )
public interface TenantConvert {


    OtherTenantDto toOtherDto(Tenant entity);

    default List<OtherTenantDto> toOtherDtoList(List<Tenant> entityList){
        List<OtherTenantDto> dtoList=new ArrayList<>(entityList.size());
        for (Tenant entity : entityList) {
            dtoList.add(toOtherDto(entity));
        }
        return dtoList;
    }
}
