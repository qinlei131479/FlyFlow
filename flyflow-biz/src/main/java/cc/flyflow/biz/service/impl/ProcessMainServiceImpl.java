package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.ProcessMain;
import cc.flyflow.biz.mapper.ProcessMainMapper;
import cc.flyflow.biz.service.IProcessClearService;
import cc.flyflow.biz.service.IProcessMainService;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class ProcessMainServiceImpl extends ServiceImpl<ProcessMainMapper, ProcessMain> implements IProcessMainService , IProcessClearService {
    /**
     * 清理数据
     *
     * @param uniqueId              流程唯一id
     * @param flowIdList            process表 流程id集合
     * @param processIdList         process表的注解id集合
     * @param tenantId
     * @param processInstanceIdList
     */
    @Override
    public void clearProcess(String uniqueId, List<String> flowIdList, List<String> processIdList, String tenantId, List<String> processInstanceIdList) {


        this

                .remove(QueryWrapper.create()  .eq(ProcessMain::getUniqueId, uniqueId)
                        .eq(ProcessMain::getTenantId, tenantId));
    }
}
