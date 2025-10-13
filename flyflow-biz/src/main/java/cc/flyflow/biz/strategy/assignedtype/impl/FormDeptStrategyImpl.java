package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.third.DeptDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zhj
 */
@Component
@Slf4j
public class FormDeptStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {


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
     * @param processTenantId
     */
    @Override
    public List<NodeUser> handle(Node node, String processInstanceId,
                                 Map<String, Object> paramMap, String flowId, String tenantId, String processTenantId) {


        SuperUserNode superUserNode = (SuperUserNode) node;


        //表单部门
        String formUser = superUserNode.getFormUserId();

        Object o = paramMap.get(formUser);
        if (o != null) {
            String jsonString = JsonUtil.toJSONString(o);
            if (CharSequenceUtil.isNotBlank(jsonString)) {
                List<NodeUser> nodeUserDtoList = JsonUtil.parseArray(jsonString, NodeUser.class);
                List<String> deptIdList =
                        nodeUserDtoList.stream().map(NodeUser::getId).collect(Collectors.toList());


                Set<String> deptIdSet = new LinkedHashSet<>(deptIdList);

                Boolean containChildrenDept = superUserNode.getContainChildrenDept();
                if (containChildrenDept != null && containChildrenDept) {
                    //包含子级
                    //需要查询下级部门的id集合
                    List<DeptDto> deptList = ApiStrategyFactory.getStrategy().batchLoadChildDept(deptIdList);
                    deptIdSet.addAll(deptList.stream().map(DeptDto::getId).collect(Collectors.toSet()));
                }
                deptIdList.clear();
                deptIdList.addAll(deptIdSet);


                if (CollUtil.isNotEmpty(deptIdList)) {

                    return handleDeptInfo(deptIdList, superUserNode, processTenantId);


                }


            }
        }

        return new ArrayList<>();


    }
}
