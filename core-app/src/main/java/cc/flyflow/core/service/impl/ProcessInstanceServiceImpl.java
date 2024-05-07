package cc.flyflow.core.service.impl;

import cc.flyflow.common.dto.ProcessInstanceParamDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.utils.TenantUtil;
import cc.flyflow.core.service.IProcessInstanceService;
import org.flowable.engine.RuntimeService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-11-08 17:30
 */
@Component("processInstanceServiceImplAtCore")
public class ProcessInstanceServiceImpl implements IProcessInstanceService {

    @Resource
    private RuntimeService runtimeService;


    /**
     * 删除流程
     *
     * @param processInstanceParamDto
     * @return
     */
    @Transactional
    @Override
    public R delete(ProcessInstanceParamDto processInstanceParamDto) {


        List<String> processInstanceIdList = processInstanceParamDto.getProcessInstanceIdList();
        for (String processInstanceId : processInstanceIdList) {
            if (runtimeService.createProcessInstanceQuery().processInstanceTenantId(TenantUtil.get()).processInstanceId(processInstanceId).count() > 0) {
                runtimeService.deleteProcessInstance(processInstanceId, processInstanceParamDto.getReason());
            }
        }


        return R.success();
    }
}
