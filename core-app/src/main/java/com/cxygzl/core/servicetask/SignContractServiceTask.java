package com.cxygzl.core.servicetask;

import cn.hutool.extra.spring.SpringUtil;
import com.cxygzl.common.constants.ProcessInstanceConstant;
import com.cxygzl.common.dto.flow.HttpSetting;
import com.cxygzl.common.dto.flow.Node;
import com.cxygzl.core.node.NodeDataStoreFactory;
import com.cxygzl.core.utils.FlowableUtils;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.ServiceTask;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 审批任务处理器--java服务任务
 */
@Slf4j
public class SignContractServiceTask implements JavaDelegate {
    @Override
    public void execute(DelegateExecution execution) {

        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;
        String nodeIdO = entity.getActivityId();
        String flowId = entity.getProcessDefinitionKey();
        String processInstanceId = entity.getProcessInstanceId();

        ServiceTask currentFlowElement = (ServiceTask) entity.getCurrentFlowElement();


        String nodeId = FlowableUtils.getNodeIdFromExtension(currentFlowElement);

        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);


        //合同签署完了 通知业务

        Node node = NodeDataStoreFactory.getInstance().getNode(flowId, nodeId);
        if (node != null) {
            HttpSetting notifySetting = node.getNotifySetting();
            if (notifySetting != null) {
                Boolean enable = notifySetting.getEnable();
                if (enable != null && enable) {


                    HistoryService historyService =SpringUtil.getBean(HistoryService.class);
                    List<HistoricActivityInstance> list = historyService.createHistoricActivityInstanceQuery()
                            .processInstanceId(processInstanceId)
                            .activityId(nodeId)
                            .orderByHistoricActivityInstanceEndTime()
                            .desc()
                            .list();

                    list.get(0)


                    Map<String,Object> extraMap=new HashMap<>();
                    extraMap.put("contractSignType",node.getSignType());
                    if (node.getSignType().intValue() == ProcessInstanceConstant.SignContractSignTypeClass.DIFFERENT_FILE) {
                            //每人一份

                    }
                    if (node.getSignType().intValue() == ProcessInstanceConstant.SignContractSignTypeClass.SAME_FILE) {
                            //所有人签一份

                    }
                  //  HttpUtil.flowExtenstionHttpRequest(notifySetting, runtimeService.getVariables(processInstanceId), flowId, processInstanceId, null, null, extraMap);

                }
            }
        }


    }


}
