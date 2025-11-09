package cc.flyflow.contract.convert;

import cc.flyflow.contract.entity.ProcessInstanceSignContractUserRecord;
import cc.flyflow.inner.api.dto.ProcessInstanceSignContractUserRecordDto;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-11-09T22:35:04+0800",
    comments = "version: 1.6.2, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
)
@Component
public class ProcessInstanceSignContractUserRecordConvertImpl implements ProcessInstanceSignContractUserRecordConvert {

    @Override
    public ProcessInstanceSignContractUserRecordDto toDto(ProcessInstanceSignContractUserRecord user) {
        if ( user == null ) {
            return null;
        }

        ProcessInstanceSignContractUserRecordDto processInstanceSignContractUserRecordDto = new ProcessInstanceSignContractUserRecordDto();

        processInstanceSignContractUserRecordDto.setId( user.getId() );
        processInstanceSignContractUserRecordDto.setFlowId( user.getFlowId() );
        processInstanceSignContractUserRecordDto.setUserId( user.getUserId() );
        processInstanceSignContractUserRecordDto.setProcessInstanceId( user.getProcessInstanceId() );
        processInstanceSignContractUserRecordDto.setNodeId( user.getNodeId() );
        processInstanceSignContractUserRecordDto.setTaskId( user.getTaskId() );
        processInstanceSignContractUserRecordDto.setNodeUniqueId( user.getNodeUniqueId() );
        processInstanceSignContractUserRecordDto.setSignResult( user.getSignResult() );
        processInstanceSignContractUserRecordDto.setSealType( user.getSealType() );
        processInstanceSignContractUserRecordDto.setSignUrl( user.getSignUrl() );
        processInstanceSignContractUserRecordDto.setConfig( user.getConfig() );

        return processInstanceSignContractUserRecordDto;
    }

    @Override
    public ProcessInstanceSignContractUserRecord toDb(ProcessInstanceSignContractUserRecordDto user) {
        if ( user == null ) {
            return null;
        }

        ProcessInstanceSignContractUserRecord processInstanceSignContractUserRecord = new ProcessInstanceSignContractUserRecord();

        processInstanceSignContractUserRecord.setId( user.getId() );
        processInstanceSignContractUserRecord.setFlowId( user.getFlowId() );
        processInstanceSignContractUserRecord.setUserId( user.getUserId() );
        processInstanceSignContractUserRecord.setProcessInstanceId( user.getProcessInstanceId() );
        processInstanceSignContractUserRecord.setNodeId( user.getNodeId() );
        processInstanceSignContractUserRecord.setTaskId( user.getTaskId() );
        processInstanceSignContractUserRecord.setNodeUniqueId( user.getNodeUniqueId() );
        processInstanceSignContractUserRecord.setSignResult( user.getSignResult() );
        processInstanceSignContractUserRecord.setSealType( user.getSealType() );
        processInstanceSignContractUserRecord.setSignUrl( user.getSignUrl() );
        processInstanceSignContractUserRecord.setConfig( user.getConfig() );

        return processInstanceSignContractUserRecord;
    }
}
