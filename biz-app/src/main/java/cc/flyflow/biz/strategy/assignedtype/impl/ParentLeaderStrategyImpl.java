package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.third.UserDto;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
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
public class ParentLeaderStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(ProcessInstanceConstant.AssignedTypeClass.PARENT_LEADER);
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


        //直属领导
        String loginIdAsString = StpUtil.getLoginIdAsString();
        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(loginIdAsString);
        String parentId = userDto.getParentId();
        if(StrUtil.isBlank(parentId)){
            return dataList;
        }
        NodeUser nodeUser =
                NodeUser.builder().id(parentId).type(NodeUserTypeEnum.USER.getKey()).containChildrenDept(false).build();
        dataList.add(nodeUser);
        return dataList;
    }
}
