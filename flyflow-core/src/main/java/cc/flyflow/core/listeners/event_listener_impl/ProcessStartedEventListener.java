package cc.flyflow.core.listeners.event_listener_impl;

import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.FlowSettingDto;
import cc.flyflow.common.dto.ProcessInstanceRecordParamDto;
import cc.flyflow.common.dto.flow.HttpSetting;
import cc.flyflow.common.dto.flow.HttpSettingData;
import cc.flyflow.common.utils.FlowUtil;
import cc.flyflow.common.utils.HttpUtil;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.core.listeners.EventListenerStrategy;
import cc.flyflow.core.param.ParamDataStoreFactory;
import cc.flyflow.core.utils.BizHttpUtil;
import cc.flyflow.core.utils.ExecutionUtil;
import cc.flyflow.core.utils.FlowableUtils;
import cn.hutool.core.bean.BeanPath;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEventType;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.event.impl.FlowableProcessStartedEventImpl;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.Duration;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static cc.flyflow.common.constants.FlyFlowConstant.VariableKey.*;

/**
 * 流程开始了
 *
 * @author Huijun Zhao
 * @description
 * @date 2023-10-10 10:12
 */
@Slf4j
@Component
public class ProcessStartedEventListener implements EventListenerStrategy, InitializingBean {

    @Resource
    private RedisTemplate redisTemplate;

