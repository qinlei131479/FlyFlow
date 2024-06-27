package cc.flyflow.core.node;

import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.AssignUserParamDto;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.dto.third.UserPropertyDto;
import cc.flyflow.core.utils.BizHttpUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 指定用户策略处理器
 */
public interface AssignUserStrategy {

    /**
     * 策略注册方法
     *
     * @param key
     */
    default void afterPropertiesSet(Integer key) {
        AssignUserStrategyFactory.register(key, this);
    }

    /**
     * 抽象方法 处理表达式
     *
     * @param node
     * @param rootUserId
     * @param variables
     * @param tenantId
     */
    List<String> handle(Node node, String rootUserId, Map<String, Object> variables, String tenantId);

    /**
     * 处理审批人的问题,获取审批人id
     *
     * @param node
     * @param rootUserId
     * @param variables
     * @param tenantId
     * @param type
     * @param processInstanceId
     * @param flowId
     * @return
     */
    default List<String> getUserIdList(Node node, String rootUserId, Map<String, Object> variables, String tenantId,
                                       Integer type,String processInstanceId,String flowId){
//        List<String> userIdTempList = this.handle(node, rootUserId, variables, tenantId);
//
//
//        List<String> userIdList = new ArrayList<>();
//        //删除被禁用的
//        if (CollUtil.isNotEmpty(userIdTempList)) {
//            //删除掉被禁用的
//            Map<String, UserDto> userDtoMap = BizHttpUtil.batchQueryUserList(userIdTempList, tenantId).getData();
//            for (String s : userIdTempList) {
//                UserDto userDto = userDtoMap.get(s);
//                if (userDto == null || userDto.getStatus() != StatusEnum.ENABLE.getValue().intValue()) {
//                    continue;
//                }
//                userIdList.add(s);
//            }
//        }
//
//
//        return userIdList;

        AssignUserParamDto assignUserParamDto = new AssignUserParamDto();
        assignUserParamDto.setParamMap(variables);
        assignUserParamDto.setNode(node);
        assignUserParamDto.setType(type);
        assignUserParamDto.setProcessInstanceId(processInstanceId);
        assignUserParamDto.setRootUserId(rootUserId);
        assignUserParamDto.setFlowId(flowId);

        return BizHttpUtil.queryAssignUserIdList(assignUserParamDto,tenantId);
    }

    /**
     * 处理部门下的人员信息
     *
     * @param tenantId
     * @param deptIdList
     * @param superUserNode
     * @return
     */
    default Set<String> handleDeptInfo(String tenantId, List<String> deptIdList,
                                       SuperUserNode superUserNode) {
        String deptUserType = superUserNode.getDeptUserType();
        List<NodeUser> roleList = superUserNode.getRoleList();
        List<NodeUser> postList = superUserNode.getPostList();
        List<List<String>> labelIdList = superUserNode.getLabelIdList();
        Set<String> assignList = new LinkedHashSet<>();
        if (FlyFlowConstant.AssignedTypeFormDeptUserTypeClass.ALL_USER.equals(deptUserType)) {
            //人员
            List<UserPropertyDto> userPropertyDtoList = BizHttpUtil.queryUserPropertyListByDeptIdList(deptIdList, tenantId).getData();

            if (CollUtil.isNotEmpty(userPropertyDtoList)) {
                for (String deptId : deptIdList) {
                    List<UserPropertyDto> dtoList = userPropertyDtoList.stream().filter(w -> StrUtil.equals(w.getDeptId(), deptId)).collect(Collectors.toList());
                    for (UserPropertyDto userPropertyDto : dtoList) {
                        String userId = userPropertyDto.getUserId();
                        if (!assignList.contains((userId))) {
                            assignList.add((userId));
                        }
                    }
                }
            }
        } else if (FlyFlowConstant.AssignedTypeFormDeptUserTypeClass.LEADER.equals(deptUserType)) {
            //主管
            List<DeptDto> deptDtoList = BizHttpUtil.queryDeptList(deptIdList, tenantId);
            for (String deptId : deptIdList) {
                DeptDto deptDto = deptDtoList.stream().filter(w -> StrUtil.equals(w.getId(), deptId)).findFirst().orElse(null);
                assignList.addAll(deptDto.getLeaderUserIdList());
            }
        } else if (FlyFlowConstant.AssignedTypeFormDeptUserTypeClass.ROLE.equals(deptUserType)) {
            //部门下的角色

            List<String> roleIdList =
                    roleList.stream().map(NodeUser::getId).collect(Collectors.toList());

            List<UserPropertyDto> userPropertyDtos = BizHttpUtil.queryUserPropertyList(roleIdList, deptIdList, null, null, tenantId).getData();

            for (String deptId : deptIdList) {

                for (String roleId : roleIdList) {
                    List<UserPropertyDto> dtoList = userPropertyDtos.stream()
                            .filter(w -> StrUtil.equals(w.getDeptId(), deptId))
                            .filter(w -> StrUtil.equals(w.getRoleId(), roleId))
                            .collect(Collectors.toList());
                    for (UserPropertyDto userPropertyDto : dtoList) {
                        String userId = userPropertyDto.getUserId();

                        if (assignList.contains(userId)) {
                            continue;
                        }
                        assignList.add(userId);
                    }
                }


            }


        } else if (FlyFlowConstant.AssignedTypeFormDeptUserTypeClass.POST.equals(deptUserType)) {
            //部门下的岗位

            List<String> postIdList =
                    postList.stream().map(NodeUser::getId).collect(Collectors.toList());

            List<UserPropertyDto> userPropertyDtos = BizHttpUtil.queryUserPropertyList(null, deptIdList, postIdList, null, tenantId).getData();


            for (String deptId : deptIdList) {

                for (String postId : postIdList) {
                    List<UserPropertyDto> dtoList = userPropertyDtos.stream()
                            .filter(w -> StrUtil.equals(w.getDeptId(), deptId))
                            .filter(w -> StrUtil.equals(w.getPostId(), postId))
                            .collect(Collectors.toList());
                    for (UserPropertyDto userPropertyDto : dtoList) {
                        String userId = userPropertyDto.getUserId();

                        if (assignList.contains(userId)) {
                            continue;
                        }
                        assignList.add(userId);
                    }
                }


            }

        } else if (FlyFlowConstant.AssignedTypeFormDeptUserTypeClass.LABEL.equals(deptUserType)) {
            //部门下的标签


            List<UserPropertyDto> userPropertyDtos = BizHttpUtil.queryUserPropertyList(null, deptIdList, null, labelIdList, tenantId).getData();

            for (String deptId : deptIdList) {

                for (List<String> l : labelIdList) {


                    List<UserPropertyDto> dtoList = userPropertyDtos.stream()
                            .filter(w -> StrUtil.equals(w.getDeptId(), deptId))
                            .filter(w -> StrUtil.equals(w.getLabelGroupId(), l.get(0)))
                            .filter(w -> StrUtil.equals(w.getLabelId(), l.get(1)))
                            .collect(Collectors.toList());
                    for (UserPropertyDto userPropertyDto : dtoList) {
                        String userId = userPropertyDto.getUserId();

                        if (assignList.contains(userId)) {
                            continue;
                        }
                        assignList.add(userId);
                    }
                }


            }

        }
        return assignList;
    }
}
