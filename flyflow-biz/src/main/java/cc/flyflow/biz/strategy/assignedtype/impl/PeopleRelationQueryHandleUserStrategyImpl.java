package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.biz.utils.UserUtil;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.PeopleRelation;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.common.service.biz.IRemoteService;
import cc.flyflow.common.utils.FlowUtil;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 关联业务查询经办人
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
        return TenantUtil.setAndReverse(processTenantId,()-> {

            SuperUserNode superUserNode= (SuperUserNode) node;

            PeopleRelation peopleRelation = superUserNode.getPeopleRelation();
            String bizCode = peopleRelation.getBizCode();

            //人员来源
            String peopleFrom = superUserNode.getPeopleFrom();

            List<String> baseUserIdList=new ArrayList<>();

            if(StrUtil.equals(peopleFrom, FlyFlowConstant.AssignedUserPeopleRelationUserFromTypeClass.ROOT_USER)){
                //发起人
                //发起人
                String startUserId = FlowUtil.getStartUserId(paramMap);
                if(StrUtil.isBlank(startUserId)){
                    startUserId= UserUtil.getCurrentUserId();
                }
                baseUserIdList.add(startUserId);
            } else if (StrUtil.equals(peopleFrom, FlyFlowConstant.AssignedUserPeopleRelationUserFromTypeClass.USER_FORM)) {
                //人员表单
                //人员表单
                String formUserId = superUserNode.getFormUserId();

                Object o = paramMap.get(formUserId);
                if (o != null) {
                    String jsonString = JsonUtil.toJSONString(o);
                    if (StrUtil.isNotBlank(jsonString)) {
                        List<NodeUser> nodeUserDtoList = JsonUtil.parseArray(jsonString, NodeUser.class);
                        List<String> userIdList =
                                nodeUserDtoList.stream().map(NodeUser::getId).collect(Collectors.toList());

                        baseUserIdList.addAll(userIdList);

                    }
                }

            }else{
                return new ArrayList<>();
            }

            //查询业务数据



            IRemoteService bean = SpringUtil.getBean(IRemoteService.class);
            List<String> userIdList = bean.queryPeopleRelationBizHandleUserIdList(bizCode,baseUserIdList).getData();

            //返回的数据
            List<NodeUser> dataList = new ArrayList<>();

            for (String s : userIdList) {
                NodeUser nodeUser =
                        NodeUser.builder().id(s).tenantId(processTenantId).type(NodeUserTypeEnum.USER.getValue()).containChildrenDept(false).build();
                dataList.add(nodeUser);
            }



            return dataList;

        });
    }
}
