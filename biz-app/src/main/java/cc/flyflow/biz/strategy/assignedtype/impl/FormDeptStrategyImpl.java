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
import cc.flyflow.common.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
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
public class FormDeptStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {

    @Resource
    private IRemoteService remoteService;

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(ProcessInstanceConstant.AssignedTypeClass.FORM_DEPT);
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

        //返回的数据
        List<NodeUser> dataList=new ArrayList<>();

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
                    Map<String, List<DeptDto>> childrenDeptMap =
                            remoteService.batchQueryChildDeptList(deptIdList).getData();
                    for (Map.Entry<String, List<DeptDto>> entry : childrenDeptMap.entrySet()) {
                        Set<String> collect = entry.getValue().stream().map(DeptDto::getId).collect(Collectors.toSet());
                        deptIdSet.addAll(collect);
                    }

                }
                deptIdList.clear();
                deptIdList.addAll(deptIdSet);


                if (CollUtil.isNotEmpty(deptIdList)) {

                    String deptUserType = superUserNode.getDeptUserType();
                    if (ProcessInstanceConstant.AssignedTypeFormDeptUserTypeClass.ALL_USER.equals(deptUserType)) {


                        UserQueryDto userQueryDto = UserQueryDto.builder().deptIdList(deptIdList).build();

                        List<String> userIdList =
                                ApiStrategyFactory.getStrategy().queryUserIdList(userQueryDto);


                        for (String uid : userIdList) {
                            long count = dataList.stream()
                                    .filter(w -> StrUtil.equals(uid, w.getId())).count();
                            if (count > 0) {
                                continue;
                            }
                            NodeUser nodeUser =
                                    NodeUser.builder().id(uid).type(NodeUserTypeEnum.USER.getKey()).containChildrenDept(false).build();
                            dataList.add(nodeUser);
                        }
                    } else if (ProcessInstanceConstant.AssignedTypeFormDeptUserTypeClass.LEADER.equals(deptUserType)) {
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


                }


            }
        }

        return dataList;

    }
}
