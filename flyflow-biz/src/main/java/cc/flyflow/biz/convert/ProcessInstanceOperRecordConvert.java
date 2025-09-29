package cc.flyflow.biz.convert;

import cc.flyflow.biz.entity.ProcessInstanceOperRecord;
import cc.flyflow.biz.vo.apilog.ProcessInstanceOperRecordResultVO;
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
public interface ProcessInstanceOperRecordConvert {


    /**
     * 源类型 目标类型 成员变量相同类型 相同变量名 不用写{@link org.mapstruct.Mapping}来映射
     *
     * @param dept the dept
     * @return the dept dto
     */
    ProcessInstanceOperRecordResultVO toDto(ProcessInstanceOperRecord processInstanceOperRecord);

    default List<ProcessInstanceOperRecordResultVO> toDtoList(List<ProcessInstanceOperRecord> userList) {
        List<ProcessInstanceOperRecordResultVO> processInstanceOperRecordResultVOS = new ArrayList<>(userList.size());
        for (ProcessInstanceOperRecord operRecord : userList) {
            processInstanceOperRecordResultVOS.add(toDto(operRecord));
        }
        return processInstanceOperRecordResultVOS;
    }
}
