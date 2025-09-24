package cc.flyflow.contract.api;

import cc.flyflow.common.dto.R;
import cc.flyflow.contract.convert.ProcessInstanceSignContractNodeFileRecordConvert;
import cc.flyflow.contract.convert.ProcessInstanceSignContractUserRecordConvert;
import cc.flyflow.contract.entity.ProcessInstanceSignContractNodeFileRecord;
import cc.flyflow.contract.entity.ProcessInstanceSignContractUserRecord;
import cc.flyflow.contract.service.IProcessInstanceSignContractNodeFileRecordService;
import cc.flyflow.contract.service.IProcessInstanceSignContractRecordService;
import cc.flyflow.contract.service.IProcessInstanceSignContractUserRecordService;
import cc.flyflow.inner.api.api.contract.ContractApi;
import cc.flyflow.inner.api.api.contract.ContractNodeFileApi;
import cc.flyflow.inner.api.api.contract.ContractNodeUserApi;
import cc.flyflow.inner.api.dto.ProcessInstanceSignContractNodeFileRecordDto;
import cc.flyflow.inner.api.dto.ProcessInstanceSignContractUserRecordDto;
import cc.flyflow.inner.api.dto.request.contract.SaveNodeFileRecordAfterNodeStartedEvent;
import cc.flyflow.inner.api.dto.request.contract.SignContractTaskParam;
import cc.flyflow.inner.api.dto.request.core.SignContractFinishedParam;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @className: ContractApiImpl
 * @author: zhj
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
     * 获取最新的文件url
     *
     * @param nodeUniqueId
     * @param processInstanceId
     * @return
     */
    @Override
    public ProcessInstanceSignContractNodeFileRecordDto queryLatestByNodeUniqueId(String nodeUniqueId, String processInstanceId) {
        ProcessInstanceSignContractNodeFileRecord processInstanceSignContractNodeFileRecord = processInstanceSignContractNodeFileRecordService.queryChain()
                .eq(ProcessInstanceSignContractNodeFileRecord::getNodeUniqueId, nodeUniqueId, StrUtil.isNotBlank(nodeUniqueId))
                .eq(ProcessInstanceSignContractNodeFileRecord::getProcessInstanceId, processInstanceId, StrUtil.isNotBlank(processInstanceId))
                .orderBy(ProcessInstanceSignContractNodeFileRecord::getCreateTime, false)
                .one();
        return processInstanceSignContractNodeFileRecordConvert.toDto(processInstanceSignContractNodeFileRecord);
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
     * 查询一条记录
     *
     * @param userId
     * @param taskId
     * @param processInstanceId
     * @param signResult
     * @return
     */
    @Override
    public ProcessInstanceSignContractUserRecordDto queryOne(String userId, String taskId, String processInstanceId, Integer signResult) {
        ProcessInstanceSignContractUserRecord processInstanceSignContractUserRecord = processInstanceSignContractUserRecordService.queryChain()
                .eq(ProcessInstanceSignContractUserRecord::getUserId, userId)
                .eq(ProcessInstanceSignContractUserRecord::getTaskId, taskId)
                .eq(ProcessInstanceSignContractUserRecord::getProcessInstanceId, processInstanceId)
                .eq(ProcessInstanceSignContractUserRecord::getSignResult, signResult)
                .one();
        return processInstanceSignContractUserRecordConvert.toDto(processInstanceSignContractUserRecord);
    }

    /**
     * 修改签署地址和结果
     *
     * @param id
     * @param signUrl
     * @param signResult
     */
    @Override
    public void updateSignUrlAndSignResult(String id, String signUrl, int signResult) {
        processInstanceSignContractUserRecordService.updateChain()
                .eq(ProcessInstanceSignContractUserRecord::getId,id)
                .set(ProcessInstanceSignContractUserRecord::getSignUrl,signUrl)
                .set(ProcessInstanceSignContractUserRecord::getSignResult,signResult)
                .update();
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