    /**
     * 处理数据
     *
     * @param event
     * @return
     */
    @Override
    public void handle(FlowableEvent event) {

        //流程开始了
        FlowableProcessStartedEventImpl flowableProcessStartedEvent = (FlowableProcessStartedEventImpl) event;

        ExecutionEntityImpl entity = (ExecutionEntityImpl) flowableProcessStartedEvent.getEntity();
        DelegateExecution execution = flowableProcessStartedEvent.getExecution();
        String flowId = entity.getProcessDefinitionKey();
        String tenantId = entity.getTenantId();

        //上级实例id 主要是涉及到子流程的
        String parentProcessInstanceId = flowableProcessStartedEvent.getNestedProcessInstanceId();
        {
            //设置唯一id

            String s = IdUtil.fastSimpleUUID();


            String redisKey = StrUtil.format(FlyFlowConstant.RedisKeyClass.REDIS_KEY_OF_FLOW_UNIQUE_ID, entity.getProcessInstanceId());
            String value = StrUtil.format("{}||||{}", START_NODE, s);
            long score = System.currentTimeMillis();


            //存入db
            ParamDataStoreFactory.getInstance().saveAll(redisKey, value, score, tenantId);

            //支持自动跳过
            execution.setVariable(ENABLE_SKIP_EXPRESSION, true);
            if (StrUtil.isNotBlank(parentProcessInstanceId)) {
                //子流程发起人处理表单
                execution.setVariable(SUB_PROCESS_STARTER_NODE, true);
            } else {
                execution.setVariable(SUB_PROCESS_STARTER_NODE, false);
            }
        }

        execution.setVariable(START_PROCESS_TIME, new Date());


        String processInstanceId = flowableProcessStartedEvent.getProcessInstanceId();

        String startUserId = FlowableUtils.getStartUserId(execution);
        log.info("发起人id：{}", startUserId);
        //存入发起人id变量 之所以放这里 是因为子流程也会发起 就默认赋值了  存入这个变量是为了待办任务便于查询
        execution.setVariable(STARTER_USER_ID,startUserId);
        //存入上级流程实例id到流程变量
        if(StrUtil.isNotBlank(parentProcessInstanceId)) {
            execution.setVariable(PARENT_PROCESS_INSTANCE_ID, parentProcessInstanceId);
        }
        Map<String, Object> variables = execution.getVariables();
        FlowSettingDto flowSettingDto = BizHttpUtil.queryProcessSetting(flowId, execution.getTenantId()).getData();
        {


            //流程编号
            String processInstanceBizCode = StrUtil.format("BIZ{}{}", DateUtil.format(new Date(), "yyyyMMddHHmmss"), RandomUtil.randomStringUpper(6));
            FlowSettingDto.CustomRule customRule = flowSettingDto.getCustomRule();
            if (customRule != null && customRule.getEnable()) {
                String prefix = customRule.getPrefix();
                Integer middle = customRule.getMiddle();
                Integer serino = customRule.getSerino();

                String middleS = "";
                if (middle == 2) {
                    middleS = "-";
                }
                if (middle == 3) {
                    middleS = "|";
                }
                if (middle == 4) {
                    middleS = DateUtil.format(new Date(), "yyyyMMdd");
                }

                String redisKey = StrUtil.format(FlyFlowConstant.RedisKeyClass.BIZ_CODE, prefix, middleS);
                Long increment = redisTemplate.opsForValue().increment(redisKey);

                processInstanceBizCode = StrUtil.format("{}{}{}", prefix, middleS, StrUtil.fillBefore(String.valueOf(increment), '0', serino));

                if (middle == 4 && increment <= 1) {
                    //设置过期时间
                    redisTemplate.expire(redisKey, Duration.ofDays(1));
                }

            }
            RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);
            runtimeService.setVariable(processInstanceId, PROCESS_INSTANCE_CODE, processInstanceBizCode);

            ProcessInstanceRecordParamDto processInstanceRecordParamDto = new ProcessInstanceRecordParamDto();
            processInstanceRecordParamDto.setUserId(startUserId);
            processInstanceRecordParamDto.setMainDeptId(MapUtil.getStr(variables,
                    START_USER_MAIN_DEPTID_KEY));
            processInstanceRecordParamDto.setParentProcessInstanceId(parentProcessInstanceId);
            processInstanceRecordParamDto.setFlowId(flowId);
            processInstanceRecordParamDto.setTenantId(tenantId);
            processInstanceRecordParamDto.setProcessInstanceId(processInstanceId);
            processInstanceRecordParamDto.setProcessInstanceBizKey(entity.getProcessInstanceBusinessKey());
            processInstanceRecordParamDto.setProcessInstanceBizCode(processInstanceBizCode);
            processInstanceRecordParamDto.setFormData(JsonUtil.toJSONString(variables));
            //判断是子流程启动
            if (StrUtil.isNotBlank(parentProcessInstanceId)) {
                String superExecutionId = execution.getParent().getSuperExecutionId();
                String parentExecutionId = ExecutionUtil.getParentExecutionId(superExecutionId);
                processInstanceRecordParamDto.setParentProcessNodeExecutionId(parentExecutionId);
            }else if(MapUtil.getBool(variables, IS_ASYNC_SUB_PROCESS,false)){
                //异步子流程
                processInstanceRecordParamDto.setParentProcessNodeExecutionId(MapUtil.getStr(variables,
                        PARENT_PROCESS_INSTANCE_NODE_EXECUTION_ID));
            }
            BizHttpUtil.processStartEvent(processInstanceRecordParamDto, tenantId);
        }
        {
            //判断前置事件
            if (flowSettingDto != null) {
                HttpSetting frontNotify = flowSettingDto.getFrontNotify();
                if (frontNotify != null && frontNotify.getEnable()) {

                    String result = HttpUtil.flowExtensionHttpRequest(frontNotify, variables, flowId,
                            processInstanceId, null, null, Dict.create().set(STARTER_USER, startUserId), tenantId, null,
                            null, FlowUtil.getBizDefineUniqueId(variables), parentProcessInstanceId);


                    if (StrUtil.isNotBlank(result)) {
                        Map<String, Object> resultMap = JsonUtil.parseObject(result, new JsonUtil.TypeReference<Map<String, Object>>() {
                        });
                        List<HttpSettingData> resultSetting = frontNotify.getResult();
                        for (HttpSettingData httpSettingData : resultSetting) {

                            BeanPath beanPath = new BeanPath(httpSettingData.getField());
                            Object o = beanPath.get(resultMap);



                            execution.setVariable(httpSettingData.getValue(),o);
                        }
                    }

                }
            }
        }

    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlowableEngineEventType.PROCESS_STARTED.toString());

    }
}
