package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.common.service.biz.IRemoteService;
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
        afterPropertiesSet(ProcessInstanceConstant.AssignedTypeClass.FIX_LABEL);
    }

    /**
     * 处理评论显示
     *
     * @param node
     * @param processInstanceId
     * @param nodeVo
     * @param paramMap
     */
    @Override
    public List<NodeUser> handle(Node node, String processInstanceId, NodeShowVo nodeVo,
                                 Map<String, Object> paramMap ) {

        SuperUserNode superUserNode= (SuperUserNode) node;

        List<List<String>> labelIdList = superUserNode.getLabelIdList();

        IRemoteService bean = SpringUtil.getBean(IRemoteService.class);
        List<String> userIdList = bean.queryUserIdListByLabelIdList(labelIdList).getData();



        //返回的数据
        List<NodeUser> dataList = new ArrayList<>();

        for (String s : userIdList) {
            NodeUser nodeUser =
                    NodeUser.builder().id(s).type(NodeUserTypeEnum.USER.getKey()).containChildrenDept(false).build();
            dataList.add(nodeUser);
        }



        return dataList;
    }
}
