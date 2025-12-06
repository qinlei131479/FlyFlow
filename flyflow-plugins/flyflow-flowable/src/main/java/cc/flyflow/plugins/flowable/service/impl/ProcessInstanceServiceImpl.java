package cc.flyflow.plugins.flowable.service.impl;

import cc.flyflow.inner.api.api.core.ProcessInstanceApi;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.*;
import cc.flyflow.outer.api.utils.TenantUtil;
import cc.flyflow.plugins.flowable.utils.FlowableUtils;
import cn.hutool.core.collection.CollUtil;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.common.engine.impl.util.IoUtil;
import org.flowable.engine.*;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.engine.history.HistoricActivityInstanceQuery;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;
import org.flowable.engine.runtime.Execution;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.image.impl.DefaultProcessDiagramGenerator;
import org.flowable.task.api.TaskQuery;
import org.flowable.variable.api.history.HistoricVariableInstance;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author: xiaoge
 * @description
 * @date 2023-11-08 17:30
 */
@Component("processInstanceServiceImplAtCore")
public class ProcessInstanceServiceImpl implements ProcessInstanceApi {

    @Resource
    private RuntimeService runtimeService;

    @Resource
    private ProcessEngine processEngine;

    @Resource
    private TaskService taskService;


    @Resource
    private HistoryService historyService;

    @Resource
    private RepositoryService repositoryService;

    /**
     * 删除流程
     *
     * @param processInstanceParamDto
     * @return
     */
    @Transactional
    @Override
    public R<Object> delete(ProcessInstanceParamDto processInstanceParamDto) {


        List<String> processInstanceIdList = processInstanceParamDto.getProcessInstanceIdList();


        //批量删除
        if (CollUtil.isNotEmpty(processInstanceIdList)) {
            //删除进行中的数据
            runtimeService.bulkDeleteProcessInstances(processInstanceIdList, processInstanceParamDto.getReason());

        }
        return R.success();
    }

    /**
     * 查询统计数据
     *
     * @param userId
     * @return
     */
    @Override
    public R<IndexPageStatistics> querySimpleData(String userId) {
        String tenantId = TenantUtil.get();
        TaskQuery taskQuery = taskService.createTaskQuery().taskTenantId(tenantId);

        //待办数量
        long pendingNum = taskQuery.taskAssignee((userId)).count();
        //已完成任务
        HistoricActivityInstanceQuery historicActivityInstanceQuery =
                historyService.createHistoricActivityInstanceQuery().activityTenantId(tenantId);

        long completedNum = historicActivityInstanceQuery.taskAssignee(String.valueOf(userId)).finished().count();


        IndexPageStatistics indexPageStatistics = IndexPageStatistics.builder().pendingNum(pendingNum).completedNum(completedNum).build();

        return R.success(indexPageStatistics);
    }

    /**
     * 查询变量
     *
     * @param paramDto
     * @return
     */
    @Override
    public R<Map<String, Object>> queryVariables(VariableQueryParamDto paramDto) {
        long count =
                runtimeService.createProcessInstanceQuery()
//                        .processInstanceTenantId(TenantUtil.get())
                        .processInstanceId(paramDto.getProcessInstanceId())
                        .count();
        if (count > 0) {

            Map<String, Object> variables = runtimeService.getVariables(paramDto.getProcessInstanceId());


            return R.success(variables);
        }

        List<HistoricVariableInstance> list =
                historyService.createHistoricVariableInstanceQuery().processInstanceId(paramDto.getProcessInstanceId()).list();

        Map<String, Object> variables = new HashMap<>();
        for (HistoricVariableInstance historicVariableInstance : list) {
            variables.put(historicVariableInstance.getVariableName(), historicVariableInstance.getValue());
        }

        return R.success(variables);
    }

    /**
     * 查询进行中的执行变量
     *
     * @param paramDto
     * @param nodeUniqueId
     * @return
     */
    @Override
    public R<Map<String, Object>> queryExecutionVariablesOfProcessing(String processInstanceId, String nodeUniqueId) {
        List<Execution> list = runtimeService.createExecutionQuery()
                .processInstanceId(processInstanceId)
                .variableValueEquals(FlyFlowConstant.VariableKey.NODE_UNIQUE_ID, nodeUniqueId)
                .list();
        if (CollUtil.size(list) == 1) {
            Map<String, Object> variables = runtimeService.getVariables(list.get(0).getId());
            return R.success(variables);
        }
        Execution e =null;

        if(CollUtil.size(list)>1){
            for (Execution execution : list) {
                ExecutionEntityImpl executionEntity = (ExecutionEntityImpl) execution;
                boolean isActive = executionEntity.getIsActive();
                if(!isActive){
                    continue;
                }
                e = execution;
            }
        }
        Map<String, Object> variables = runtimeService.getVariables(e.getId());


        return R.success(variables);
    }

    /**
     * 修改流程变量
     *
     * @param taskParamDto
     * @return
     */
    @Override
    public R<Object> editFormValue(TaskParamDto taskParamDto) {
        String processInstanceId = taskParamDto.getProcessInstanceId();
        Map<String, Object> paramMap = taskParamDto.getParamMap();
        if (runtimeService.createProcessInstanceQuery().processInstanceTenantId(TenantUtil.get()).processInstanceId(processInstanceId).count() > 0) {
            runtimeService.setVariables(processInstanceId, paramMap);
        } else {
            return R.fail("流程已结束，不能修改表单");
        }
        return R.success();
    }

