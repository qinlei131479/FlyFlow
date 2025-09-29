package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.entity.ProcessInstanceFormValueChangeRecord;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.biz.utils.CoreHttpUtil;
import cc.flyflow.biz.utils.FormUtil;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.inner.api.utils.FlowUtil;
import cc.flyflow.inner.api.utils.UserUtil;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.*;
import cc.flyflow.outer.api.dto.flow.node.Node;
import cc.flyflow.outer.api.dto.flow.node.RootNode;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.lock.annotation.Lock4j;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/9/4 15:14
 */
@Component
public abstract class AbstractTaskBaseService {

    @Resource
    private IProcessInstanceFormValueChangeRecordService processInstanceFormValueChangeRecordService;
    @Resource
    private IProcessService processService;
    @Resource
    private IParamDataService paramDataService;
    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;


    /**
     * 检查节点是否正确
     *
     * @param nodeType
     * @return
     */
    protected abstract R checkNodeRight(int nodeType);

    /**
     * 发送请求
     *
     * @param taskParamDto
     * @return
     */
    protected abstract R sendRequest(TaskParamDto taskParamDto);

    /**
     * 记录操作日志
     *
     * @param taskParamDto
     * @param userId
     * @param processTenantId
     * @return
     */
    protected abstract R writeOperRecord(TaskParamDto taskParamDto, String userId, String processTenantId);

    /**
     * 完成任务
     *
     * @param taskParamDto
     * @return
     */
    @Lock4j(keys = {"#p0.processInstanceId"}, expire = 60000, acquireTimeout = 60000, name = "completeTask")
    @Transactional
    public R<Object> completeTask(TaskParamDto taskParamDto) {
        String userId = UserUtil.getCurrentUserId();
        taskParamDto.setUserId(String.valueOf(userId));
        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(userId, TenantUtil.get());
        taskParamDto.setUserName(userDto.getName());

        R<TaskResultDto> re = CoreHttpUtil.queryTask(taskParamDto.getTaskId(), userId, null);
        if (!re.isOk()) {
            return R.fail(re.getMsg());
        }
        TaskResultDto taskResultDto = re.getData();

        String nodeId = taskResultDto.getNodeId();
        String flowId = taskResultDto.getFlowId();
        Node node = paramDataService.getNode(flowId, nodeId, taskResultDto.getProcessTenantId()).getData();
        if (node != null) {
            Integer type = node.getType();
            R r = checkNodeRight(type);
            if (!r.isOk()) {
                return r;
            }
        }
        //判断是否是最新的详情 只针对审批通过的
//        {
//            String s = stringRedisTemplate.opsForValue().get(StrUtil.format(FlyFlowConstant.VariableKey.PROCESSINSTANCE_TASK_RANDOM_ID
//                    , taskResultDto.getProcessInstanceId()));
//            if(StrUtil.isNotBlank(s)&&!StrUtil.equals(s,taskParamDto.getRandomId())){
//                return R.fail("当前流程已变化，请刷新页面重新提交");
//            }
//        }
        Map<String, Object> paramMap = taskParamDto.getParamMap();

        //发起人提交任务  前置检查
        Process process = processService.getByFlowId(flowId, taskResultDto.getProcessTenantId());
        if (CollUtil.isNotEmpty(paramMap)) {
            //检查参数
            String formItems = process.getFormItems();
            List<FormItemVO> formItemVOS = JsonUtil.parseArray(formItems, FormItemVO.class);
            R checkValueResult = FormStrategyFactory.checkValue(formItemVOS, paramMap);
            if (!checkValueResult.isOk()) {
                return R.fail(checkValueResult.getMsg());
            }

        }

        {
            if (StrUtil.startWith(nodeId, FlyFlowConstant.VariableKey.START_NODE)) {

                FlowSettingDto flowSettingDto = process.getSettings();
                R r = FlowUtil.frontCheck(flowId, paramMap, flowSettingDto, taskResultDto.getProcessInstanceId(),
                        taskResultDto.getNodeId());
                if (!r.isOk()) {
                    return r;
                }
            }
        }

        //查询流程里的变量
        R<Map<String, Object>> variRe = CoreHttpUtil.queryCurrentTaskVariables(taskParamDto.getTaskId(), null);
        if (!variRe.isOk()) {
            return R.fail(variRe.getMsg());
        }

        R r = sendRequest(taskParamDto);
        if (CollUtil.isNotEmpty(paramMap)) {
            //审批通过的才判断变量是否修改了
            //查询当前流程关联的表单
            R r1 = diffVariables(taskResultDto.getProcessTenantId(), flowId, paramMap, taskResultDto.getProcessInstanceId(),
                    userId, variRe.getData());
            if (!r1.isOk()) {
                return r1;
            }

        }

        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }

