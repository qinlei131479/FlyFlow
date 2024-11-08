package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.ProcessSubProcess;
import cc.flyflow.biz.mapper.ProcessSubProcessMapper;
import cc.flyflow.biz.service.IProcessClearService;
import cc.flyflow.biz.service.IProcessSubProcessService;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 流程关联下的子流程 服务实现类
 * </p>
 *
 * @author xiaoge
 * @since 2023-07-11
 */
@Service
public class ProcessSubProcessServiceImpl extends ServiceImpl<ProcessSubProcessMapper, ProcessSubProcess> implements IProcessSubProcessService , IProcessClearService {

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

                .remove(QueryWrapper.create()   .in(ProcessSubProcess::getFlowId, flowIdList)
                        .eq(ProcessSubProcess::getTenantId, tenantId));
    }
}
