package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.common.service.biz.IRemoteService;
import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.dto.third.UserQueryDto;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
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
public class DeptStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {

    @Resource
    private IRemoteService remoteService;

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(ProcessInstanceConstant.AssignedTypeClass.FIXED_DEPT);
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

        SuperUserNode superUserNode= (SuperUserNode) node;

        //表单部门

        List<NodeUser> nodeUserList = superUserNode.getNodeUserList();
        List<String> deptIdList = nodeUserList.stream().map(NodeUser::getId).collect(Collectors.toList());

        Set<String> deptIdSet = new LinkedHashSet<>(deptIdList);


        //需要查询下级部门的id集合
        List<String> queryChildrenDeptIdList =
                nodeUserList.stream().filter(w -> w.getType().equals(NodeUserTypeEnum.DEPT.getKey()) && w.getContainChildrenDept()).map(NodeUser::getId).collect(Collectors.toList());
        Map<String, List<DeptDto>> childrenDeptMap =
                remoteService.batchQueryChildDeptList(queryChildrenDeptIdList).getData();
        for (Map.Entry<String, List<DeptDto>> entry : childrenDeptMap.entrySet()) {
            Set<String> collect = entry.getValue().stream().map(DeptDto::getId).collect(Collectors.toSet());
            deptIdSet.addAll(collect);
        }



        deptIdList.clear();
        deptIdList.addAll(deptIdSet);

        String deptUserType = superUserNode.getDeptUserType();

        //返回的数据
        List<NodeUser> dataList=new ArrayList<>();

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
        } else if (ProcessInstanceConstant.AssignedTypeFormDeptUserTypeClass.ROLE.equals(deptUserType)) {
            //部门下的某些角色

            List<NodeUser> roleList = superUserNode.getRoleList();
            List<String> roleIdList =
                    roleList.stream().map(NodeUser::getId).collect(Collectors.toList());

            //部门下角色

            List<String> userIdList = ApiStrategyFactory.getStrategy().queryUserIdList(UserQueryDto.builder().deptIdList(deptIdList).roleIdList(roleIdList).build());

            for (String s : userIdList) {

                NodeUser nodeUser =
                        NodeUser.builder().id(s).type(NodeUserTypeEnum.USER.getKey()).containChildrenDept(false).build();
                dataList.add(nodeUser);

            }
        }else if (ProcessInstanceConstant.AssignedTypeFormDeptUserTypeClass.POST.equals(deptUserType)) {
            //部门下的某些岗位

            List<NodeUser> postList = superUserNode.getPostList();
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
        }


        return dataList;
    }
}
