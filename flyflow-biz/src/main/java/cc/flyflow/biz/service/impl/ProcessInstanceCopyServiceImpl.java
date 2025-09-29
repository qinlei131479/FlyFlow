package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.ProcessInstanceCopy;
import cc.flyflow.biz.mapper.ProcessInstanceCopyMapper;
import cc.flyflow.biz.service.IProcessClearService;
import cc.flyflow.biz.service.IProcessInstanceCopyService;
import cn.hutool.core.collection.CollUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 流程抄送数据 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-05-20
 */
@Service
public class ProcessInstanceCopyServiceImpl extends ServiceImpl<ProcessInstanceCopyMapper, ProcessInstanceCopy> implements IProcessInstanceCopyService, IProcessClearService {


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

                .remove(QueryWrapper.create().in(ProcessInstanceCopy::getFlowId, flowIdList, CollUtil.isNotEmpty(flowIdList))
                        .in(ProcessInstanceCopy::getProcessInstanceId,
                                processInstanceIdList, CollUtil.isNotEmpty(processInstanceIdList))
                        .eq(ProcessInstanceCopy::getTenantId, tenantId));
    }
}
