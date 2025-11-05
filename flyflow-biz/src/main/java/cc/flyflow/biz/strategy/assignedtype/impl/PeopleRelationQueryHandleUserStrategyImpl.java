package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.inner.api.api.upms.PeopleRelationApi;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.config.PeopleRelationConfig;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.inner.api.utils.FlowUtil;
import cc.flyflow.inner.api.utils.UserUtil;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeUserTypeEnum;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 关联业务查询经办人
 *
 * @author zhj
 */
@Component
@Slf4j
public class PeopleRelationQueryHandleUserStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AssignedTypeClass.PEOPLE_RELATION_BIZ_QUERY_HANDLE_USER);
    }

    /**
     * 处理评论显示
     *
     * @param node
     * @param processInstanceId
     * @param paramMap
     * @param flowId
     * @param tenantId
     * @param processTenantId
     */
    @Override
    public List<NodeUser> handle(Node node, String processInstanceId,
                                 Map<String, Object> paramMap, String flowId, String tenantId, String processTenantId) {

        SuperUserNode superUserNode = (SuperUserNode) node;

        PeopleRelationConfig peopleRelationConfig = superUserNode.getPeopleRelationConfig();
        Assert.notNull(peopleRelationConfig, StrUtil.format("请完善节点[{}]配置",node.getNodeName()));
        String bizCode = peopleRelationConfig.getBizCode();

        //人员来源
        String peopleFrom = superUserNode.getPeopleFrom();

        List<String> baseUserIdList = new ArrayList<>();

        if (CharSequenceUtil.equals(peopleFrom, FlyFlowConstant.AssignedUserPeopleRelationUserFromTypeClass.ROOT_USER)) {
            //发起人
            //发起人
            String startUserId = FlowUtil.getStartUserId(paramMap);
            if (CharSequenceUtil.isBlank(startUserId)) {
                startUserId = UserUtil.getCurrentUserId();
            }
            baseUserIdList.add(startUserId);
        } else if (CharSequenceUtil.equals(peopleFrom, FlyFlowConstant.AssignedUserPeopleRelationUserFromTypeClass.USER_FORM)) {
            //人员表单
            //人员表单
            String formUserId = superUserNode.getFormUserId();

            Object o = paramMap.get(formUserId);
            if (o != null) {
                String jsonString = JsonUtil.toJSONString(o);
                if (CharSequenceUtil.isNotBlank(jsonString)) {
                    List<NodeUser> nodeUserDtoList = JsonUtil.parseArray(jsonString, NodeUser.class);
                    List<String> userIdList =
                            nodeUserDtoList.stream().map(NodeUser::getId).toList();

                    baseUserIdList.addAll(userIdList);

                }
            }

        } else {
            return new ArrayList<>();
        }

        //查询业务数据


        PeopleRelationApi bean = SpringUtil.getBean(PeopleRelationApi.class);
        List<String> userIdList = bean.queryPeopleRelationBizHandleUserIdList(bizCode, baseUserIdList).getData();

        //返回的数据
        List<NodeUser> dataList = new ArrayList<>();

        for (String s : userIdList) {
            NodeUser nodeUser =
                    NodeUser.builder().id(s).tenantId(processTenantId).type(NodeUserTypeEnum.USER.getValue()).containChildrenDept(false).build();
            dataList.add(nodeUser);
        }


        return dataList;

    }
}
