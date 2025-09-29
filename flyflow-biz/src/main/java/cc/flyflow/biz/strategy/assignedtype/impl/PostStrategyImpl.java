package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.inner.api.api.biz.BizApi;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeUserTypeEnum;
import cc.flyflow.outer.api.dto.flow.node.Node;
import cc.flyflow.outer.api.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.third.UserPropertyDto;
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
public class PostStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AssignedTypeClass.POST);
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


        //返回的数据
        List<NodeUser> dataList = new ArrayList<>();

        SuperUserNode superUserNode = (SuperUserNode) node;

        //岗位
        List<NodeUser> nodeUserList = superUserNode.getNodeUserList();

        List<String> postIdList = nodeUserList.stream().map(NodeUser::getId).collect(Collectors.toList());

        BizApi remoteService = SpringUtil.getBean(BizApi.class);

        List<UserPropertyDto> data = remoteService.queryUserPropertyListByPostIdList(postIdList).getData();
        for (String postId : postIdList) {
            List<UserPropertyDto> dtoList =
                    data.stream().filter(w -> StrUtil.equals(w.getPostId(), postId)).collect(Collectors.toList());
            for (UserPropertyDto userPropertyDto : dtoList) {
                String userId = userPropertyDto.getUserId();
                boolean anyMatch = dataList.stream().anyMatch(w -> StrUtil.equals(w.getId(), userId));
                if (anyMatch) {
                    continue;
                }

                NodeUser nodeUser =
                        NodeUser.builder().id(userId).tenantId(processTenantId).type(NodeUserTypeEnum.USER.getValue()).containChildrenDept(false).build();
                dataList.add(nodeUser);
            }
        }


        return dataList;


    }
}
