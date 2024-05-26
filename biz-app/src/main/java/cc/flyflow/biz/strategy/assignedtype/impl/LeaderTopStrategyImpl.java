package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.common.service.biz.IRemoteService;
import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.common.dto.third.DeptDto;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author zhj
 * 参考 StarterDeptTopStrategyImpl 替换
 */
@Deprecated
@Component
@Slf4j
public class LeaderTopStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(ProcessInstanceConstant.AssignedTypeClass.LEADER_TOP);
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
        //返回的数据
        List<NodeUser> dataList = new ArrayList<>();

        //指定主管审批
        //第几级主管审批
        Integer level = superUserNode.getDeptLeaderLevel();

        //去获取主管

        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);

        R<List<DeptDto>> r = remoteService.queryParentDeptList(MapUtil.getStr(paramMap,
                ProcessInstanceConstant.VariableKey.START_USER_MAIN_DEPTID_KEY));


        List<DeptDto> deptDtoList = r.getData();


        if (CollUtil.isNotEmpty(deptDtoList)) {
            int index = 1;
            for (DeptDto deptDto : deptDtoList) {
                if (level != null && level < index) {
                    break;
                }


                List<String> leaderUserIdList = deptDto.getLeaderUserIdList();
                for (String s : leaderUserIdList) {
                    boolean b = dataList.stream().anyMatch(w -> StrUtil.equals(w.getId(), s));
                    if(b){
                        continue;
                    }
                    NodeUser nodeUser =
                            NodeUser.builder().id(s).type(NodeUserTypeEnum.USER.getKey()).containChildrenDept(false).build();
                    dataList.add(nodeUser);
                }

                index++;
            }
        }
        return dataList;
    }
}
