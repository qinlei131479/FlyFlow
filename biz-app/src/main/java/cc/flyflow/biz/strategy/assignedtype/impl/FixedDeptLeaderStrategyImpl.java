package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cc.flyflow.common.service.biz.IRemoteService;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.third.DeptDto;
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
public class FixedDeptLeaderStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(ProcessInstanceConstant.AssignedTypeClass.FIXED_DEPT_LEADER);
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

        //指定部门主管

        List<NodeUser> nodeUserDtoList = superUserNode.getNodeUserList();
        List<String> deptIdList =
                nodeUserDtoList.stream().map(w -> (w.getId())).collect(Collectors.toList());


        //返回的数据
        List<NodeUser> dataList=new ArrayList<>();

        if (CollUtil.isNotEmpty(deptIdList)) {

            {
                List<DeptDto> deptDtoList = SpringUtil.getBean(IRemoteService.class).queryDeptList(deptIdList).getData();
                for (DeptDto deptDto : deptDtoList) {
                    List<String> leaderUserIdList = deptDto.getLeaderUserIdList();
                    for (String s : leaderUserIdList) {
                        long count = dataList.stream()
                                .filter(w -> StrUtil.equals(s, w.getId())).count();
                        if (count > 0) {
                            continue;
                        }

                        NodeUser nodeUser =
                                NodeUser.builder().id(s).type(NodeUserTypeEnum.USER.getKey()).containChildrenDept(false).build();
                        dataList.add(nodeUser);
                    }
                }
            }


        }

        return dataList;


    }
}
