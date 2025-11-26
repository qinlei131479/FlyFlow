package cc.flyflow.plugins.contract.service.impl;

import cc.flyflow.plugins.contract.entity.ProcessInstanceSignContractNodeFileRecord;
import cc.flyflow.plugins.contract.entity.ProcessInstanceSignContractRecord;
import cc.flyflow.plugins.contract.mapper.ProcessInstanceSignContractRecordMapper;
import cc.flyflow.plugins.contract.service.IProcessInstanceSignContractNodeFileRecordService;
import cc.flyflow.plugins.contract.service.IProcessInstanceSignContractRecordService;
import cc.flyflow.inner.api.dto.request.core.SignContractFinishedParam;
import cc.flyflow.outer.api.dto.PageQueryDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @className: ProcessInstanceSignContractRecordServiceImpl
 * @author: xiaoge
 * @date: 2025/9/23 20:29
 * @Version: 1.0
 * @description:
 */
@Service
@Slf4j
public class ProcessInstanceSignContractRecordServiceImpl extends ServiceImpl<ProcessInstanceSignContractRecordMapper, ProcessInstanceSignContractRecord> implements IProcessInstanceSignContractRecordService {

    @Resource
    private IProcessInstanceSignContractNodeFileRecordService processInstanceSignContractNodeFileRecordService;

    /**
     * 签署合同完成
     *
     * @param param
     * @return
     */
    @Override
    public R<Object> signContractFinishedEvent(SignContractFinishedParam param) {

        //查询出最新的数据记录
        ProcessInstanceSignContractNodeFileRecord processInstanceSignContractNodeFileRecord = processInstanceSignContractNodeFileRecordService.queryChain()
                .eq(ProcessInstanceSignContractNodeFileRecord::getProcessInstanceId, param.getProcessInstanceId())
                .eq(ProcessInstanceSignContractNodeFileRecord::getNodeId, param.getNodeId())
                .orderBy(ProcessInstanceSignContractNodeFileRecord::getCreateTime, false)
                .one();


        //第一条记录
        ProcessInstanceSignContractNodeFileRecord firstRecord = processInstanceSignContractNodeFileRecordService.queryChain()
                .eq(ProcessInstanceSignContractNodeFileRecord::getProcessInstanceId, param.getProcessInstanceId())
                .eq(ProcessInstanceSignContractNodeFileRecord::getNodeUniqueId, processInstanceSignContractNodeFileRecord.getNodeUniqueId())
                .orderBy(ProcessInstanceSignContractNodeFileRecord::getCreateTime, true)
                .one();

        //入库
        ProcessInstanceSignContractRecord processInstanceSignContractRecord = new ProcessInstanceSignContractRecord();
        processInstanceSignContractRecord.setFlowId(param.getFlowId());
        processInstanceSignContractRecord.setProcessInstanceId(param.getProcessInstanceId());
        processInstanceSignContractRecord.setNodeId(param.getNodeId());
        processInstanceSignContractRecord.setNodeUniqueId(processInstanceSignContractNodeFileRecord.getNodeUniqueId());
        processInstanceSignContractRecord.setFileUrl(processInstanceSignContractNodeFileRecord.getFileUrl());
        processInstanceSignContractRecord.setFileName(processInstanceSignContractNodeFileRecord.getFileName());
        processInstanceSignContractRecord.setSignEndTime(new Date());
        processInstanceSignContractRecord.setSignStartTime(firstRecord.getCreateTime());

        this.save(processInstanceSignContractRecord);

        return R.success();
    }

    /**
     * 查询列表
     *
     * @param pageQueryDto
     * @return
     */
    @Override
    public R<PageResultDto<ProcessInstanceSignContractRecord>> queryList(PageQueryDto pageQueryDto) {
        Page<ProcessInstanceSignContractRecord> page = this.queryChain().orderBy(ProcessInstanceSignContractRecord::getCreateTime, false)
                .page(new Page<>(pageQueryDto.getPageNum(), pageQueryDto.getPageSize()));

        PageResultDto<ProcessInstanceSignContractRecord> processInstanceSignContractRecordPageResultDto = new PageResultDto<>(page.getTotalRow(), page.getRecords());
        return R.success(processInstanceSignContractRecordPageResultDto);
    }
}
