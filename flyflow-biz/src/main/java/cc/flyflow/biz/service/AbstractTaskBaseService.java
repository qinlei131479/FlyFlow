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
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.RootNode;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.lock.annotation.Lock4j;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * @author xiaoge
 * @version 1.0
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
    protected abstract R<Object> checkNodeRight(int nodeType);

    /**
     * 发送请求
     *
     * @param taskParamDto
     * @return
     */
    protected abstract R<Object> sendRequest(TaskParamDto taskParamDto);

    /**
     * 记录操作日志
     *
     * @param taskParamDto
     * @param userId
     * @param processTenantId
     * @return
     */
    protected abstract R<Object> writeOperRecord(TaskParamDto taskParamDto, String userId, String processTenantId);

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

        String mainNodeId = taskResultDto.getMainNodeId();
        String flowId = taskResultDto.getFlowId();
        Node node = paramDataService.getNode(flowId, mainNodeId, taskResultDto.getProcessTenantId()).getData();
        Assert.notNull(node);

        Integer type = node.getType();
        R<Object> checkNodeRightR = checkNodeRight(type);
        if (!checkNodeRightR.isOk()) {
            return checkNodeRightR;
        }


        Map<String, Object> paramMap = taskParamDto.getParamMap();

        //发起人提交任务  前置检查
        Process process = processService.getByFlowId(flowId, taskResultDto.getProcessTenantId());
        if (CollUtil.isNotEmpty(paramMap)) {
            //检查参数
            List<FormItemVO> formItemVOS = process.getFormItems();
            R<Object> checkValueResult = FormStrategyFactory.checkValue(formItemVOS, paramMap);
            if (!checkValueResult.isOk()) {
                return R.fail(checkValueResult.getMsg());
            }

        }


        //发起流程 前置检查
        if (CharSequenceUtil.startWith(mainNodeId, FlyFlowConstant.VariableKey.START_NODE)) {

            FlowSettingDto flowSettingDto = process.getSettings();
            R<Object> r = FlowUtil.frontCheck(flowId, paramMap, flowSettingDto, taskResultDto.getProcessInstanceId(),
                    taskResultDto.getMainNodeId());
            if (!r.isOk()) {
                return r;
            }
        }


        //查询流程里的变量
        R<Map<String, Object>> variRe = CoreHttpUtil.queryCurrentTaskVariables(taskParamDto.getTaskId(), null);
        if (!variRe.isOk()) {
            return R.fail(variRe.getMsg());
        }

        //发起请求
        R<Object> r = sendRequest(taskParamDto);


        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }

        if (CollUtil.isNotEmpty(paramMap)) {
            //审批通过的才判断变量是否修改了
            //查询当前流程关联的表单
            R<Object> r1 = diffVariables(taskResultDto.getProcessTenantId(), flowId, paramMap, taskResultDto.getProcessInstanceId(),
                    userId, variRe.getData());
            if (!r1.isOk()) {
                return r1;
            }

        }

        //保存最新的表单配置
        //保存表单数据
        saveProcessInstanceDynamicFormData(taskParamDto, process, taskResultDto);
        //完成任务了 判断如果没有发起人部门id 修改主部门id 主要是子流程的问题
        editProcessInstanceMainDeptId(paramMap, process, taskResultDto);


        //记录操作日志
        writeOperRecord(taskParamDto, userId, taskResultDto.getProcessTenantId());


        return R.success();
    }

    private void saveProcessInstanceDynamicFormData(TaskParamDto taskParamDto, Process process, TaskResultDto taskResultDto) {
        if (CollUtil.isNotEmpty(taskParamDto.getFormList())) {

            List<FormItemVO> formItemVOList = process.getFormItems();
            RootNode rootNode = (RootNode) process.getContent();


            //检查是否包含动态表单
            boolean dynamic = FormUtil.containDynamicFormConfig(rootNode, formItemVOList);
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
    }

    private void editProcessInstanceMainDeptId(Map<String, Object> paramMap, Process process, TaskResultDto taskResultDto) {
        String mainDeptId = MapUtil.getStr(paramMap, FlyFlowConstant.VariableKey.START_USER_MAIN_DEPTID_KEY);
        if (CharSequenceUtil.isNotBlank(mainDeptId)) {
            TenantUtil.setAndReverse(process.getTenantId(), () ->
                    processInstanceRecordService.updateChain()
                            .eq(ProcessInstanceRecord::getProcessInstanceId, taskResultDto.getProcessInstanceId())
                            .set(ProcessInstanceRecord::getMainDeptId, mainDeptId)
                            .isNull(ProcessInstanceRecord::getMainDeptId)
                            .update()
            );

        }
    }


    /**
     * 此处是用来对比变量 并存储到数据库里
     *
     * @param flowId
     * @param paramMap
     * @param processInstanceId
     * @param userId
     * @return
     */
    private R<Object> diffVariables(String processTenantId, String flowId, Map<String, Object> paramMap, String processInstanceId,
                                    String userId, Map<String, Object> variablesData) {
        //审批通过的才判断变量是否修改了
        //查询当前流程关联的表单
        Process process = processService.getByFlowId(flowId, processTenantId);
        List<FormItemVO> formItemVOList = process.getFormItems();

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
