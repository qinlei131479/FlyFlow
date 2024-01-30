package com.cxygzl.biz.strategy.assignedtype.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.cxygzl.biz.api.ApiStrategyFactory;
import com.cxygzl.biz.service.IRemoteService;
import com.cxygzl.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import com.cxygzl.biz.vo.node.NodeFormatUserVo;
import com.cxygzl.biz.vo.node.NodeShowVo;
import com.cxygzl.common.constants.ProcessInstanceConstant;
import com.cxygzl.common.dto.flow.Node;
import com.cxygzl.common.dto.flow.NodeUser;
import com.cxygzl.common.dto.third.DeptDto;
import com.cxygzl.common.utils.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhj
 */
@Component
@Slf4j
public class FormDeptStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {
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
     * @param nodeFormatUserVoList
     * @param paramMap
     */
    @Override
    public void handle(Node node, String processInstanceId, NodeShowVo nodeVo,
                       List<NodeFormatUserVo> nodeFormatUserVoList,Map<String, Object> paramMap ) {



        //表单部门
        String formUser = node.getFormUserId();

        Object o = paramMap.get(formUser);
        if (o != null) {
            String jsonString = JsonUtil.toJSONString(o);
            if (StrUtil.isNotBlank(jsonString)) {
                List<NodeUser> nodeUserDtoList = JsonUtil.parseArray(jsonString, NodeUser.class);
                List<String> deptIdList =
                        nodeUserDtoList.stream().map(w -> (w.getId())).collect(Collectors.toList());

                if (CollUtil.isNotEmpty(deptIdList)) {

                    String deptUserType = node.getDeptUserType();
                    if (!ProcessInstanceConstant.AssignedTypeFormDeptUserTypeClass.LEADER.equals(deptUserType)) {
                        List<String> userIdList = ApiStrategyFactory.getStrategy().loadUserIdListByDeptIdList(deptIdList);
                        for (String aLong : userIdList) {
                            long count = nodeFormatUserVoList.stream()
                                    .filter(w -> StrUtil.equals(aLong, w.getId())).count();
                            if (count > 0) {
                                continue;
                            }
                            nodeFormatUserVoList.add(buildUser(aLong));
                        }
                    } else {
                        List<DeptDto> deptDtoList = SpringUtil.getBean(IRemoteService.class).queryDeptList(deptIdList).getData();
                        for (DeptDto deptDto : deptDtoList) {
                            List<String> leaderUserIdList = deptDto.getLeaderUserIdList();
                            for (String s : leaderUserIdList) {
                                long count = nodeFormatUserVoList.stream()
                                        .filter(w -> StrUtil.equals(s, w.getId())).count();
                                if (count > 0) {
                                    continue;
                                }
                                nodeFormatUserVoList.add(buildUser(s));
                            }
                        }
                    }


                }


            }
        }


    }
}
