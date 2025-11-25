package cc.flyflow.biz.strategy.assignedtype;

import cc.flyflow.inner.api.api.biz.BizApi;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeUserTypeEnum;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.third.DeptDto;
import cc.flyflow.outer.api.dto.third.UserPropertyDto;
import cc.flyflow.outer.api.dto.third.UserQueryDto;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 审批人节点人员类型策略
 */
public interface ApprovalNodeAssignedTypeStrategy {

    /**
     * 策略注册方法
     *
     * @param key
     */
    default void afterPropertiesSet(Integer key) {
        ApprovalNodeAssignedTypeStrategyFactory.register(key, this);
    }

    /**
     * 处理评论显示
     *
     * @param node
     * @param processInstanceId
     * @param flowId
     * @param tenantId
     * @param processTenantId
     * @param mainNodeId
     */
    List<NodeUser> handle(SuperUserNode node, String processInstanceId, Map<String, Object> paramMap, String flowId,
                          String tenantId, String processTenantId, String mainNodeId);

    /**
     * 涉及部门下的 人员 主管 角色 岗位处理
     *
     * @param deptIdList
     * @param processTenantId
     * @return 人员列表
     */
    default List<NodeUser> handleDeptInfo(List<String> deptIdList,
                                          SuperUserNode superUserNode,
                                          String processTenantId) {
        String deptUserType = superUserNode.getDeptUserType();

        List<NodeUser> roleList = superUserNode.getRoleList();
        List<NodeUser> postList = superUserNode.getPostList();
        List<List<String>> labelIdList = superUserNode.getLabelIdList();
        //返回的数据
        List<NodeUser> dataList = new ArrayList<>();

        //部门下的人员
        if (FlyFlowConstant.AssignedTypeFormDeptUserTypeClass.ALL_USER.equals(deptUserType)) {

            UserQueryDto userQueryDto = UserQueryDto.builder().deptIdList(deptIdList).build();


            List<UserPropertyDto> userPropertyDtos = ApiStrategyFactory.getStrategy().queryUserPropertyList(userQueryDto);

            for (String deptId : deptIdList) {
                List<UserPropertyDto> dtoList = userPropertyDtos.stream().filter(w -> CharSequenceUtil.equals(w.getDeptId(), deptId)).toList();
                for (UserPropertyDto userPropertyDto : dtoList) {
                    String userId = userPropertyDto.getUserId();
                    long count = dataList.stream()
                            .filter(w -> CharSequenceUtil.equals(userId, w.getId())).count();
                    if (count > 0) {
                        continue;
                    }
                    NodeUser nodeUser = NodeUser.builder().id(userId).type(NodeUserTypeEnum.USER.getValue()).containChildrenDept(false).build();
                    dataList.add(nodeUser);
                }
            }
        } else if (FlyFlowConstant.AssignedTypeFormDeptUserTypeClass.LEADER.equals(deptUserType)) {
            //部门主管
            List<DeptDto> deptDtoList = SpringUtil.getBean(BizApi.class).queryDeptList(deptIdList).getData();
            for (String deptId : deptIdList) {
                DeptDto deptDto = deptDtoList.stream().filter(w -> CharSequenceUtil.equals(w.getId(), deptId)).findFirst().orElse(null);
                if (deptDto == null) {
                    continue;
                }

                List<String> leaderUserIdList = deptDto.getLeaderUserIdList();
                for (String s : leaderUserIdList) {
                    long count = dataList.stream()
                            .filter(w -> CharSequenceUtil.equals(s, w.getId())).count();
                    if (count > 0) {
                        continue;
                    }
                    NodeUser nodeUser =
                            NodeUser.builder().id(s).type(NodeUserTypeEnum.USER.getValue()).containChildrenDept(false).build();
                    dataList.add(nodeUser);
                }
            }

        } else if (FlyFlowConstant.AssignedTypeFormDeptUserTypeClass.ROLE.equals(deptUserType)) {
            //部门下的某些角色

            List<String> roleIdList =
                    roleList.stream().map(NodeUser::getId).collect(Collectors.toList());

            //部门下角色

            List<UserPropertyDto> userPropertyDtos = ApiStrategyFactory.getStrategy().queryUserPropertyList(UserQueryDto.builder().deptIdList(deptIdList).roleIdList(roleIdList).build());

            for (String deptId : deptIdList) {

                for (String roleId : roleIdList) {
                    List<UserPropertyDto> dtoList = userPropertyDtos.stream()
                            .filter(w -> CharSequenceUtil.equals(w.getDeptId(), deptId))
                            .filter(w -> CharSequenceUtil.equals(w.getRoleId(), roleId))
                            .toList();
                    for (UserPropertyDto userPropertyDto : dtoList) {
                        String userId = userPropertyDto.getUserId();
                        long count = dataList.stream()
                                .filter(w -> CharSequenceUtil.equals(userId, w.getId())).count();
                        if (count > 0) {
                            continue;
                        }
                        NodeUser nodeUser = NodeUser.builder().id(userId).type(NodeUserTypeEnum.USER.getValue()).containChildrenDept(false).build();
                        dataList.add(nodeUser);
                    }
                }


            }


        } else if (FlyFlowConstant.AssignedTypeFormDeptUserTypeClass.POST.equals(deptUserType)) {
            //部门下的某些岗位

            List<String> postIdList =
                    postList.stream().map(NodeUser::getId).collect(Collectors.toList());

            //部门下角色


            List<UserPropertyDto> userPropertyDtos = ApiStrategyFactory.getStrategy().queryUserPropertyList(UserQueryDto.builder().deptIdList(deptIdList).postIdList(postIdList).build());

            for (String deptId : deptIdList) {

                for (String postId : postIdList) {
                    List<UserPropertyDto> dtoList = userPropertyDtos.stream()
                            .filter(w -> CharSequenceUtil.equals(w.getDeptId(), deptId))
                            .filter(w -> CharSequenceUtil.equals(w.getPostId(), postId))
                            .toList();
                    for (UserPropertyDto userPropertyDto : dtoList) {
                        String userId = userPropertyDto.getUserId();
                        long count = dataList.stream()
                                .filter(w -> CharSequenceUtil.equals(userId, w.getId())).count();
                        if (count > 0) {
                            continue;
                        }
                        NodeUser nodeUser = NodeUser.builder().id(userId).type(NodeUserTypeEnum.USER.getValue()).containChildrenDept(false).build();
                        dataList.add(nodeUser);
                    }
                }


            }
        } else if (FlyFlowConstant.AssignedTypeFormDeptUserTypeClass.LABEL.equals(deptUserType)) {
            //部门下的某些标签


            //部门下标签


            List<UserPropertyDto> userPropertyDtos = ApiStrategyFactory.getStrategy().queryUserPropertyList(UserQueryDto.builder().deptIdList(deptIdList).labelIdList(labelIdList).build());

            for (String deptId : deptIdList) {
                for (List<String> labels : labelIdList) {


                    List<UserPropertyDto> dtoList = userPropertyDtos.stream()
                            .filter(w -> CharSequenceUtil.equals(w.getDeptId(), deptId))
                            .filter(w -> CharSequenceUtil.equals(w.getLabelGroupId(), labels.get(0)))
                            .filter(w -> CharSequenceUtil.equals(w.getLabelId(), labels.get(1)))
                            .toList();
                    for (UserPropertyDto userPropertyDto : dtoList) {
                        String userId = userPropertyDto.getUserId();
                        long count = dataList.stream()
                                .filter(w -> CharSequenceUtil.equals(userId, w.getId())).count();
                        if (count > 0) {
                            continue;
                        }
                        NodeUser nodeUser = NodeUser.builder().id(userId).type(NodeUserTypeEnum.USER.getValue()).containChildrenDept(false).build();
                        dataList.add(nodeUser);
                    }
                }


            }
        }
        dataList.forEach(a -> a.setTenantId(processTenantId));
        return dataList;
    }

}
