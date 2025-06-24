package cc.flyflow.biz.service.impl;


import cc.flyflow.biz.api.ApiStrategy;
import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.service.IOrgService;
import cc.flyflow.biz.strategy.selectorg.OrgStrategyFactory;
import cc.flyflow.biz.vo.OrgDataVo;
import cc.flyflow.biz.vo.OrgSelectShowVo;
import cc.flyflow.biz.vo.UserDetailVO;
import cc.flyflow.biz.vo.UserFieldDataVo;
import cc.flyflow.biz.vo.org.SelectOrgTreeVo;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.FromOtherNodeScope;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.dto.third.UserFieldDto;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNode;
import cn.hutool.core.lang.tree.TreeUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
@Slf4j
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
        if (scopeConfig != null && scopeConfig.getType() != FlyFlowConstant.SelectOrgScopeTypeClass.ALL) {

            OrgSelectShowVo build = OrgStrategyFactory.getScopeStrategy(scopeConfig.getType()).build(scopeConfig, deptId);
            return R.success(build);

        }

        //选择用户 也是选择组织 包含部门的 只是前端要处理 不能选择部门而已
        if(type.equals(FlyFlowConstant.SelectOrgType.USER)){
            type=FlyFlowConstant.SelectOrgType.ORG;
        }


        OrgSelectShowVo orgSelectShowVo = OrgStrategyFactory.getStrategy(type).build(deptId);

        return R.success(orgSelectShowVo);
    }


    /**
     * 查询所有的组织架构 并树形显示
     *
     * @return
     */
    @Override
    public R getOrgTreeDataAll(String keywords, Integer status) {

        List<DeptDto> deptDtoList = ApiStrategyFactory.getStrategy().loadAllDept(null, null);


        if (StrUtil.isNotBlank(keywords) || status != null) {
            List list = new ArrayList();
            for (DeptDto dept : deptDtoList) {
                List<String> leaderIdList = dept.getLeaderUserIdList();

                //主管id集合

                Map<String, UserDto> userDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(CollUtil.newHashSet(leaderIdList), null);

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

            Map<String, UserDto> userDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(CollUtil.newHashSet(leaderIdList), null);


            for (String s : leaderIdList) {
                UserDto user = userDtoMap.get(s);
                if (user == null) {
                    log.error("查询部门主管：{} 未找到用户对象",s);
                    continue;
                }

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
