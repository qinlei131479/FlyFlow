package cc.flyflow.plugins.flowable.servicetask;

import cc.flyflow.plugins.flowable.param.ParamDataStoreFactory;
import cc.flyflow.plugins.flowable.servicetask.ext.ManualServiceTask;
import cc.flyflow.plugins.flowable.utils.BizHttpUtil;
import cc.flyflow.plugins.flowable.utils.ExecutionUtil;
import cc.flyflow.inner.api.dto.node.VoteNode;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.ProcessDto;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.dto.form.SelectValue;
import cc.flyflow.outer.api.exception.BusinessException;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.delegate.DelegateExecution;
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

/**
 * 办理任务处理器--java服务任务
 */
@Slf4j
public class VoteServiceTask extends ManualServiceTask {


    /**
     * 执行 业务
     *
     * @param execution  执行对象
     * @param mainNodeId  业务节点id
     * @param activityId 当前节点id
     */
    @SneakyThrows
    @Override
    public void executeTask(DelegateExecution execution, String mainNodeId, String activityId) {

        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;
        String flowId = entity.getProcessDefinitionKey();
        String processInstanceId = entity.getProcessInstanceId();

        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

        {
            //处理投票结果 映射表单
            String tenantId = execution.getTenantId();
            VoteNode voteNode = (VoteNode) ParamDataStoreFactory.getInstance().getNode(flowId, mainNodeId, tenantId);
            String resultMappingFormId = voteNode.getResultMappingFormId();
            if (CharSequenceUtil.isNotBlank(resultMappingFormId)) {

                HistoryService historyService = SpringUtil.getBean(HistoryService.class);

                //执行js函数计算投票结果
                ScriptEngineManager scriptEngineManager = new ScriptEngineManager();
                ScriptEngine engine = scriptEngineManager.getEngineByName("nashorn");

                StringRedisTemplate stringRedisTemplate = SpringUtil.getBean(StringRedisTemplate.class);
                //主节点的执行id
                String mainExecutionId = stringRedisTemplate.opsForValue().get(CharSequenceUtil.format(FlyFlowConstant.RedisKeyClass.NODE_EXECUTION_TEMP_ID_KEY, mainNodeId));
                List<String> childExecutionIdList = ExecutionUtil.getChildExecutionIdList(mainExecutionId,
                        processInstanceId, tenantId);

                //userList 投票人列表
                //totalNum  总人数

                engine.eval(voteNode.getResultJsCode());

                // 调用JavaScript中的方法
                Invocable env = (Invocable) engine;

                //处理参数
                List<Dict> userList = new ArrayList<>();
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
                        List<Dict> formValueList = new ArrayList<>();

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
                List<FormItemVO> formItemVOList = processDto.getFormItems();
                FormItemVO formItemVO = formItemVOList.stream().filter(w -> CharSequenceUtil.equals(w.getId(), resultMappingFormId)).findFirst().orElse(null);
                if (formItemVO == null) {
                    throw new BusinessException("投票结果映射表单不存在");
                }

                Object options = formItemVO.getProps().getOptions();
                List<SelectValue> selectValueList = JsonUtil.parseArray(JsonUtil.toJSONString(options), SelectValue.class);

                SelectValue matchOption =
                        selectValueList.stream().filter(w -> CharSequenceUtil.equals(w.getKey(), Convert.toStr(result))).findFirst().orElse(null);
                if (matchOption == null) {
                    throw new BusinessException("投票结果映射表单选项值错误");
                }


                runtimeService.setVariable(processInstanceId, resultMappingFormId, CollUtil.newArrayList(matchOption));

            }
        }



    }

}
