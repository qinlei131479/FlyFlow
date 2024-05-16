package cc.flyflow.core.servicetask;

import cc.flyflow.common.dto.flow.node.SignContractNode;
import cc.flyflow.core.utils.FlowableUtils;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cc.flyflow.common.constants.ApproveAttachmentTypeEnum;
import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.dto.flow.HttpSetting;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.utils.HttpUtil;
import cc.flyflow.core.node.NodeDataStoreFactory;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.ServiceTask;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;
import org.flowable.engine.task.Attachment;
import org.flowable.task.api.Task;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.flowable.variable.api.history.HistoricVariableInstance;

import java.util.*;
import java.util.stream.Collectors;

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
        String executionId = entity.getId();
        String parentId = entity.getParentId();
        String tenantId = entity.getTenantId();

        ServiceTask currentFlowElement = (ServiceTask) entity.getCurrentFlowElement();


        String nodeId = FlowableUtils.getNodeIdFromExtension(currentFlowElement);

        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);
        TaskService taskService = SpringUtil.getBean(TaskService.class);


        //合同签署完了 通知业务

        Node node = NodeDataStoreFactory.getInstance().getNode(flowId, nodeId, tenantId);
        if (node != null) {

            SignContractNode signContractNode= (SignContractNode) node;

            HttpSetting notifySetting = signContractNode.getNotifySetting();
            if (notifySetting != null) {
                Boolean enable = notifySetting.getEnable();
                if (enable != null && enable) {


                    HistoryService historyService = SpringUtil.getBean(HistoryService.class);
                    List<HistoricActivityInstance> list = historyService.createHistoricActivityInstanceQuery()
                            .processInstanceId(processInstanceId)
                            .activityId(nodeId)
                            .orderByHistoricActivityInstanceEndTime()
                            .desc()
                            .list();


                    //数据结果
                    List<ContractInfo> dataList = new ArrayList();


                    String flowUniqueId = FlowableUtils.getFlowUniqueId(nodeId, flowId, processInstanceId, tenantId);
                    for (HistoricActivityInstance historicActivityInstance : list) {
                        String taskId = historicActivityInstance.getTaskId();

                        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
                        if (task != null) {
                            Object variableLocal = taskService.getVariableLocal(taskId, ProcessInstanceConstant.VariableKey.FLOW_UNIQUE_ID);
                            if (!StrUtil.equals(flowUniqueId, variableLocal.toString())) {
                                continue;
                            }

                            ContractInfo contractInfo = new ContractInfo();


                            Object result = runtimeService.getVariableLocal(task.getExecutionId(),
                                    ProcessInstanceConstant.VariableKey.SIGN_CONTRACT_RESULT
                            );

                            contractInfo.setResult(result);
                            contractInfo.setUserId(task.getAssignee());
                            contractInfo.setFinishTime(new Date());

                            List<Attachment> attachmentList = taskService.getTaskAttachments(taskId);

                            if (CollUtil.isNotEmpty(attachmentList)) {
                                Attachment attachment = attachmentList.stream().filter(w -> StrUtil.equals(w.getType(),
                                        ApproveAttachmentTypeEnum.CONTRACT.getType())).findAny().orElse(null);
                                if (attachment != null) {
                                    contractInfo.setUrl(attachment.getUrl());
                                }
                            }
                            dataList.add(contractInfo);

                        } else {

                            HistoricTaskInstance historicTaskInstance = historyService.createHistoricTaskInstanceQuery().taskId(taskId).singleResult();
                            String assignee = historicTaskInstance.getAssignee();


                            List<HistoricVariableInstance> variableInstanceList = historyService.createHistoricVariableInstanceQuery()
                                    .taskId(taskId)
                                    .list();

                            Map<String, Object> paramMap =
                                    variableInstanceList.stream().collect(Collectors.toMap(HistoricVariableInstance::getVariableName,
                                            HistoricVariableInstance::getValue));

                            if (paramMap.get(ProcessInstanceConstant.VariableKey.FLOW_UNIQUE_ID).equals(flowUniqueId)) {


                                Object result = runtimeService.getVariableLocal(historicTaskInstance.getExecutionId(),
                                        ProcessInstanceConstant.VariableKey.SIGN_CONTRACT_RESULT
                                );

                                ContractInfo contractInfo = new ContractInfo();
                                contractInfo.setResult(result);

                                contractInfo.setUserId(assignee);
                                contractInfo.setFinishTime(historicTaskInstance.getEndTime());


                                List<Attachment> attachmentList = taskService.getTaskAttachments(taskId);
                                if (CollUtil.isNotEmpty(attachmentList)) {
                                    Attachment attachment = attachmentList.stream().filter(w -> StrUtil.equals(w.getType(),
                                            ApproveAttachmentTypeEnum.CONTRACT.getType())).findAny().orElse(null);
                                    if (attachment != null) {
                                        contractInfo.setUrl(attachment.getUrl());
                                    }
                                }
                                dataList.add(contractInfo);
                            }


                        }


                    }

                    CollUtil.sort(dataList, new Comparator<ContractInfo>() {
                        @Override
                        public int compare(ContractInfo o1, ContractInfo o2) {

                            return o2.getFinishTime().compareTo(o1.getFinishTime());
                        }
                    });


                    Map<String, Object> extraMap = new HashMap<>();
                    extraMap.put("contractSignType", signContractNode.getSignType());
                    if (signContractNode.getSignType().intValue() == ProcessInstanceConstant.SignContractSignTypeClass.DIFFERENT_FILE) {
                        //每人一份
                        dataList.forEach(w -> w.setEffective(true));
                        extraMap.put("dataList", dataList);

                    }
                    if (signContractNode.getSignType().intValue() == ProcessInstanceConstant.SignContractSignTypeClass.SAME_FILE) {
                        //所有人签一份
                        boolean exist = false;
                        for (ContractInfo contractInfo : dataList) {
                            contractInfo.setEffective(false);
                            if (StrUtil.isNotBlank(contractInfo.getUrl()) && !exist) {
                                contractInfo.setEffective(true);
                                exist = true;
                            }
                        }

                        extraMap.put("dataList", dataList);


                    }
                    HttpUtil.flowExtenstionHttpRequest(notifySetting, runtimeService.getVariables(processInstanceId),
                            flowId, processInstanceId, null, null, extraMap, tenantId);

                }
            }
        }


    }


    @Data
    private static class ContractInfo {
        private String url;
        private Object result;
        private String userId;
        private Date finishTime;
        private Boolean effective;
    }

}
