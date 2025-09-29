package cc.flyflow.core.servicetask;

import cc.flyflow.core.param.ParamDataStoreFactory;
import cc.flyflow.core.utils.BizHttpUtil;
import cc.flyflow.core.utils.ExecutionUtil;
import cc.flyflow.core.utils.FlowableUtils;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.ProcessDto;
import cc.flyflow.outer.api.dto.flow.node.VoteNode;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.dto.form.SelectValue;
import cc.flyflow.outer.api.exception.BusinessException;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.ServiceTask;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.flowable.variable.api.history.HistoricVariableInstance;
import org.springframework.data.redis.core.StringRedisTemplate;

import javax.script.Invocable;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.NODE_JUMP_KEY;
import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.REJECT_PASS_AUTO_BACK_KEY;

/**
 * 办理任务处理器--java服务任务
 */
@Slf4j
public class VoteServiceTask implements JavaDelegate {
    @SneakyThrows
    @Override
    public void execute(DelegateExecution execution) {

        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;
        String nodeIdAtServiceTask = entity.getActivityId();
        String flowId = entity.getProcessDefinitionKey();
        String processInstanceId = entity.getProcessInstanceId();

        ServiceTask currentFlowElement = (ServiceTask) entity.getCurrentFlowElement();


        String nodeId = FlowableUtils.getNodeIdFromExtension(currentFlowElement);
        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

        {
            //处理投票结果 映射表单
            String tenantId = execution.getTenantId();
            VoteNode voteNode = (VoteNode) ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, tenantId);
            String resultMappingFormId = voteNode.getResultMappingFormId();
            if (StrUtil.isNotBlank(resultMappingFormId)) {

                HistoryService historyService = SpringUtil.getBean(HistoryService.class);

                //执行js函数计算投票结果
                ScriptEngineManager scriptEngineManager = new ScriptEngineManager();
                ScriptEngine engine = scriptEngineManager.getEngineByName("nashorn");

                StringRedisTemplate stringRedisTemplate = SpringUtil.getBean(StringRedisTemplate.class);
                //主节点的执行id
                String mainExecutionId = stringRedisTemplate.opsForValue().get(StrUtil.format(FlyFlowConstant.RedisKeyClass.NODE_EXECUTION_TEMP_ID_KEY, nodeId));
                List<String> childExecutionIdList = ExecutionUtil.getChildExecutionIdList(mainExecutionId,
                        processInstanceId, tenantId);

                //userList 投票人列表
                //totalNum  总人数

                engine.eval(voteNode.getResultJsCode());

                // 调用JavaScript中的方法
                Invocable env = (Invocable) engine;

                //处理参数
                List userList = new ArrayList();
                for (String s : childExecutionIdList) {

                    Boolean voteResult = runtimeService.getVariableLocal(s, FlyFlowConstant.VariableKey.VOTE_RESULT
                            , Boolean.class);
                    if (voteResult == null) {
                        continue;
                    }

                    HistoricTaskInstance historicTaskInstance = historyService.createHistoricTaskInstanceQuery()
                            .processInstanceId(processInstanceId)

                            .executionId(s)
                            .singleResult();


                    List<FormItemVO> formList = voteNode.getFormList();


                    Dict set = Dict.create().set("id", historicTaskInstance.getAssignee()).set("isSubmit", voteResult);
                    if (voteResult) {
                        List<Dict> formValueList = new ArrayList();

                        //处理表单的问题
                        HistoricVariableInstance historicVariableInstance = historyService.createHistoricVariableInstanceQuery()
                                .taskId(historicTaskInstance.getId())
                                .variableName(FlyFlowConstant.VariableKey.VOTE_TASK_VARIABLES).singleResult();
                        Map<String, Object> value = (Map<String, Object>) historicVariableInstance.getValue();
                        for (FormItemVO formItemVO : formList) {
                            Dict valueSet = Dict.create().set("id", formItemVO.getId()).set("value",
                                    value.get(formItemVO.getId()));
                            formValueList.add(valueSet);
                        }
                        set.set("formValueList", formValueList);
                    }

                    userList.add(set);

                }


                // 返回的结果
                Object result = env.invokeFunction("calcResult", userList, childExecutionIdList.size());


                ProcessDto processDto = BizHttpUtil.queryProcess(flowId, tenantId).getData();
                String formItems = processDto.getFormItems();
                List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItems, FormItemVO.class);
                FormItemVO formItemVO = formItemVOList.stream().filter(w -> StrUtil.equals(w.getId(), resultMappingFormId)).findFirst().orElse(null);
                if (formItemVO == null) {
                    throw new BusinessException("投票结果映射表单不存在");
                }

                Object options = formItemVO.getProps().getOptions();
                List<SelectValue> selectValueList = JsonUtil.parseArray(JsonUtil.toJSONString(options), SelectValue.class);

                SelectValue matchOption =
                        selectValueList.stream().filter(w -> StrUtil.equals(w.getKey(), Convert.toStr(result))).findFirst().orElse(null);
                if (matchOption == null) {
                    throw new BusinessException("投票结果映射表单选项值错误");
                }


                runtimeService.setVariable(processInstanceId, resultMappingFormId, CollUtil.newArrayList(matchOption));

            }
        }


        //审批通过自动跳转节点
        String autoJumpBackNodeId = execution.getVariable(StrUtil.format(REJECT_PASS_AUTO_BACK_KEY,
                nodeId), String.class);


        //删除自动跳回节点
        runtimeService.removeVariable(processInstanceId, StrUtil.format(REJECT_PASS_AUTO_BACK_KEY, nodeId));


        //审批通过

        if (StrUtil.isNotBlank(autoJumpBackNodeId)) {

            runtimeService.setVariable(execution.getId(), StrUtil.format(NODE_JUMP_KEY, autoJumpBackNodeId), nodeId);

            runtimeService.createChangeActivityStateBuilder()
                    .processInstanceId(processInstanceId)
                    .moveActivityIdTo(nodeIdAtServiceTask, autoJumpBackNodeId)
                    .changeState();
        }


    }

}
