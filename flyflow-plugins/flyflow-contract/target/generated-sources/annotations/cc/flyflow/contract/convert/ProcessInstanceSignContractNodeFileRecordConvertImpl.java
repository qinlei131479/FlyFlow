package cc.flyflow.contract.convert;

import cc.flyflow.contract.entity.ProcessInstanceSignContractNodeFileRecord;
import cc.flyflow.inner.api.dto.ProcessInstanceSignContractNodeFileRecordDto;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-11-09T22:35:04+0800",
    comments = "version: 1.6.2, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
)
@Component
public class ProcessInstanceSignContractNodeFileRecordConvertImpl implements ProcessInstanceSignContractNodeFileRecordConvert {

    @Override
    public ProcessInstanceSignContractNodeFileRecordDto toDto(ProcessInstanceSignContractNodeFileRecord user) {
        if ( user == null ) {
            return null;
        }

        ProcessInstanceSignContractNodeFileRecordDto processInstanceSignContractNodeFileRecordDto = new ProcessInstanceSignContractNodeFileRecordDto();

        processInstanceSignContractNodeFileRecordDto.setFlowId( user.getFlowId() );
        processInstanceSignContractNodeFileRecordDto.setProcessInstanceId( user.getProcessInstanceId() );
        processInstanceSignContractNodeFileRecordDto.setNodeId( user.getNodeId() );
        processInstanceSignContractNodeFileRecordDto.setNodeUniqueId( user.getNodeUniqueId() );
        processInstanceSignContractNodeFileRecordDto.setFileUrl( user.getFileUrl() );
        processInstanceSignContractNodeFileRecordDto.setFileName( user.getFileName() );
        processInstanceSignContractNodeFileRecordDto.setCreateTime( user.getCreateTime() );

        return processInstanceSignContractNodeFileRecordDto;
    }
}
