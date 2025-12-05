package cc.flyflow.plugins.flowable.listeners;

import cc.flyflow.plugins.flowable.param.ParamDataStoreFactory;
import cc.flyflow.plugins.flowable.utils.FlowableUtils;
import cc.flyflow.inner.api.dto.node.GroupApproveNode;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.config.Listener;
import cc.flyflow.inner.api.utils.HttpUtil;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.flow.HttpSetting;
import cc.flyflow.outer.api.dto.flow.HttpSettingData;
import cc.flyflow.outer.api.exception.BusinessException;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.bean.BeanPath;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.engine.TaskService;
import org.flowable.task.service.delegate.DelegateTask;
import org.flowable.task.service.delegate.TaskListener;
import org.flowable.task.service.impl.persistence.entity.TaskEntityImpl;

import java.util.List;
import java.util.Map;

/**
 * 审批节点
 *
 * @author: xiaoge
 */
@Slf4j
public class GroupApprovalCreateListener implements TaskListener {
    @Override
    public void notify(DelegateTask delegateTask) {

        TaskService taskService = SpringUtil.getBean(TaskService.class);


        String assignee = delegateTask.getAssignee();
        String name = delegateTask.getName();
        log.info("审批人创建了 任务{}-执行人:{}", name, assignee);
        String processInstanceId = delegateTask.getProcessInstanceId();
        TaskEntityImpl taskEntity = (TaskEntityImpl) delegateTask;


        String tenantId = taskEntity.getTenantId();

        FlowElement flowNode = FlowableUtils.getFlowNode(processInstanceId, taskEntity.getTaskDefinitionKey());

        String mainNodeId = FlowableUtils.getNodeIdFromExtension(flowNode);

        //所在分组的索引
        String groupLocationIndex = FlowableUtils.getValueFromExtension(flowNode, FlyFlowConstant.VariableKey.GROUP_APPROVAL_USER_INDEX, null);

        String processDefinitionId = taskEntity.getProcessDefinitionId();
        //流程id
        String flowId = FlowableUtils.getFlowId(processDefinitionId, tenantId);

        //设置流程唯一id
        String taskId = taskEntity.getId();

        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, mainNodeId, tenantId);

        GroupApproveNode approveNode = (GroupApproveNode) node;

        //所有的变量
        Map<String, Object> variables = taskService.getVariables(taskId);

        //任务创建了
        Listener listener = approveNode.getListener();
        if (listener != null) {
            HttpSetting create = listener.getCreate();
            if (create != null) {
                Boolean enable = create.getEnable();
                if (enable) {
                    //任务通知第三方接口
                    Dict set = Dict.create()
                            .set("userId", assignee)
                            .set("nodeId", mainNodeId)
                            .set("groupLocationIndex", groupLocationIndex)
                            .set("taskId", taskId);

                    //节点唯一id
                    Object mainNodeUniqueIdObj = variables.get(FlyFlowConstant.VariableKey.MAIN_NODE_UNIQUE_ID);

                    String s = HttpUtil.flowExtensionHttpRequest(
                            new HttpUtil.ExtensionHttpRequestParams(create, variables, flowId, processInstanceId, null, set, tenantId, mainNodeId, null, null, null, Convert.toStr(mainNodeUniqueIdObj)));
                    if (CharSequenceUtil.isNotBlank(s)) {
                        R<Object> r = JsonUtil.parseObject(s, new JsonUtil.TypeReference<>(){});

                        assert r != null;
                        if (!r.isOk()) {
                            throw new BusinessException(r.getMsg());
                        }

                        List<HttpSettingData> resultSetting = create.getResult();
                        if (resultSetting != null) {
                            for (HttpSettingData httpSettingData : resultSetting) {
                                String value = httpSettingData.getValue();

                                BeanPath beanPath = new BeanPath(httpSettingData.getField());
                                Object o = beanPath.get(r.getData());
                                taskService.setVariable(taskId, value, o);

                            }
                        }

                    }
                }
            }
        }

    }
}
