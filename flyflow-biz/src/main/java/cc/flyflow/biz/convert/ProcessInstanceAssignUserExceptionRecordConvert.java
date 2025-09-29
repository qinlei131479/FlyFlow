package cc.flyflow.biz.convert;

import cc.flyflow.biz.entity.ProcessInstanceAssignUserExceptionRecord;
import cc.flyflow.outer.api.dto.task.ProcessInstanceAssignUserExceptionRecordParamDto;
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
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ProcessInstanceAssignUserExceptionRecordConvert {


    /**
     * 源类型 目标类型 成员变量相同类型 相同变量名 不用写{@link org.mapstruct.Mapping}来映射
     *
     * @param dept the dept
     * @return the dept dto
     */
    ProcessInstanceAssignUserExceptionRecord toEntity(ProcessInstanceAssignUserExceptionRecordParamDto user);

    default List<ProcessInstanceAssignUserExceptionRecord> toEntityList(List<ProcessInstanceAssignUserExceptionRecordParamDto> userList) {
        List<ProcessInstanceAssignUserExceptionRecord> userDtoList = new ArrayList<>(userList.size());
        for (ProcessInstanceAssignUserExceptionRecordParamDto user : userList) {
            userDtoList.add(toEntity(user));
        }
        return userDtoList;
    }
}
