package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.common.dto.third.UserPropertyDto;
import cc.flyflow.common.service.biz.IRemoteService;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
        return TenantUtil.setAndReverse(processTenantId, () -> {
            SuperUserNode superUserNode = (SuperUserNode) node;

            List<List<String>> labelIdList = superUserNode.getLabelIdList();

            IRemoteService bean = SpringUtil.getBean(IRemoteService.class);
            List<UserPropertyDto> userPropertyDtoList = bean.queryUserPropertyListByLabelIdList(labelIdList).getData();

            //返回的数据
            List<NodeUser> dataList = new ArrayList<>();
            for (List<String> l : labelIdList) {

                List<UserPropertyDto> dtoList = userPropertyDtoList.stream()
                        .filter(w -> StrUtil.equals(w.getLabelId(), l.get(1)))
                        .filter(w -> StrUtil.equals(w.getLabelGroupId(), l.get(0)))
                        .collect(Collectors.toList());
                for (UserPropertyDto userPropertyDto : dtoList) {
                    String userId = userPropertyDto.getUserId();
                    boolean anyMatch = dataList.stream().anyMatch(w -> StrUtil.equals(w.getId(), userId));
                    if (anyMatch) {
                        continue;
                    }

                    NodeUser nodeUser =
                            NodeUser.builder().tenantId(processTenantId).id(userId).type(NodeUserTypeEnum.USER.getValue()).containChildrenDept(false).build();
                    dataList.add(nodeUser);
                }
            }


            return dataList;
        });

    }
}
