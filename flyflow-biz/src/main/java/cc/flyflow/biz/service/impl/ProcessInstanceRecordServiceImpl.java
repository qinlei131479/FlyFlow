package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.entity.ProcessGroup;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.mapper.ProcessInstanceRecordMapper;
import cc.flyflow.biz.service.IProcessClearService;
import cc.flyflow.biz.service.IProcessGroupService;
import cc.flyflow.biz.service.IProcessInstanceRecordService;
import cc.flyflow.biz.service.IProcessService;
import cc.flyflow.biz.utils.CoreHttpUtil;
import cc.flyflow.common.constants.YesNoEnum;
import cc.flyflow.common.dto.ProcessInstanceRecordParamDto;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

import static cc.flyflow.biz.entity.table.ProcessInstanceRecordTableDef.PROCESS_INSTANCE_RECORD;
import static cc.flyflow.common.constants.FlyFlowConstant.VariableKey.PROCESS_INSTANCE_CODE;
import static cc.flyflow.common.constants.FlyFlowConstant.VariableKey.START_USER_MAIN_DEPTID_KEY;

/**
 * <p>
 * 流程记录 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-05-07
 */
@Service
public class ProcessInstanceRecordServiceImpl extends ServiceImpl<ProcessInstanceRecordMapper, ProcessInstanceRecord> implements IProcessInstanceRecordService, IProcessClearService {

    @Resource
    private IProcessService processService;
    @Resource
    private IProcessGroupService processGroupService;

    /**
     * 根据流程实例id查询流程记录
     *
     * @param processInstanceId 流程实例id
     * @return 流程实例
     */
    @Override
    public ProcessInstanceRecord getByProcessInstanceId(String processInstanceId) {
        return  TenantManager.withoutTenantCondition(() -> {
         return this.getOne(QueryWrapper.create().select(PROCESS_INSTANCE_RECORD.ALL_COLUMNS).eq(ProcessInstanceRecord::getProcessInstanceId,processInstanceId));
        });
    }

    @Override
    public ProcessInstanceRecord getByProcessInstanceIdWithoutLargeData(String processInstanceId) {
      return  TenantManager.withoutTenantCondition(() -> {
            return this.getOne(QueryWrapper.create().select(PROCESS_INSTANCE_RECORD.DEFAULT_COLUMNS).eq(ProcessInstanceRecord::getProcessInstanceId, processInstanceId));
        });
    }

    @Override
    public ProcessInstanceRecord getByProcessInstanceId(String processInstanceId, String tenantId) {
        return TenantManager.withoutTenantCondition(() -> {
            return this.getOne(QueryWrapper.create().select(PROCESS_INSTANCE_RECORD.ALL_COLUMNS)
                    .eq(ProcessInstanceRecord::getProcessInstanceId,processInstanceId)
                    .eq(ProcessInstanceRecord::getTenantId,tenantId, StrUtil.isNotBlank(tenantId)));

        });
    }

    @Override
    public ProcessInstanceRecord getByProcessInstanceIdWithoutLargeData(String processInstanceId, String tenantId) {
        return TenantManager.withoutTenantCondition(() -> {
            return this.getOne(QueryWrapper.create().select(PROCESS_INSTANCE_RECORD.DEFAULT_COLUMNS)
                    .eq(ProcessInstanceRecord::getProcessInstanceId,processInstanceId)
                    .eq(ProcessInstanceRecord::getTenantId,tenantId, StrUtil.isNotBlank(tenantId)));

        });
    }

    /**
     * 清理数据
     *
     * @param uniqueId              流程唯一id
     * @param flowIdList            process表 流程id集合
     * @param processIdList         process表的注解id集合
     * @param tenantId              租户id
     * @param processInstanceIdList
     */
    @Override
    public void clearProcess(String uniqueId, List<String> flowIdList, List<String> processIdList, String tenantId, List<String> processInstanceIdList) {

        this

                .remove(QueryWrapper.create() .in(ProcessInstanceRecord::getFlowId, flowIdList,CollUtil.isNotEmpty(flowIdList))
                        .in(ProcessInstanceRecord::getProcessInstanceId,
                                processInstanceIdList,CollUtil.isNotEmpty(processInstanceIdList))
                        .eq(ProcessInstanceRecord::getTenantId, tenantId));



    }

    /**
     * 激活流程实例
     *
     * @param processInstanceId
     */
    @Override
    public void activeProcessInstanceId(String processInstanceId) {
        this.updateChain()

                .eq(ProcessInstanceRecord::getProcessInstanceId, processInstanceId)
                .set(ProcessInstanceRecord::getSuspend, false)
                .eq(ProcessInstanceRecord::getSuspend, YesNoEnum.YES.getValue())
                .update();
    }

    /**
     * 挂起流程实例
     *
     * @param processInstanceId
     */
    @Override
    public void suspendProcessInstanceId(String processInstanceId) {
        this.updateChain()

                .eq(ProcessInstanceRecord::getProcessInstanceId, processInstanceId)
                .set(ProcessInstanceRecord::getSuspend, true)
                .eq(ProcessInstanceRecord::getSuspend, YesNoEnum.NO.getValue())
                .update();
    }

    /**
     * 从核心引擎构建流程实例
     *
     * @param processInstanceId
     * @param tenantId
     * @return
     */
    @Override
    public ProcessInstanceRecord buildFromCoreEngine(String processInstanceId, String tenantId) {
        //查询变量
        Map<String, Object> variables = CoreHttpUtil.queryProcessInstanceVariables(processInstanceId).getData();

        ProcessInstanceRecordParamDto processInstanceRecordParamDto = CoreHttpUtil.queryProcessInstanceRecord(processInstanceId, tenantId).getData();

        Process process = processService.getByFlowId(processInstanceRecordParamDto.getFlowId());
        ProcessGroup processGroup = processGroupService.getById(process.getGroupId());

        ProcessInstanceRecord processInstanceRecord = BeanUtil.copyProperties(processInstanceRecordParamDto, ProcessInstanceRecord.class);
        processInstanceRecord.setMainDeptId(MapUtil.getStr(variables,
                START_USER_MAIN_DEPTID_KEY));
        processInstanceRecord.setProcessInstanceBizCode(MapUtil.getStr(variables,PROCESS_INSTANCE_CODE));
        processInstanceRecord.setName(process.getName());
        processInstanceRecord.setGroupName(processGroup.getGroupName());

        return processInstanceRecord;
    }
}
