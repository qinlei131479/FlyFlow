package cc.flyflow.core.servicetask;

import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.dto.ProcessDto;
import cc.flyflow.common.dto.ProcessInstanceParamDto;
import cc.flyflow.common.dto.flow.FormMappingData;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.AsyncSubProcessNode;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.service.core.IFlowService;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.core.expression.ExpressionHandler;
import cc.flyflow.core.node.MultiInstanceHandler;
import cc.flyflow.core.param.ParamDataStoreFactory;
import cc.flyflow.core.utils.BizHttpUtil;
import cc.flyflow.core.utils.FlowableUtils;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.codec.Base64;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cc.flyflow.common.constants.FlyFlowConstant.VariableKey.*;

/**
 * 抄送任务处理器--java服务任务
 */
@Slf4j
public class AsyncSubProcessServiceTask implements JavaDelegate {
    @Override
    public void execute(DelegateExecution execution) {

        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;
        String nodeId = entity.getActivityId();
        String flowId = entity.getProcessDefinitionKey();
        String processInstanceId = entity.getProcessInstanceId();

        String tenantId = execution.getTenantId();
        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, tenantId);


        log.info("AsyncSubProcessServiceTask节点执行id：{}", execution.getId());

//发起人
        NodeUser startUser = FlowableUtils.getStartUser(execution);

