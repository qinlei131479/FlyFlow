package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.service.IProcessInstanceRecordService;
import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author zhj
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class SelfStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {

    private final IProcessInstanceRecordService processInstanceRecordService;


    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(ProcessInstanceConstant.AssignedTypeClass.SELF);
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
                                 Map<String, Object> paramMap ) {

        //返回的数据
        List<NodeUser> dataList = new ArrayList<>();


        //发起人自己
        if(StrUtil.isNotBlank(processInstanceId)){
            ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceId(processInstanceId);

            NodeUser nodeUser =
                    NodeUser.builder().id(processInstanceRecord.getUserId()).type(NodeUserTypeEnum.USER.getKey()).containChildrenDept(false).build();
            dataList.add(nodeUser);

        }else{

            NodeUser nodeUser =
                    NodeUser.builder().id(StpUtil.getLoginIdAsString()).type(NodeUserTypeEnum.USER.getKey()).containChildrenDept(false).build();
            dataList.add(nodeUser);
        }

        return dataList;
    }
}
