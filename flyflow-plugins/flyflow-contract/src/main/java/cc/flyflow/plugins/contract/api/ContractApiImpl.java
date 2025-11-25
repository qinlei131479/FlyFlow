package cc.flyflow.plugins.contract.api;

import cc.flyflow.plugins.contract.convert.ProcessInstanceSignContractNodeFileRecordConvert;
import cc.flyflow.plugins.contract.convert.ProcessInstanceSignContractUserRecordConvert;
import cc.flyflow.plugins.contract.entity.ProcessInstanceSignContractNodeFileRecord;
import cc.flyflow.plugins.contract.entity.ProcessInstanceSignContractUserRecord;
import cc.flyflow.plugins.contract.service.IProcessInstanceSignContractNodeFileRecordService;
import cc.flyflow.plugins.contract.service.IProcessInstanceSignContractRecordService;
import cc.flyflow.plugins.contract.service.IProcessInstanceSignContractUserRecordService;
import cc.flyflow.inner.api.api.contract.ContractApi;
import cc.flyflow.inner.api.api.contract.ContractNodeFileApi;
import cc.flyflow.inner.api.api.contract.ContractNodeUserApi;
import cc.flyflow.inner.api.dto.ProcessInstanceSignContractUserRecordDto;
import cc.flyflow.inner.api.dto.request.contract.SaveNodeFileRecordAfterNodeStartedEvent;
import cc.flyflow.inner.api.dto.request.contract.SignContractTaskParam;
import cc.flyflow.inner.api.dto.request.core.SignContractFinishedParam;
import cc.flyflow.outer.api.dto.R;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @className: ContractApiImpl
 * @author: xiaoge
 * @date: 2025/9/24 10:47
 * @Version: 1.0
 * @description:
 */
@Component
public class ContractApiImpl implements ContractNodeFileApi, ContractNodeUserApi, ContractApi {

    @Resource
    private IProcessInstanceSignContractNodeFileRecordService processInstanceSignContractNodeFileRecordService;

    @Resource
    private ProcessInstanceSignContractNodeFileRecordConvert processInstanceSignContractNodeFileRecordConvert;

    @Resource
    private IProcessInstanceSignContractUserRecordService processInstanceSignContractUserRecordService;
    @Resource
    private IProcessInstanceSignContractRecordService processInstanceSignContractRecordService;


    @Resource
    private ProcessInstanceSignContractUserRecordConvert processInstanceSignContractUserRecordConvert;

    /**
     * 签署合同节点开始了 存储第一个合同文件
     *
     * @param recordAfterNodeStartedEvent
     */
    @Override
    public void saveFileAfterNodeStarted(SaveNodeFileRecordAfterNodeStartedEvent recordAfterNodeStartedEvent) {
        ProcessInstanceSignContractNodeFileRecord entity = new ProcessInstanceSignContractNodeFileRecord();
        entity.setFlowId(recordAfterNodeStartedEvent.getFlowId());
        entity.setProcessInstanceId(recordAfterNodeStartedEvent.getProcessInstanceId());
        entity.setNodeId(recordAfterNodeStartedEvent.getNodeId());
        entity.setNodeUniqueId(recordAfterNodeStartedEvent.getNodeUniqueId());
        entity.setFileUrl(recordAfterNodeStartedEvent.getFileUrl());
        entity.setFileName(recordAfterNodeStartedEvent.getFileName());


        processInstanceSignContractNodeFileRecordService.save(entity);
    }


    /**
     * 记录签署合同任务数据 并返回签署类型
     *
     * @param signContractTaskParam
     * @return
     */
    @Override
    public R<String> saveSignContractTaskDataAndReturnSealType(SignContractTaskParam signContractTaskParam) {
        return processInstanceSignContractUserRecordService.saveSignContractTaskDataAndReturnSealType(signContractTaskParam);
    }


    /**
     * 合同签署完成事件通知
     *
     * @param param
     * @return
     */
    @Override
    public R<Object> signContractFinishedEvent(SignContractFinishedParam param) {
        return processInstanceSignContractRecordService.signContractFinishedEvent(param);

    }

    /**
     * 保存用户签署记录
     *
     * @param processInstanceSignContractUserRecordDtoList
     * @return
     */
    @Override
    public R<Object> saveSignContractUserRecordList(List<ProcessInstanceSignContractUserRecordDto> processInstanceSignContractUserRecordDtoList) {
        List<ProcessInstanceSignContractUserRecord> dbList = processInstanceSignContractUserRecordConvert.toDbList(processInstanceSignContractUserRecordDtoList);

        processInstanceSignContractUserRecordService.saveBatch(dbList);
        return R.success();
    }
}
