package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.service.biz.IRemoteService;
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
public class StarterDeptFixLevelDeptStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(ProcessInstanceConstant.AssignedTypeClass.STARTER_DEPT_FIX_LEVEL_DEPT);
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
                                 Map<String, Object> paramMap) {

        SuperUserNode superUserNode = (SuperUserNode) node;
        //返回的数据
        List<NodeUser> dataList = new ArrayList<>();


        //第几级部门审批
        Integer level = superUserNode.getDeptLeaderLevel();

        //查询顺序
        Boolean querySortAsc = superUserNode.getQuerySortAsc();
        //去获取部门

        IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);
        List<DeptDto> deptDtoList = null;
        String deptId = MapUtil.getStr(paramMap,
                ProcessInstanceConstant.VariableKey.START_USER_MAIN_DEPTID_KEY);
        if (querySortAsc) {
            //从下往上
            R<List<DeptDto>> r = remoteService.queryParentDeptListAtFixLevel(deptId,level);

            deptDtoList = r.getData();
        } else {
            //从上往下
            R<List<DeptDto>> r = remoteService.queryChildDeptListAtFixLevel(deptId,level);

            deptDtoList = r.getData();
        }

        if (CollUtil.isNotEmpty(deptDtoList)) {
            List<String> deptIdList = deptDtoList.stream().map(DeptDto::getId).collect(Collectors.toList());
           {

                String deptUserType = superUserNode.getDeptUserType();

                return handleDeptInfo(deptUserType, deptIdList,
                        superUserNode.getRoleList(),
                        superUserNode.getPostList());


            }
        }

        return dataList;
    }
}
