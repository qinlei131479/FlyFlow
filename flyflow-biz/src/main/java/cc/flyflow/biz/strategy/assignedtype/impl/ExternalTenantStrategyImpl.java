package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.inner.api.api.upms.ExternalTenantConfigApi;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeUserTypeEnum;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.CROSS_ASSIGNEE_SPLIT_SYMBOL;

/**
 * @author xiaoge
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class ExternalTenantStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {


    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AssignedTypeClass.EXTERNAL_TENANT);
    }

    /**
     * 处理评论显示
     *
     * @param superUserNode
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


        String targetTenantId = superUserNode.getTargetTenantId();

        //查询任务接收人
        ExternalTenantConfigApi externalTenantConfigService = SpringUtil.getBean(ExternalTenantConfigApi.class);
        String userId = externalTenantConfigService.getExternalTaskRecipientIdOfEnable(targetTenantId, processTenantId).getData();
        if (CharSequenceUtil.isNotBlank(userId)) {
            NodeUser nodeUser =
                    NodeUser.builder().id(CharSequenceUtil.format("{}{}{}", targetTenantId, CROSS_ASSIGNEE_SPLIT_SYMBOL, userId))
                            .tenantId(targetTenantId)
                            .type(NodeUserTypeEnum.USER.getValue()).containChildrenDept(false).build();
            dataList.add(nodeUser);
        }


        return dataList;
    }
}
