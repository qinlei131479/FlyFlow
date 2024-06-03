package cc.flyflow.biz.strategy.assignedtype;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.dto.third.UserQueryDto;
import cc.flyflow.common.service.biz.IRemoteService;
import cn.hutool.core.util.StrUtil;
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
     * @param nodeVo
     */
    List<NodeUser> handle(Node node, String processInstanceId, NodeShowVo nodeVo,
                          Map<String, Object> paramMap);

    /**
     * 涉及部门下的 人员 主管 角色 岗位处理
     *
     * @param deptIdList
     * @return 人员列表
     */
    default List<NodeUser> handleDeptInfo(List<String> deptIdList,
                                          SuperUserNode superUserNode
    ) {
        String deptUserType = superUserNode.getDeptUserType();

        List<NodeUser> roleList = superUserNode.getRoleList();
        List<NodeUser> postList = superUserNode.getPostList();
        List<List<String>> labelIdList = superUserNode.getLabelIdList();
        //返回的数据
        List<NodeUser> dataList = new ArrayList<>();

        //部门下的人员
        if (ProcessInstanceConstant.AssignedTypeFormDeptUserTypeClass.ALL_USER.equals(deptUserType)) {

            UserQueryDto userQueryDto = UserQueryDto.builder().deptIdList(deptIdList).build();

            List<String> userIdList =
                    ApiStrategyFactory.getStrategy().queryUserIdList(userQueryDto);


            for (String aLong : userIdList) {
                long count = dataList.stream()
                        .filter(w -> StrUtil.equals(aLong, w.getId())).count();
                if (count > 0) {
                    continue;
                }
                NodeUser nodeUser = NodeUser.builder().id(aLong).type(NodeUserTypeEnum.USER.getKey()).containChildrenDept(false).build();
                dataList.add(nodeUser);
            }
        } else if (ProcessInstanceConstant.AssignedTypeFormDeptUserTypeClass.LEADER.equals(deptUserType)) {
            //部门主管
            List<DeptDto> deptDtoList = SpringUtil.getBean(IRemoteService.class).queryDeptList(deptIdList).getData();
            for (String deptId : deptIdList) {
                DeptDto deptDto = deptDtoList.stream().filter(w -> StrUtil.equals(w.getId(), deptId)).findFirst().orElse(null);
                if(deptDto==null){
                    continue;
                }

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

        } else if (ProcessInstanceConstant.AssignedTypeFormDeptUserTypeClass.ROLE.equals(deptUserType)) {
            //部门下的某些角色

            List<String> roleIdList =
                    roleList.stream().map(NodeUser::getId).collect(Collectors.toList());

            //部门下角色

            List<String> userIdList = ApiStrategyFactory.getStrategy().queryUserIdList(UserQueryDto.builder().deptIdList(deptIdList).roleIdList(roleIdList).build());

            for (String s : userIdList) {

                NodeUser nodeUser =
                        NodeUser.builder().id(s).type(NodeUserTypeEnum.USER.getKey()).containChildrenDept(false).build();
                dataList.add(nodeUser);

            }
        } else if (ProcessInstanceConstant.AssignedTypeFormDeptUserTypeClass.POST.equals(deptUserType)) {
            //部门下的某些岗位

            List<String> postIdList =
                    postList.stream().map(NodeUser::getId).collect(Collectors.toList());

            //部门下角色

            List<String> userIdList =
                    ApiStrategyFactory.getStrategy().queryUserIdList(UserQueryDto.builder().deptIdList(deptIdList).postIdList(postIdList).build());

            for (String s : userIdList) {

                NodeUser nodeUser =
                        NodeUser.builder().id(s).type(NodeUserTypeEnum.USER.getKey()).containChildrenDept(false).build();
                dataList.add(nodeUser);

            }
        } else if (ProcessInstanceConstant.AssignedTypeFormDeptUserTypeClass.LABEL.equals(deptUserType)) {
            //部门下的某些标签


            //部门下标签

            List<String> userIdList =
                    ApiStrategyFactory.getStrategy().queryUserIdList(UserQueryDto.builder().deptIdList(deptIdList).labelIdList(labelIdList).build());

            for (String s : userIdList) {

                NodeUser nodeUser =
                        NodeUser.builder().id(s).type(NodeUserTypeEnum.USER.getKey()).containChildrenDept(false).build();
                dataList.add(nodeUser);

            }
        }
        return dataList;
    }

}
