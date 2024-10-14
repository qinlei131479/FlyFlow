package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.service.biz.IRemoteService;
import cc.flyflow.common.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zhj
 */
@Component
@Slf4j
public class FormDeptStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {

    @Resource
    private IRemoteService remoteService;

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AssignedTypeClass.FORM_DEPT);
    }

    /**
     * 处理评论显示
     *
     * @param node
     * @param processInstanceId
     * @param paramMap
     * @param flowId
     * @param tenantId
     */
    @Override
    public List<NodeUser> handle(Node node, String processInstanceId,
                                 Map<String, Object> paramMap, String flowId, String tenantId) {
        SuperUserNode superUserNode = (SuperUserNode) node;

        //返回的数据
        List<NodeUser> dataList = new ArrayList<>();

        //表单部门
        String formUser = superUserNode.getFormUserId();

        Object o = paramMap.get(formUser);
        if (o != null) {
            String jsonString = JsonUtil.toJSONString(o);
            if (StrUtil.isNotBlank(jsonString)) {
                List<NodeUser> nodeUserDtoList = JsonUtil.parseArray(jsonString, NodeUser.class);
                List<String> deptIdList =
                        nodeUserDtoList.stream().map(NodeUser::getId).collect(Collectors.toList());


                Set<String> deptIdSet = new LinkedHashSet<>(deptIdList);

                Boolean containChildrenDept = superUserNode.getContainChildrenDept();
                if (containChildrenDept != null && containChildrenDept) {
                    //包含子级
                    //需要查询下级部门的id集合
//                    Map<String, List<DeptDto>> childrenDeptMap =
//                            remoteService.batchQueryChildDeptList(deptIdList).getData();
//                    for (Map.Entry<String, List<DeptDto>> entry : childrenDeptMap.entrySet()) {
//                        Set<String> collect = entry.getValue().stream().map(DeptDto::getId).collect(Collectors.toSet());
//                        deptIdSet.addAll(collect);
//                    }
                    List<DeptDto> deptList = ApiStrategyFactory.getStrategy().batchLoadChildDept(deptIdList);

                    deptIdSet.addAll(deptList.stream().map(DeptDto::getId).collect(Collectors.toSet()));


                }
                deptIdList.clear();
                deptIdList.addAll(deptIdSet);


                if (CollUtil.isNotEmpty(deptIdList)) {

                    return handleDeptInfo(deptIdList, superUserNode);


                }


            }
        }

        return dataList;

    }
}
