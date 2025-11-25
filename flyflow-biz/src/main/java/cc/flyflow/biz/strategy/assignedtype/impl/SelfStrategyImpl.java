package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.service.IProcessInstanceRecordService;
import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.inner.api.utils.UserUtil;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeUserTypeEnum;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cn.hutool.core.text.CharSequenceUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author xiaoge
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class SelfStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {

    private final IProcessInstanceRecordService processInstanceRecordService;


    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AssignedTypeClass.SELF);
    }

    /**
     * 处理评论显示
     *
     * @param node
     * @param processInstanceId
     * @param paramMap
     * @param flowId
     * @param tenantId
     * @param processTenantId
     * @param mainNodeId
     */
    @Override
    public List<NodeUser> handle(SuperUserNode superUserNode, String processInstanceId,
                                 Map<String, Object> paramMap, String flowId, String tenantId, String processTenantId, String mainNodeId) {

        //返回的数据
        List<NodeUser> dataList = new ArrayList<>();


        //发起人自己
        if (CharSequenceUtil.isNotBlank(processInstanceId)) {
            ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceIdWithoutLargeData(processInstanceId, processTenantId);

            NodeUser nodeUser =
                    NodeUser.builder().id(processInstanceRecord.getUserId()).tenantId(processTenantId).type(NodeUserTypeEnum.USER.getValue()).containChildrenDept(false).build();
            dataList.add(nodeUser);

        } else {

            NodeUser nodeUser =
                    NodeUser.builder().id(UserUtil.getCurrentUserId()).tenantId(processTenantId).type(NodeUserTypeEnum.USER.getValue()).containChildrenDept(false).build();
            dataList.add(nodeUser);
        }

        return dataList;

    }
}
