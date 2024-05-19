package cc.flyflow.core.node.impl;

import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.core.node.AssignUserStrategy;
import cc.flyflow.core.utils.BizHttpUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 来自指定部门
 *
 * @author Huijun Zhao
 * @description
 * @date 2023-07-31 11:30
 */
@Component
public class AssignUserFixedDeptStrategyImpl implements InitializingBean, AssignUserStrategy {
    @Override
    public List<String> handle(Node node, String rootUserId, Map<String, Object> variables, String tenantId) {
        SuperUserNode superUserNode= (SuperUserNode) node;


        Set<String> assignList = new HashSet<>();
        //表单值


        String deptUserType = superUserNode.getDeptUserType();

        //是否包含子级部门


        {


            List<NodeUser> nodeUserDtoList = superUserNode.getNodeUserList();

            List<String> deptIdList = nodeUserDtoList.stream().map(w -> String.valueOf(w.getId())).collect(Collectors.toList());
            Set<String> deptIdSet = new LinkedHashSet<>(deptIdList);


            List<String> queryChildrenDeptIdList=new ArrayList<>();

            for (NodeUser nodeUser : nodeUserDtoList) {
                //找出来包含子级的
                if (StrUtil.equals(nodeUser.getType(), NodeUserTypeEnum.DEPT.getKey()) && nodeUser.getContainChildrenDept()) {
                    queryChildrenDeptIdList.add(nodeUser.getId());
                }
            }


            Map<String, List<DeptDto>> childrenDeptMap = BizHttpUtil.batchQueryChildDeptList(queryChildrenDeptIdList, tenantId).getData();
            for (Map.Entry<String, List<DeptDto>> entry : childrenDeptMap.entrySet()) {
                Set<String> collect = entry.getValue().stream().map(DeptDto::getId).collect(Collectors.toSet());
                deptIdSet.addAll(collect);
            }

            deptIdList.clear();
            deptIdList.addAll(deptIdSet);
//部门id

            if (CollUtil.isNotEmpty(deptIdList)) {

                if (ProcessInstanceConstant.AssignedTypeFormDeptUserTypeClass.ALL_USER.equals(deptUserType)) {
                    //人员
                    R<List<String>> r = BizHttpUtil.queryUserIdListByDepIdList(deptIdList, tenantId);

                    List<String> data = r.getData();
                    if (CollUtil.isNotEmpty(data)) {
                        assignList.addAll(data);
                    }
                } else if (ProcessInstanceConstant.AssignedTypeFormDeptUserTypeClass.LEADER.equals(deptUserType)) {
                    //主管
                    List<DeptDto> deptDtoList = BizHttpUtil.queryDeptList(deptIdList, tenantId);
                    for (DeptDto deptDto : deptDtoList) {
                        assignList.addAll(deptDto.getLeaderUserIdList());
                    }
                } else if (ProcessInstanceConstant.AssignedTypeFormDeptUserTypeClass.ROLE.equals(deptUserType)) {
                    //部门下的角色

                    List<NodeUser> roleList = superUserNode.getRoleList();
                    List<String> roleIdList =
                            roleList.stream().map(NodeUser::getId).collect(Collectors.toList());

                    R<List<String>> r = BizHttpUtil.queryUserIdList(roleIdList, deptIdList, null, tenantId);

                    List<String> userIdList = r.getData();

                    assignList.addAll(userIdList);

                }else if (ProcessInstanceConstant.AssignedTypeFormDeptUserTypeClass.POST.equals(deptUserType)) {
                    //部门下的岗位

                    List<NodeUser> postList = superUserNode.getPostList();
                    List<String> postIdList =
                            postList.stream().map(NodeUser::getId).collect(Collectors.toList());

                    R<List<String>> r = BizHttpUtil.queryUserIdList(null, deptIdList, postIdList, tenantId);

                    List<String> userIdList = r.getData();

                    assignList.addAll(userIdList);

                }


            }

        }
        return new ArrayList<>(assignList);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(ProcessInstanceConstant.AssignedTypeClass.FIXED_DEPT);

    }
}
