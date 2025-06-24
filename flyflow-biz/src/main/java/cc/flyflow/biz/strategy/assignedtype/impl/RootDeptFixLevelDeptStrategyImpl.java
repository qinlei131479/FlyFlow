package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.service.biz.IRemoteService;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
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
public class RootDeptFixLevelDeptStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AssignedTypeClass.ROOT_DEPT_FIX_LEVEL_DEPT);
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
        return TenantUtil.setAndReverse(processTenantId,()-> {

            SuperUserNode superUserNode = (SuperUserNode) node;


            //第几级部门审批
            Integer level = superUserNode.getDeptLeaderLevel();

            Boolean querySortAsc = superUserNode.getQuerySortAsc();
            List<DeptDto> deptDtoList = null;

            //去获取部门

            IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);
            if (querySortAsc) {
                String deptId = MapUtil.getStr(paramMap,
                        FlyFlowConstant.VariableKey.START_USER_MAIN_DEPTID_KEY);
                //从发起人部门向上找
                DeptDto data = remoteService.queryParentDeptListAtRootDescFixLevel(deptId, level).getData();
                if (data != null) {
                    deptDtoList = CollUtil.newArrayList(data);

                }
            } else {
                //从上往下
                R<List<DeptDto>> r = remoteService.queryRootDeptChildDeptListAtFixLevel(level);

                deptDtoList = r.getData();
            }


            if (CollUtil.isNotEmpty(deptDtoList)) {
                List<String> deptIdList = deptDtoList.stream().map(DeptDto::getId).collect(Collectors.toList());
                {


                    return handleDeptInfo(deptIdList,
                            superUserNode, processTenantId);


                }
            }

            return new ArrayList<>();
        });
    }
}
