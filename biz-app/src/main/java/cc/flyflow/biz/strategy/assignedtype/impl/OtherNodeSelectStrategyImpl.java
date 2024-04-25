package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.utils.JsonUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Slf4j
public class OtherNodeSelectStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(ProcessInstanceConstant.AssignedTypeClass.OTHER_NODE_SELECT);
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

        //返回的数据
        List<NodeUser> dataList = new ArrayList<>();

        //发起人自选
        Object variable = paramMap.get(StrUtil.format("{}_assignee_select", node.getId()));
        if (variable == null) {
            variable = new ArrayList<>();
        }
        List<NodeUser> nodeUserDtos = JsonUtil.parseArray(JsonUtil.toJSONString(variable), NodeUser.class);

        List<String> collect = nodeUserDtos.stream().map(w -> (w.getId())).collect(Collectors.toList());
        for (String uid : collect) {
            NodeUser nodeUser =
                    NodeUser.builder().id(uid).type(NodeUserTypeEnum.USER.getKey()).containChildrenDept(false).build();
            dataList.add(nodeUser);
        }
        return dataList;
    }
}
