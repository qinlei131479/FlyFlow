package cc.flyflow.plugins.flowable.cmd;

import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.exception.BusinessException;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ArrayUtil;
import org.flowable.bpmn.model.Activity;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.bpmn.model.MultiInstanceLoopCharacteristics;
import org.flowable.common.engine.api.FlowableException;
import org.flowable.common.engine.impl.interceptor.Command;
import org.flowable.common.engine.impl.interceptor.CommandContext;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.impl.cfg.ProcessEngineConfigurationImpl;
import org.flowable.engine.impl.persistence.entity.ExecutionEntity;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityManager;
import org.flowable.engine.impl.util.CommandContextUtil;
import org.flowable.engine.impl.util.ProcessDefinitionUtil;
import org.flowable.task.service.impl.persistence.entity.TaskEntity;
import org.flowable.task.service.impl.persistence.entity.TaskEntityManager;

import java.util.List;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.ASSIGNEE_LIST;

/**
 * @author: xiaoge
 * @version 1.0
 * @date 2024/9/9 20:59
 */
public class AddMultiInstanceAfterCmd implements Command<Void> {


    //当前任务编号
    private String taskId;
    //被加签人
    private List<String> addUserTaskAssign;

    public AddMultiInstanceAfterCmd(String taskId,
                                    List<String> addUserTaskAssign) {
        this.taskId = taskId;
        this.addUserTaskAssign = addUserTaskAssign;
    }

    @Override
    public Void execute(CommandContext commandContext) {
        ProcessEngineConfigurationImpl processEngineConfiguration =
                CommandContextUtil.getProcessEngineConfiguration(commandContext);
        TaskEntityManager taskEntityManager = processEngineConfiguration.getTaskServiceConfiguration().getTaskEntityManager();
        ExecutionEntityManager executionEntityManager = processEngineConfiguration.getExecutionEntityManager();
        //根据任务id获取任务实例
        TaskEntity taskEntity = taskEntityManager.findById(taskId);
        //根据执行实例ID获取当前执行实例
        ExecutionEntity currentExecutionEntity =
                executionEntityManager.findById(taskEntity.getExecutionId());
        //获取多实例的根执行实例
        ExecutionEntity multiExecutionEntity = searchForMultiInstanceActivity(taskEntity, executionEntityManager);
        //判断当前执行实例的节点是否是多实例节点
        BpmnModel bpmnModel = ProcessDefinitionUtil.getBpmnModel(multiExecutionEntity.getProcessDefinitionId());
        Activity miActivityElement = (Activity) bpmnModel.getFlowElement(multiExecutionEntity.getCurrentActivityId());
        MultiInstanceLoopCharacteristics loopCharacteristics = miActivityElement.getLoopCharacteristics();
        if (loopCharacteristics == null) {
            throw new FlowableException("此节点不是多实例节点");
        }
        //判断是否是串行行多实例
        if (!loopCharacteristics.isSequential()) {
            throw new FlowableException("此节点非串行节点");
        }

        RuntimeService runtimeService = processEngineConfiguration.getRuntimeService();

        //查询多实例用户的变量
        List<String> assigneeList = (List<String>) runtimeService.getVariableLocal(multiExecutionEntity.getId(), ASSIGNEE_LIST);


        //获取当前任务在多实例中的次序
        Integer loopCounter = currentExecutionEntity.getVariableLocal(FlyFlowConstant.FlowableVariable.LOOP_COUNTER,
                Integer.class);
        //判断未执行的和新增的是否有交集
        checkUnExeMatched(assigneeList, loopCounter);
        //操作多实例用户的变量
        List<String> list = CollUtil.reverseNew(addUserTaskAssign);
        for (String s : list) {
            assigneeList.add(loopCounter + 1, s);

        }
        runtimeService.setVariableLocal(multiExecutionEntity.getId(), ASSIGNEE_LIST, assigneeList);

        //多实例实例数内置变量+1
        Integer nrOfInstances = (Integer) multiExecutionEntity.getVariableLocal(FlyFlowConstant.FlowableVariable.NR_OF_INSTANCES);
        multiExecutionEntity.setVariableLocal(FlyFlowConstant.FlowableVariable.NR_OF_INSTANCES, nrOfInstances + addUserTaskAssign.size());

        return null;
    }

    private void checkUnExeMatched(List<String> assigneeList, Integer loopCounter) {
        List<String> sub = CollUtil.sub(assigneeList, loopCounter + 1, assigneeList.size());

        int size = sub.size();

        List<String> sub1 = CollUtil.removeAny(sub, ArrayUtil.toArray(addUserTaskAssign, String.class));
        if (sub1.size() != size) {
            throw new BusinessException("加签人员已存在于节点未执行人员中，请勿重复添加");
        }
    }

    protected ExecutionEntity searchForMultiInstanceActivity(TaskEntity taskEntity, ExecutionEntityManager executionEntityManager) {
        ExecutionEntity miExecution = null;
        ExecutionEntity taskExecution =
                executionEntityManager.findById(taskEntity.getExecutionId());
        ExecutionEntity parentExecution =
                executionEntityManager.findById(taskExecution.getParentId());
        if (taskEntity.getTaskDefinitionKey().equals(parentExecution.getActivityId()) && parentExecution.isMultiInstanceRoot()) {
            miExecution = parentExecution;
        }
        if (miExecution == null) {
            throw new FlowableException("Multiple multi instance executions found for " +
                    "activity id " + taskEntity.getTaskDefinitionKey());
        }

        return miExecution;
    }
}
