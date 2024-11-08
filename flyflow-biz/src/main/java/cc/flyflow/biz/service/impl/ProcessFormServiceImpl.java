package cc.flyflow.biz.service.impl;

import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import cc.flyflow.biz.entity.ProcessForm;
import cc.flyflow.biz.mapper.ProcessFormMapper;
import cc.flyflow.biz.service.IProcessClearService;
import cc.flyflow.biz.service.IProcessFormService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class ProcessFormServiceImpl extends ServiceImpl<ProcessFormMapper,ProcessForm> implements IProcessFormService
        , IProcessClearService {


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
        if(StrUtil.isNotBlank(uniqueId)) {
            this

                    .remove(QueryWrapper.create().clone()  .eq(ProcessForm::getUniqueId, uniqueId)
                            .eq(ProcessForm::getTenantId, tenantId));
        }
    }
}
