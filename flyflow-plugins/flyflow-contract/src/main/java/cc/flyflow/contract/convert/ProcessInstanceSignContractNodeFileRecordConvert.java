package cc.flyflow.contract.convert;

import cc.flyflow.contract.entity.ProcessInstanceSignContractNodeFileRecord;
import cc.flyflow.inner.api.dto.ProcessInstanceSignContractNodeFileRecordDto;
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
public interface ProcessInstanceSignContractNodeFileRecordConvert {


    /**
     *  源类型 目标类型 成员变量相同类型 相同变量名 不用写{@link org.mapstruct.Mapping}来映射
     *
     * @param dept the dept
     * @return the dept dto
     */
    ProcessInstanceSignContractNodeFileRecordDto toDto(ProcessInstanceSignContractNodeFileRecord user);

    default List<ProcessInstanceSignContractNodeFileRecordDto> toDtoList(List<ProcessInstanceSignContractNodeFileRecord> userList){
        List<ProcessInstanceSignContractNodeFileRecordDto> userDtoList=new ArrayList<>(userList.size());
        for (ProcessInstanceSignContractNodeFileRecord user : userList) {
            userDtoList.add(toDto(user));
        }
        return userDtoList;
    }
}
