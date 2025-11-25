package cc.flyflow.upms.convert;

import cc.flyflow.outer.api.dto.third.DeptDto;
import cc.flyflow.upms.entity.Dept;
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
public interface DeptConvert {


    /**
     * 源类型 目标类型 成员变量相同类型 相同变量名 不用写{@link org.mapstruct.Mapping}来映射
     *
     * @param dept the dept
     * @return the dept dto
     */
    DeptDto toDto(Dept dept);

    default List<DeptDto> toDtoList(List<Dept> deptList) {
        List<DeptDto> deptDtoList = new ArrayList<>(deptList.size());
        for (Dept dept : deptList) {
            deptDtoList.add(toDto(dept));
        }
        return deptDtoList;
    }
}
