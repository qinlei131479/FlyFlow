package cc.flyflow.core.node;

import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.core.utils.BizHttpUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;

import java.util.*;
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
            for (String deptId : deptIdList) {
                DeptDto deptDto = deptDtoList.stream().filter(w -> StrUtil.equals(w.getId(), deptId)).findFirst().orElse(null);
                assignList.addAll(deptDto.getLeaderUserIdList());
            }
        } else if (ProcessInstanceConstant.AssignedTypeFormDeptUserTypeClass.ROLE.equals(deptUserType)) {
            //部门下的角色

            List<String> roleIdList =
                    roleList.stream().map(NodeUser::getId).collect(Collectors.toList());

            R<List<String>> r = BizHttpUtil.queryUserIdList(roleIdList, deptIdList, null, null, tenantId);

            List<String> userIdList = r.getData();

            assignList.addAll(userIdList);

        } else if (ProcessInstanceConstant.AssignedTypeFormDeptUserTypeClass.POST.equals(deptUserType)) {
            //部门下的岗位

            List<String> postIdList =
                    postList.stream().map(NodeUser::getId).collect(Collectors.toList());

            R<List<String>> r = BizHttpUtil.queryUserIdList(null, deptIdList, postIdList, null, tenantId);

            List<String> userIdList = r.getData();

            assignList.addAll(userIdList);

        } else if (ProcessInstanceConstant.AssignedTypeFormDeptUserTypeClass.LABEL.equals(deptUserType)) {
            //部门下的标签



            R<List<String>> r = BizHttpUtil.queryUserIdList(null, deptIdList, null, labelIdList, tenantId);

            List<String> userIdList = r.getData();

            assignList.addAll(userIdList);

        }
        return assignList;
    }
}
