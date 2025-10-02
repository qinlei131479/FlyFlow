package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.inner.api.api.biz.BizApi;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeUserTypeEnum;
import cc.flyflow.outer.api.dto.flow.node.Node;
import cc.flyflow.outer.api.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.third.UserPropertyDto;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author zhj
 */
@Component
@Slf4j
public class FixLabelStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AssignedTypeClass.FIX_LABEL);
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
     */
    @Override
    public List<NodeUser> handle(Node node, String processInstanceId,
                                 Map<String, Object> paramMap, String flowId, String tenantId, String processTenantId) {
        SuperUserNode superUserNode = (SuperUserNode) node;

        List<List<String>> labelIdList = superUserNode.getLabelIdList();

        BizApi bean = SpringUtil.getBean(BizApi.class);
        List<UserPropertyDto> userPropertyDtoList = bean.queryUserPropertyListByLabelIdList(labelIdList).getData();

        //返回的数据
        List<NodeUser> dataList = new ArrayList<>();
        for (List<String> l : labelIdList) {

            List<UserPropertyDto> dtoList = userPropertyDtoList.stream()
                    .filter(w -> CharSequenceUtil.equals(w.getLabelId(), l.get(1)))
                    .filter(w -> CharSequenceUtil.equals(w.getLabelGroupId(), l.get(0)))
                    .toList();
            for (UserPropertyDto userPropertyDto : dtoList) {
                String userId = userPropertyDto.getUserId();
                boolean anyMatch = dataList.stream().anyMatch(w -> CharSequenceUtil.equals(w.getId(), userId));
                if (anyMatch) {
                    continue;
                }

                NodeUser nodeUser =
                        NodeUser.builder().tenantId(processTenantId).id(userId).type(NodeUserTypeEnum.USER.getValue()).containChildrenDept(false).build();
                dataList.add(nodeUser);
            }
        }


        return dataList;


    }
}
