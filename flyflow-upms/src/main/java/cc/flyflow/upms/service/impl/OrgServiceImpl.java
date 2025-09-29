package cc.flyflow.upms.service.impl;


import cc.flyflow.inner.api.strategy.ApiStrategy;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeUserTypeEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.flow.node.FromOtherNodeScope;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.third.DeptDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.dto.third.UserFieldDto;
import cc.flyflow.upms.dto.request.SelectOrgTreeVo;
import cc.flyflow.upms.dto.response.OrgDataVo;
import cc.flyflow.upms.dto.response.OrgSelectShowVo;
import cc.flyflow.upms.dto.response.UserDetailVO;
import cc.flyflow.upms.dto.response.UserFieldDataVo;
import cc.flyflow.upms.selectorg.OrgStrategyFactory;
import cc.flyflow.upms.service.IOrgService;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNode;
import cn.hutool.core.lang.tree.TreeUtil;
import cn.hutool.core.text.CharSequenceUtil;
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
     * @return 组织架构树数据
     */
    @Override
    public R<OrgSelectShowVo> getOrgTreeData(SelectOrgTreeVo selectOrgTreeVo) {

        String deptId = selectOrgTreeVo.getDeptId();
        String type = selectOrgTreeVo.getType();
        FromOtherNodeScope scopeConfig = selectOrgTreeVo.getScopeConfig();

        String rootId = ApiStrategyFactory.getStrategy().getDeptRootId();

        if (CharSequenceUtil.isBlank(deptId)) {
            deptId = rootId;
        }
        if (scopeConfig != null && scopeConfig.getType() != FlyFlowConstant.SelectOrgScopeTypeClass.ALL) {

            OrgSelectShowVo build = OrgStrategyFactory.getScopeStrategy(scopeConfig.getType()).build(scopeConfig, deptId);
            return R.success(build);

        }

        //选择用户 也是选择组织 包含部门的 只是前端要处理 不能选择部门而已
        if (type.equals(FlyFlowConstant.SelectOrgType.USER)) {
            type = FlyFlowConstant.SelectOrgType.ORG;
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
    public R<Object> getOrgTreeDataAll(String keywords, Integer status) {

        List<DeptDto> deptDtoList = ApiStrategyFactory.getStrategy().loadAllDept(null, null);


        if (CharSequenceUtil.isNotBlank(keywords) || status != null) {
            List<Object> list = new ArrayList<>();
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
                    log.error("查询部门主管：{} 未找到用户对象", s);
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
    public R<UserDetailVO> getUserDetail(String userId) {


        ApiStrategy apiStrategy = ApiStrategyFactory.getStrategy();
        UserDto user = apiStrategy.getUser(userId, null);


        UserDetailVO userDetailVO = BeanUtil.copyProperties(user, UserDetailVO.class);


        List<String> deptIdList = userDetailVO.getDeptIdList();


        if (user.getParentId() != null) {
            UserDto userDto = apiStrategy.getUser(user.getParentId(), null);
            NodeUser nodeUser = new NodeUser();
            nodeUser.setId(userDto.getId());
            nodeUser.setName(userDto.getName());
            nodeUser.setType(NodeUserTypeEnum.USER.getValue());
            nodeUser.setSelected(true);
            nodeUser.setAvatar(userDto.getAvatarUrl());
            userDetailVO.setParentShow(CollUtil.newArrayList(nodeUser));

        }


        userDetailVO.setDeptIdList(deptIdList);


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