        if (node != null) {

            AsyncSubProcessNode subProcessNode = (AsyncSubProcessNode) node;
            String subFlowId = subProcessNode.getSubFlowId();

            Map<String, Object> variables = execution.getVariables();


            ProcessDto process = BizHttpUtil.queryProcess(subFlowId, tenantId).getData();


            Map<String, Object> paramMap = new HashMap<>();


            NodeUser subStartUser = null;
            String starterMainDeptId = null;
            //处理发起人
            {
                if (subProcessNode.getStarterMode() == FlyFlowConstant.SubProcessStarterMode.MAIN) {
                    //同发起人
                    subStartUser = startUser;

                    starterMainDeptId = MapUtil.getStr(variables, START_USER_MAIN_DEPTID_KEY);
                }
                if (subProcessNode.getStarterMode() == FlyFlowConstant.SubProcessStarterMode.FORM) {
                    //来自表单
                    Object o = variables.get(subProcessNode.getStarterValue());

                    List<NodeUser> list = Convert.toList(NodeUser.class, o);
                    if (CollUtil.isNotEmpty(list)) {
                        subStartUser = list.get(0);

                        String deptId = subStartUser.getDeptId();
                        if (StrUtil.isNotBlank(deptId)) {
                            starterMainDeptId = deptId;
                        } else {
                            Map<String, Object> data = BizHttpUtil.queryUserInfo(subStartUser.getId(), tenantId).getData();
                            UserDto userDto = BeanUtil.toBean(data, UserDto.class, CopyOptions.create());
                            starterMainDeptId = userDto.getDeptIdList().get(0);
                        }
                    } else {
                        //没有表单 触发 空
                        Integer starterModeEmptyMode = subProcessNode.getStarterModeEmptyMode();
                        if (starterModeEmptyMode == FlyFlowConstant.SubProcessStarterEmptyMode.SAME_AS_MAIN_STARTER) {
                            //同主流程发起人
                            starterMainDeptId = Convert.toStr(execution.getVariable(START_USER_MAIN_DEPTID_KEY));

                            List variable = (List)execution.getVariable(STARTER_USER);
                            subStartUser = BeanUtil.toBean(variable.get(0), NodeUser.class, CopyOptions.create());
                        } else if (starterModeEmptyMode == FlyFlowConstant.SubProcessStarterEmptyMode.SAME_AS_SUB_ADMIN) {
                            //子流程管理员
                            NodeUser nodeUser = BizHttpUtil.queryProcessAdminNodeUser(subFlowId, execution.getTenantId()).getData();
                            String deptId = nodeUser.getDeptId();
                            if (StrUtil.isNotBlank(deptId)) {
                                starterMainDeptId = deptId;
                            } else {
                                Map<String, Object> data = BizHttpUtil.queryUserInfo(nodeUser.getId(), execution.getTenantId()).getData();

                                UserDto userDto = BeanUtil.toBean(data, UserDto.class, CopyOptions.create());
                                starterMainDeptId = userDto.getDeptIdList().get(0);
                            }

                            nodeUser.setType(NodeUserTypeEnum.USER.getValue());
                            subStartUser = nodeUser;

                        }
                        if (starterModeEmptyMode == FlyFlowConstant.SubProcessStarterEmptyMode.SAME_AS_MAIN_ADMIN) {
                            //主流程管理员
                            NodeUser nodeUser = BizHttpUtil.queryProcessAdminNodeUser(flowId, execution.getTenantId()).getData();
                            String deptId = nodeUser.getDeptId();
                            if (StrUtil.isNotBlank(deptId)) {
                                starterMainDeptId = deptId;
                            } else {
                                Map<String, Object> data = BizHttpUtil.queryUserInfo(nodeUser.getId(), execution.getTenantId()).getData();

                                UserDto userDto = BeanUtil.toBean(data, UserDto.class, CopyOptions.create());
                                starterMainDeptId = userDto.getDeptIdList().get(0);
                            }
                            nodeUser.setType(NodeUserTypeEnum.USER.getValue());
                            subStartUser = nodeUser;
                        }
                    }


                }

            }
            //是否自动跳过发起人节点
            {
                //子流程节点
                paramMap.put(IS_ASYNC_SUB_PROCESS, true);
                paramMap.put(PARENT_PROCESS_INSTANCE_ID, processInstanceId);
                paramMap.put(SUB_PROCESS_AUTO_SKIP_ROOT_NODE, subProcessNode.getAutoSkipRootNode());
                paramMap.put(PARENT_PROCESS_INSTANCE_NODE_EXECUTION_ID, execution.getId());
            }

//主子流程变量传递
            List<FormMappingData> pcFormList = subProcessNode.getPcFormList();

            if (CollUtil.isNotEmpty(pcFormList)) {
                for (FormMappingData formMappingData : pcFormList) {
                    ExpressionHandler expressionHandler = SpringUtil.getBean(ExpressionHandler.class);
                    Object o = expressionHandler.callActivityVariables(formMappingData.getField(), execution, 3, formMappingData.getChildren() == null ? "" :
                            Base64.encode(JsonUtil.toJSONString(formMappingData.getChildren())));

                    paramMap.put(formMappingData.getValue(), o);

                }
            }
            //多实例
            if (subProcessNode.getMultiple()) {

                Integer multipleMode = subProcessNode.getMultipleMode();
                if (FlyFlowConstant.SubProcessMultipleMode.FORM_MULTIPLE == multipleMode.intValue()) {
                    //多项表单
                    Object multipleModeValue = subProcessNode.getMultipleModeValue();

                    Object o = variables.get(multipleModeValue.toString());

                    List<?> list = Convert.toList(o);
                    for (Object object : list) {

                        Map<String, Object> map = JsonUtil.parseObject(JsonUtil.toJSONString(paramMap),
                                new JsonUtil.TypeReference<Map<String, Object>>() {
                                });

                        //主流程的多个变量传递到子流程的一个变量
                        if (StrUtil.isNotBlank(subProcessNode.getMultipleSubFormId())) {

                            map.put(subProcessNode.getMultipleSubFormId(), CollUtil.newArrayList(object));

                        }


                        //处理发起人
                        if (subProcessNode.getStarterMode() == FlyFlowConstant.SubProcessStarterMode.MULTIPLE_FORM_SINGLE) {
                            //多实例表单
                            NodeUser convert = Convert.convert(NodeUser.class, object);
                            start(map, process, subFlowId, convert, tenantId, convert.getDeptId());
                        } else {
                            start(map, process, subFlowId, subStartUser, tenantId, starterMainDeptId);
                        }

                    }


                }
                if (FlyFlowConstant.SubProcessMultipleMode.FIX == multipleMode.intValue()) {
                    //固定数量
                    Object multipleModeValue = subProcessNode.getMultipleModeValue();
                    Integer num = Convert.toInt(multipleModeValue);
                    for (int i = 0; i < num; i++) {
                        start(paramMap, process, subFlowId, subStartUser, tenantId, starterMainDeptId);
                    }
                }
                if (FlyFlowConstant.SubProcessMultipleMode.FORM_NUMBER == multipleMode.intValue()) {
                    //数字表单
                    Object multipleModeValue = subProcessNode.getMultipleModeValue();

                    Object o = variables.get(multipleModeValue.toString());

                    Integer num = Convert.toInt(o);
                    for (int i = 0; i < num; i++) {
                        start(paramMap, process, subFlowId, subStartUser, tenantId, starterMainDeptId);
                    }
                }
                if (FlyFlowConstant.SubProcessMultipleMode.ROLE == multipleMode.intValue()) {
                    //角色
                    MultiInstanceHandler bean = SpringUtil.getBean(MultiInstanceHandler.class);
                    List userIdList = bean.resolveCallActivity(execution, nodeId);
                    for (Object o : userIdList) {
                        NodeUser nodeUserOri = BeanUtil.toBean(o, NodeUser.class);
                        if (subProcessNode.getStarterMode() == FlyFlowConstant.SubProcessStarterMode.MULTIPLE_FORM_SINGLE) {
                            //多实例表单
                            NodeUser user = NodeUser.builder().id(nodeUserOri.getId()).type(NodeUserTypeEnum.USER.getValue()).build();

                            Map<String, Object> data = BizHttpUtil.queryUserInfo(user.getId(),tenantId).getData();

                            UserDto userDto = BeanUtil.toBean(data, UserDto.class, CopyOptions.create());
                            start(paramMap, process, subFlowId, user, tenantId,userDto.getDeptIdList().get(0));
                        }else{
                            start(paramMap, process, subFlowId, subStartUser, tenantId, starterMainDeptId);

                        }

                    }
                }
            } else {
                start(paramMap, process, subFlowId, subStartUser, tenantId, starterMainDeptId);
            }


        }


    }

    private void start(Map<String, Object> paramMap, ProcessDto process, String subFlowId, NodeUser startUser, String tenantId, String startMainDeptId) {


        paramMap.put(FlyFlowConstant.VariableKey.STARTER_USER, CollUtil.newArrayList(startUser));
        //存入额外参数
        {
            //流程定义的唯一id
            paramMap.put(PROCESS_DEFINE_UNIQUE_ID, process.getUniqueId());
            //流程组id
            paramMap.put(PROCESS_DEFINE_GROUP_ID, process.getGroupId());
            //发起人部门id
            paramMap.put(START_USER_MAIN_DEPTID_KEY, startMainDeptId);
        }

        IFlowService flowService = SpringUtil.getBean(IFlowService.class);

        ProcessInstanceParamDto processInstanceParamDto = new ProcessInstanceParamDto();
        processInstanceParamDto.setFlowId(subFlowId);
        processInstanceParamDto.setBizKey(process.getUniqueId());
        processInstanceParamDto.setParamMap(paramMap);
        processInstanceParamDto.setStartUserId(startUser.getId());


        processInstanceParamDto.setTenantId(tenantId);

        flowService.start(processInstanceParamDto);
    }
}
