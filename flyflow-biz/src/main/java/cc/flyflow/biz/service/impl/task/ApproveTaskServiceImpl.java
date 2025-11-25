package cc.flyflow.biz.service.impl.task;

import cc.flyflow.biz.service.AbstractTaskBaseService;
import cc.flyflow.biz.service.IProcessInstanceOperRecordService;
import cc.flyflow.biz.utils.CoreHttpUtil;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cc.flyflow.outer.api.constants.OperTypeEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.TaskParamDto;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/9/4 15:14
 */
@Component("approveTaskServiceImpl")
public class ApproveTaskServiceImpl extends AbstractTaskBaseService {

    @Resource
    private IProcessInstanceOperRecordService processInstanceOperRecordService;

    /**
     * 检查节点是否正确
     *
     * @param nodeType
     * @return
     */
    @Override
    protected R<Object> checkNodeRight(int nodeType) {
        if (nodeType != NodeTypeEnum.APPROVAL.getValue() && nodeType != NodeTypeEnum.ROOT.getValue() && nodeType != NodeTypeEnum.GROUP_APPROVAL.getValue() && nodeType != NodeTypeEnum.CROSS_TENANT_APPROVAL.getValue()) {
            return R.fail("非审批节点");
        }
        return R.success();
    }

    /**
     * 发送请求
     *
     * @param taskParamDto
     * @return
     */
    @Override
    protected R<Object> sendRequest(TaskParamDto taskParamDto) {
        return CoreHttpUtil.completeTask(taskParamDto);
    }

    /**
     * 记录操作日志
     *
     * @param taskParamDto
     * @param userId
     * @param processTenantId
     * @return
     */
    @Override
    protected R<Object> writeOperRecord(TaskParamDto taskParamDto, String userId, String processTenantId) {
        processInstanceOperRecordService.saveRecord(userId, taskParamDto, OperTypeEnum.PASS.getValue(), "审批通过", processTenantId);

        return R.success();
    }
}
