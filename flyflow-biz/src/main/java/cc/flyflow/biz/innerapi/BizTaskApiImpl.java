package cc.flyflow.biz.innerapi;

import cc.flyflow.biz.service.AbstractTaskBaseService;
import cc.flyflow.inner.api.api.biz.TaskApi;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.TaskParamDto;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * @className: TenantApiImpl
 * @author: xiaoge
 * @date: 2025/9/22 15:53
 * @Version: 1.0
 * @description:
 */
@Component
public class BizTaskApiImpl implements TaskApi {

    @Resource
    private AbstractTaskBaseService signContractTaskServiceImpl;

    /**
     * 完成任务
     *
     * @param taskParamDto
     * @return
     */
    @Override
    public R<Object> completeSignContractTask(TaskParamDto taskParamDto) {
        return signContractTaskServiceImpl.completeTask(taskParamDto);
    }
}
