package cc.flyflow.biz.convert;

import cc.flyflow.biz.entity.ProcessInstanceSignContractUserRecord;
import cc.flyflow.common.dto.sign_contract.ProcessInstanceSignContractUserRecordDto;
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
public interface ProcessInstanceSignContractUserRecordConvert {


    /**
     *  源类型 目标类型 成员变量相同类型 相同变量名 不用写{@link org.mapstruct.Mapping}来映射
     *
     * @param dept the dept
     * @return the dept dto
     */
    ProcessInstanceSignContractUserRecordDto toDto(ProcessInstanceSignContractUserRecord user);
    ProcessInstanceSignContractUserRecord toDb(ProcessInstanceSignContractUserRecordDto user);

    default List<ProcessInstanceSignContractUserRecordDto> toDtoList(List<ProcessInstanceSignContractUserRecord> userList){
        List<ProcessInstanceSignContractUserRecordDto> userDtoList=new ArrayList<>(userList.size());
        for (ProcessInstanceSignContractUserRecord user : userList) {
            userDtoList.add(toDto(user));
        }
        return userDtoList;
    }
    default List<ProcessInstanceSignContractUserRecord> toDbList(List<ProcessInstanceSignContractUserRecordDto> userList){
        List<ProcessInstanceSignContractUserRecord> userDtoList=new ArrayList<>(userList.size());
        for (ProcessInstanceSignContractUserRecordDto user : userList) {
            userDtoList.add(toDb(user));
        }
        return userDtoList;
    }
}