    /**
     * 挂起流程实例
     *
     * @param processInstanceId
     * @return
     */
    @Override
    public R<Object> suspend(String processInstanceId) {

        String tenantId = TenantUtil.get();
        ProcessInstance processInstance = runtimeService.createProcessInstanceQuery().processInstanceId(processInstanceId).processInstanceTenantId(tenantId).singleResult();
        if (processInstance == null) {
            return R.fail("流程实例不存在");
        }
        if (processInstance.isSuspended()) {
            return R.fail("当前流程已挂起");
        }
        runtimeService.suspendProcessInstanceById(processInstanceId);
        return R.success();
    }

    /**
     * 激活挂起的流程实例
     *
     * @param processInstanceId
     * @return
     */
    @Override
    public R<Object> active(String processInstanceId) {
        String tenantId = TenantUtil.get();
        ProcessInstance processInstance = runtimeService.createProcessInstanceQuery().processInstanceId(processInstanceId).processInstanceTenantId(tenantId).singleResult();
        if (!processInstance.isSuspended()) {
            return R.fail("当前流程未挂起，无需激活");
        }
        runtimeService.activateProcessInstanceById(processInstanceId);
        return R.success();
    }

    /**
     * 查询流程实例参数
     *
     * @param processInstanceId
     * @param tenantId
     * @return
     */
    @Override
    public R<ProcessInstanceRecordParamDto> queryProcessInstanceRecord(String processInstanceId, String tenantId) {

        ProcessInstance processInstance = runtimeService.createProcessInstanceQuery().processInstanceId(processInstanceId).processInstanceTenantId(tenantId).singleResult();
        if (processInstance != null) {
            ProcessInstanceRecordParamDto processInstanceRecordParamDto = new ProcessInstanceRecordParamDto();
            String startUserId = processInstance.getStartUserId();
            processInstanceRecordParamDto.setUserId(startUserId);
            processInstanceRecordParamDto.setFlowId(FlowableUtils.getFlowId(processInstance.getProcessDefinitionId(),
                    tenantId));
            processInstanceRecordParamDto.setProcessInstanceBizKey(processInstance.getBusinessKey());
            processInstanceRecordParamDto.setProcessInstanceId(processInstanceId);
            return R.success(processInstanceRecordParamDto);
        }
        HistoricProcessInstance historicProcessInstance = historyService.createHistoricProcessInstanceQuery().processInstanceId(processInstanceId).processInstanceTenantId(tenantId).singleResult();
        if (historicProcessInstance != null) {
            ProcessInstanceRecordParamDto processInstanceRecordParamDto = new ProcessInstanceRecordParamDto();
            String startUserId = historicProcessInstance.getStartUserId();
            processInstanceRecordParamDto.setUserId(startUserId);
            processInstanceRecordParamDto.setFlowId(FlowableUtils.getFlowId(historicProcessInstance.getProcessDefinitionId(),
                    tenantId));
            processInstanceRecordParamDto.setProcessInstanceBizKey(historicProcessInstance.getBusinessKey());
            processInstanceRecordParamDto.setProcessInstanceId(processInstanceId);
            return R.success(processInstanceRecordParamDto);
        }
        return R.fail("流程实例不存在");
    }

    /**
     * 渲染图片显示
     *
     * @param processInstanceId 流程示例id
     * @return
     */
    @SneakyThrows
    @Override
    public R<byte[]> renderImage(String processInstanceId) {
        // 或者获取单个流程实例的图

        String procDefId;
        ProcessInstance processInstance = runtimeService.createProcessInstanceQuery()
                .processInstanceId(processInstanceId)
                .singleResult();
        if (processInstance == null) {
            HistoricProcessInstance historicProcessInstance = historyService.createHistoricProcessInstanceQuery().processInstanceId(processInstanceId).singleResult();
            procDefId = historicProcessInstance.getProcessDefinitionId();

        } else {
            procDefId = processInstance.getProcessDefinitionId();
        }

        BpmnModel bpmnModel = repositoryService.getBpmnModel(procDefId);
        DefaultProcessDiagramGenerator defaultProcessDiagramGenerator = new DefaultProcessDiagramGenerator(); // 创建默认的流程图生成器
        String imageType = "png"; // 生成图片的类型
        List<String> highLightedActivities = new ArrayList<>(); // 高亮节点集合
        List<String> highLightedFlows = new ArrayList<>(); // 高亮连线集合
        List<HistoricActivityInstance> hisActInsList = historyService.createHistoricActivityInstanceQuery()
                .processInstanceId(processInstanceId)
                .list(); // 查询所有历史节点信息
        hisActInsList.forEach(historicActivityInstance -> { // 遍历
            if("sequenceFlow".equals(historicActivityInstance.getActivityType())) {
                // 添加高亮连线
                highLightedFlows.add(historicActivityInstance.getActivityId());
            } else {
                // 添加高亮节点
                highLightedActivities.add(historicActivityInstance.getActivityId());
            }
        });
        String activityFontName = "宋体"; // 节点字体
        String labelFontName = "微软雅黑"; // 连线标签字体
        String annotationFontName = "宋体"; // 连线标签字体
        ClassLoader customClassLoader = null; // 类加载器
        double scaleFactor = 1.0d; // 比例因子，默认即可
        boolean drawSequenceFlowNameWithNoLabelDI = true; // 不设置连线标签不会画
        // 生成图片
        InputStream in = defaultProcessDiagramGenerator.generateDiagram(bpmnModel, imageType, highLightedActivities
                , highLightedFlows, activityFontName, labelFontName, annotationFontName, customClassLoader,
                scaleFactor, drawSequenceFlowNameWithNoLabelDI); // 获取输入流

        byte[] bytes = in.readAllBytes();
        IoUtil.closeSilently(in);



        return R.success(bytes);
    }
}
