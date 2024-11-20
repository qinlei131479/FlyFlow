package cc.flyflow.biz.service.impl;


import cc.flyflow.biz.api.ApiStrategy;
import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.service.IOrgService;
import cc.flyflow.biz.vo.OrgDataVo;
import cc.flyflow.biz.vo.OrgSelectShowVo;
import cc.flyflow.biz.vo.UserDetailVO;
import cc.flyflow.biz.vo.UserFieldDataVo;
import cc.flyflow.biz.vo.org.SelectOrgTreeVo;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.FromOtherNodeScope;
import cc.flyflow.common.dto.third.*;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNode;
import cn.hutool.core.lang.tree.TreeUtil;
import cn.hutool.core.util.StrUtil;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrgServiceImpl implements IOrgService {


    /**
     * 查询组织架构树
     *
     * @param deptId    部门id
     * @param type      只查询部门架构
     * @param showLeave 是否显示离职员工
     * @return 组织架构树数据
     */
    @Override
    public R<OrgSelectShowVo> getOrgTreeData(SelectOrgTreeVo selectOrgTreeVo) {

        String deptId = selectOrgTreeVo.getDeptId();
        String type = selectOrgTreeVo.getType();
        FromOtherNodeScope scopeConfig = selectOrgTreeVo.getScopeConfig();

        String rootId = ApiStrategyFactory.getStrategy().getDeptRootId();

        if (StrUtil.isBlank(deptId)) {
            deptId = rootId;
        }
        if (scopeConfig != null) {
            OrgSelectShowVo orgSelectShowVo = new OrgSelectShowVo(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
                    new ArrayList<>(), new ArrayList<>());

            //现在人员范围不为null
            if (scopeConfig.getType() == 2) {
                //限制具体人员
                List<NodeUser> options = scopeConfig.getOptions();
                Set<String> userIdList = options.stream().map(NodeUser::getId).collect(Collectors.toSet());
                Map<String, UserDto> stringUserDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(userIdList);

                List<OrgDataVo> userVoList = new ArrayList();

                for (Map.Entry<String, UserDto> stringUserDtoEntry : stringUserDtoMap.entrySet()) {
                    UserDto user = stringUserDtoEntry.getValue();

                    OrgDataVo orgTreeDataVo = new OrgDataVo();
                    orgTreeDataVo.setId(user.getId());
                    orgTreeDataVo.setName(user.getName());
                    orgTreeDataVo.setType(NodeUserTypeEnum.USER.getValue());
                    orgTreeDataVo.setSelected(false);
                    orgTreeDataVo.setStatus(user.getStatus());
                    orgTreeDataVo.setAvatar(user.getAvatarUrl());
                    userVoList.add(orgTreeDataVo);

                }
                orgSelectShowVo.setEmployees(userVoList);
                return R.success(orgSelectShowVo);

            }

            if (scopeConfig.getType() == 3) {

                //限制具体部门
                List<NodeUser> options = scopeConfig.getOptions();
                List<String> deptIdList = options.stream().map(NodeUser::getId).collect(Collectors.toList());

                if (StrUtil.equals(deptId, rootId)) {
                    //第一级 只显示部门列表
                    List<DeptDto> deptList = ApiStrategyFactory.getStrategy().getDeptList(deptIdList);
                    List<OrgDataVo> deptVoList = new ArrayList();
                    for (DeptDto dept : deptList) {
                        OrgDataVo orgTreeDataVo = new OrgDataVo();
                        orgTreeDataVo.setId(dept.getId());
                        orgTreeDataVo.setName(dept.getName());
                        orgTreeDataVo.setType(NodeUserTypeEnum.DEPT.getValue());
                        orgTreeDataVo.setSelected(false);
                        orgTreeDataVo.setStatus(dept.getStatus());
                        deptVoList.add(orgTreeDataVo);
                    }
                    orgSelectShowVo.setChildDepartments(deptVoList);
                    return R.success(orgSelectShowVo);
                } else {
                    //点击了某个部门了 只显示这个部门下的人员
                    List<UserDto> userDtos = ApiStrategyFactory.getStrategy().searchUser(null, deptId);


                    List<OrgDataVo> userVoList = new ArrayList();
                    for (UserDto user : userDtos) {
                        OrgDataVo orgTreeDataVo = new OrgDataVo();
                        orgTreeDataVo.setId(user.getId());
                        orgTreeDataVo.setName(user.getName());
                        orgTreeDataVo.setType(NodeUserTypeEnum.USER.getValue());
                        orgTreeDataVo.setSelected(false);
                        orgTreeDataVo.setStatus(user.getStatus());
                        orgTreeDataVo.setAvatar(user.getAvatarUrl());
                        userVoList.add(orgTreeDataVo);

                    }
                    orgSelectShowVo.setEmployees(userVoList);
                    return R.success(orgSelectShowVo);
                }

            }
        }

        if (StrUtil.equals(type, NodeUserTypeEnum.ROLE.getValue())) {
            //角色

            List<RoleDto> roleList = ApiStrategyFactory.getStrategy().loadAllRole();

            List<OrgDataVo> orgs = new LinkedList<>();

            for (RoleDto role : roleList) {
                OrgDataVo orgTreeDataVo = new OrgDataVo();
                orgTreeDataVo.setId(role.getId());
                orgTreeDataVo.setName(role.getName());
                orgTreeDataVo.setStatus(role.getStatus());
                orgTreeDataVo.setType(NodeUserTypeEnum.ROLE.getValue());
                orgTreeDataVo.setSelected(false);
                orgs.add(orgTreeDataVo);
            }
            OrgSelectShowVo orgSelectShowVo = new OrgSelectShowVo(new ArrayList<>(), orgs, new ArrayList<>(), orgs, new ArrayList<>());


            return R.success(orgSelectShowVo);

        }

        if (StrUtil.equals(type, NodeUserTypeEnum.POST.getValue())) {
            //岗位

            List<PostDto> roleList = ApiStrategyFactory.getStrategy().loadAllPost();

            List<OrgDataVo> orgs = new LinkedList<>();

            for (PostDto role : roleList) {
                OrgDataVo orgTreeDataVo = new OrgDataVo();
                orgTreeDataVo.setId(role.getId());
                orgTreeDataVo.setName(role.getName());
                orgTreeDataVo.setStatus(role.getStatus());
                orgTreeDataVo.setType(NodeUserTypeEnum.POST.getValue());
                orgTreeDataVo.setSelected(false);
                orgs.add(orgTreeDataVo);
            }
            OrgSelectShowVo orgSelectShowVo = new OrgSelectShowVo(new ArrayList<>(), new ArrayList<>(), orgs, orgs,
                    new ArrayList<>());


            return R.success(orgSelectShowVo);

        }
        OrgSelectShowVo orgSelectShowVo = new OrgSelectShowVo(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>());


        List<DeptDto> deptList = ApiStrategyFactory.getStrategy().loadAllDept(deptId);

        //查询所有部门及员工
        {
            List<OrgDataVo> deptVoList = new ArrayList();
            for (DeptDto dept : deptList) {
                OrgDataVo orgTreeDataVo = new OrgDataVo();
                orgTreeDataVo.setId(dept.getId());
                orgTreeDataVo.setName(dept.getName());
                orgTreeDataVo.setType(NodeUserTypeEnum.DEPT.getValue());
                orgTreeDataVo.setSelected(false);
                orgTreeDataVo.setStatus(dept.getStatus());
                deptVoList.add(orgTreeDataVo);
            }
            orgSelectShowVo.setChildDepartments(deptVoList);
        }
        if (!StrUtil.equals(type, NodeUserTypeEnum.DEPT.getValue())) {

            List<OrgDataVo> userVoList = new ArrayList();


            List<UserDto> userList = ApiStrategyFactory.getStrategy().searchUser(null, deptId);

            for (UserDto user : userList) {
                OrgDataVo orgTreeDataVo = new OrgDataVo();
                orgTreeDataVo.setId(user.getId());
                orgTreeDataVo.setName(user.getName());
                orgTreeDataVo.setType(NodeUserTypeEnum.USER.getValue());
                orgTreeDataVo.setSelected(false);
                orgTreeDataVo.setStatus(user.getStatus());
                orgTreeDataVo.setAvatar(user.getAvatarUrl());
                userVoList.add(orgTreeDataVo);

            }
            orgSelectShowVo.setEmployees(userVoList);
        }

        if (StrUtil.isNotBlank(deptId)) {
            List<DeptDto> deptDtos = ApiStrategyFactory.getStrategy().loadParentDept(deptId);
            orgSelectShowVo.setTitleDepartments(CollUtil.reverse(deptDtos));

        }

        return R.success(orgSelectShowVo);
    }


    /**
     * 查询所有的组织架构 并树形显示
     *
     * @return
     */
    @Override
    public R getOrgTreeDataAll(String keywords, Integer status) {

        List<DeptDto> deptDtoList = ApiStrategyFactory.getStrategy().loadAllDept(null);


        if (StrUtil.isNotBlank(keywords) || status != null) {
            List list = new ArrayList();
            for (DeptDto dept : deptDtoList) {
                List<String> leaderIdList = dept.getLeaderUserIdList();

                //主管id集合

                Map<String, UserDto> userDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(CollUtil.newHashSet(leaderIdList));

                List<NodeUser> leaderUserList = new ArrayList<>();
                for (String s : leaderIdList) {
                    UserDto user = userDtoMap.get(s);
                    NodeUser nodeUser = new NodeUser();
                    nodeUser.setId(s);
                    nodeUser.setName(user.getName());
                    nodeUser.setType(NodeUserTypeEnum.USER.getValue());
                    nodeUser.setSelected(true);
                    nodeUser.setAvatar(user.getAvatarUrl());
                    leaderUserList.add(nodeUser);

                }


                Dict set = Dict.create()
                        .set("leaderUser", leaderUserList)
                        .set("status", dept.getStatus())
                        .set("id", String.valueOf(dept.getId()))
                        .set("name", dept.getName())
                        .set("sort", dept.getSort());
                list.add(set);
            }
            return R.success(list);
        }

        List<TreeNode<String>> nodeList = CollUtil.newArrayList();

        for (DeptDto dept : deptDtoList) {


            TreeNode<String> treeNode = new TreeNode<>(String.valueOf(dept.getId()), String.valueOf(dept.getParentId()),
                    dept.getName(), 1);

            List<String> leaderIdList = dept.getLeaderUserIdList();

            List<NodeUser> leaderUserList = new ArrayList<>();

            Map<String, UserDto> userDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(CollUtil.newHashSet(leaderIdList));


            for (String s : leaderIdList) {
                UserDto user = userDtoMap.get(s);

                NodeUser nodeUser = new NodeUser();
                nodeUser.setId(s);
                nodeUser.setName(user.getName());
                nodeUser.setType(NodeUserTypeEnum.USER.getValue());
                nodeUser.setSelected(true);
                nodeUser.setAvatar(user.getAvatarUrl());
                leaderUserList.add(nodeUser);

            }


            treeNode.setExtra(Dict.create().set("leaderUser", leaderUserList)

                    .set("status", dept.getStatus())
                    .set("sort", dept.getSort())
            );
            nodeList.add(treeNode);

        }

        String rootId = ApiStrategyFactory.getStrategy().getDeptRootId();


        // 0表示最顶层的id是0
        List<Tree<String>> treeList = TreeUtil.build(nodeList, rootId);

        return R.success(treeList);
    }


    /**
     * 模糊搜索用户
     *
     * @param userName 用户名/拼音/首字母
     * @return 匹配到的用户
     */
    @Override
    public R<List<OrgDataVo>> getOrgTreeUser(String userName) {

        List<UserDto> userList = ApiStrategyFactory.getStrategy().searchUser(userName, null);

        List<OrgDataVo> orgTreeDataVoList = new ArrayList<>();

        for (UserDto user : userList) {
            OrgDataVo orgTreeDataVo = new OrgDataVo();
            orgTreeDataVo.setId(user.getId());
            orgTreeDataVo.setName(user.getName());
            orgTreeDataVo.setType(NodeUserTypeEnum.USER.getValue());
            orgTreeDataVo.setAvatar(user.getAvatarUrl());

            orgTreeDataVo.setStatus(user.getStatus());
            orgTreeDataVoList.add(orgTreeDataVo);

        }

        return R.success(orgTreeDataVoList);
    }


    /**
     * 获取用户信息
     *
     * @param userId
     * @return
     */
    @Override
    public R getUserDetail(String userId) {


        ApiStrategy apiStrategy = ApiStrategyFactory.getStrategy();
        UserDto user = apiStrategy.getUser(userId, null);


        UserDetailVO userDetailVO = BeanUtil.copyProperties(user, UserDetailVO.class);

        //  String deptId = userDetailVO.getDeptId();

        List<String> deptIdList = userDetailVO.getDeptIdList();

        // List<DeptDto> deptList = ApiStrategyFactory.getStrategy().getDeptList(deptIdList);
        // userDetailVO.setDeptName(dept.getName());

        if (user.getParentId() != null) {
            UserDto userDto = apiStrategy.getUser(String.valueOf(user.getParentId()), null);
            NodeUser nodeUser = new NodeUser();
            nodeUser.setId(userDto.getId());
            nodeUser.setName(userDto.getName());
            nodeUser.setType(NodeUserTypeEnum.USER.getValue());
            nodeUser.setSelected(true);
            nodeUser.setAvatar(userDto.getAvatarUrl());
            userDetailVO.setParentShow(CollUtil.newArrayList(nodeUser));

        }

        {


            userDetailVO.setDeptIdList(deptIdList);

        }
        Map<String, String> userFieldData = apiStrategy.queryUserFieldData(userId);
        List<UserFieldDto> userFieldList = apiStrategy.queryUserFieldList();
        //添加扩展字段
        //判断有没有新的扩展字段
        List<UserFieldDataVo> userFieldDataVos = BeanUtil.copyToList(userFieldList, UserFieldDataVo.class);
        for (UserFieldDataVo userFieldDataVo : userFieldDataVos) {
            if (userFieldData != null) {
                userFieldDataVo.setData(userFieldData.get(userFieldDataVo.getKey()));
            }
        }


        userDetailVO.setUserFieldDataList(userFieldDataVos);

        List<String> roleIdList = apiStrategy.loadRoleIdListByUserId(userId);

        userDetailVO.setRoleIds(roleIdList);

        List<String> postIdList = apiStrategy.loadPostIdListByUserId(userId);
        userDetailVO.setPostIds(postIdList);

        //处理标签
        userDetailVO.setLabelIds(apiStrategy.loadLabelIdListByUserId(userId));

        return R.success(userDetailVO);
    }


}