        //保存最新的表单配置
        //保存表单数据
        if (CollUtil.isNotEmpty(taskParamDto.getFormList())) {

            String formItems = process.getFormItems();
            List<FormItemVO> formItemVOS = JsonUtil.parseArray(formItems, FormItemVO.class);
            RootNode rootNode = (RootNode) JsonUtil.parseObject(process.getProcess(), Node.class);


            //检查是否包含动态表单
            Boolean dynamic = FormUtil.containDynamicFormConfig(rootNode, formItemVOS);
            if (dynamic) {
                TenantUtil.setAndReverse(process.getTenantId(), () -> {
                    ParamDataDto paramDataDto = new ParamDataDto();
                    paramDataDto.setParamGroupKey(FlyFlowConstant.VariableKey.PROCESSINSTANCE_FORM);
                    paramDataDto.setParamKey(taskResultDto.getProcessInstanceId());
                    paramDataDto.setData(JsonUtil.toJSONString(taskParamDto.getFormList()));
                    paramDataDto.setTenantId(TenantUtil.get());
                    paramDataService.saveOrUpdateParamData(paramDataDto);
                });

            }
        }
        //完成任务了 判断如果没有发起人部门id 修改主部门id 主要是子流程的问题
        String mainDeptId = MapUtil.getStr(paramMap, FlyFlowConstant.VariableKey.START_USER_MAIN_DEPTID_KEY);
        if (StrUtil.isNotBlank(mainDeptId)) {
            TenantUtil.setAndReverse(process.getTenantId(), () -> {
                processInstanceRecordService.updateChain()
                        .eq(ProcessInstanceRecord::getProcessInstanceId, taskResultDto.getProcessInstanceId())
                        .set(ProcessInstanceRecord::getMainDeptId, mainDeptId)
                        .isNull(ProcessInstanceRecord::getMainDeptId)
                        .update();
            });

        }


        //记录操作日志
        writeOperRecord(taskParamDto, userId, taskResultDto.getProcessTenantId());


        return R.success();
    }


    /**
     * 此处是用来对比变量 并存储到数据库里
     *
     * @param taskId
     * @param flowId
     * @param paramMap
     * @param processInstanceId
     * @param userId
     * @return
     */
    private R diffVariables(String processTenantId, String flowId, Map<String, Object> paramMap, String processInstanceId,
                            String userId, Map<String, Object> variablesData) {
        //审批通过的才判断变量是否修改了
        //查询当前流程关联的表单
        Process process = processService.getByFlowId(flowId, processTenantId);
        String formItems = process.getFormItems();
        List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItems, FormItemVO.class);

        //对比变量是否一致
        //保存变化记录的变量集合
        for (FormItemVO formItemVO : formItemVOList) {
            Object newValue = paramMap.get(formItemVO.getId());
            Object oldValue = variablesData.get(formItemVO.getId());
            boolean sameValue = FormStrategyFactory.getStrategy(formItemVO.getType()).isSameValue(oldValue,
                    newValue
            );

            //一致的不管不处理
            if (sameValue) {
                continue;
            }
            //保存到流程中记录

            ProcessInstanceFormValueChangeRecord entity = new ProcessInstanceFormValueChangeRecord();
            entity.setFlowId(flowId);
            entity.setFormName(formItemVO.getName());
            entity.setFormId(formItemVO.getId());
            entity.setFormType(formItemVO.getType());
            entity.setProcessInstanceId(processInstanceId);
            entity.setUserId(userId);
            entity.setOldValue(JsonUtil.toJSONString(oldValue));
            entity.setNewValue(JsonUtil.toJSONString(newValue));
            entity.setTenantId(TenantUtil.get());
            entity.setProcessTenantId(processTenantId);


            processInstanceFormValueChangeRecordService.save(entity);
        }
        return R.success();
    }

}
