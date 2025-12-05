package cc.flyflow.plugins.flowable.utils;

import cc.flyflow.plugins.flowable.expression.condition.NodeExpressionStrategyFactory;
import cc.flyflow.plugins.flowable.flowable.ChinaWorkDayCycleBusinessCalendar;
import cc.flyflow.plugins.flowable.flowable.ChinaWorkDayDurationBusinessCalendar;
import cc.flyflow.plugins.flowable.listeners.*;
import cc.flyflow.plugins.flowable.listeners.*;
import cc.flyflow.plugins.flowable.param.IDataStoreHandler;
import cc.flyflow.plugins.flowable.param.ParamDataStoreFactory;
import cc.flyflow.plugins.flowable.servicetask.*;
import cc.flyflow.inner.api.convert.MatchConditionConvert;
import cc.flyflow.inner.api.dto.node.*;
import cc.flyflow.inner.api.dto.node.config.*;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.inner.api.utils.NodeUtil;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cc.flyflow.outer.api.dto.ProcessDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.outer.api.utils.TenantUtil;
import cc.flyflow.plugins.flowable.servicetask.*;
import cn.hutool.core.codec.Base64;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.*;
import org.flowable.bpmn.model.Process;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.MERGE_GATEWAY_FLAG;
import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.SUB_PROCESS_AUTO_SKIP_ROOT_NODE;
import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.SUB_PROCESS_PARENT_NODE_ID;

/**
 * 模型工具类 处理模型构建相关的
 *
 * @author: xiaoge
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ModelUtil {
    /**
     * 构建模型
     *
     * @param nodeDto  前端传输节点
     * @param tenantId
     * @return
     */
    public static BpmnModel buildBpmnModel(Node nodeDto, String processName, String flowId, String tenantId) {
        BpmnModel bpmnModel = new BpmnModel();
        bpmnModel.setTargetNamespace("flyflow");


        Process process = new Process();
        process.setId(flowId);
        process.setName(processName);

        //流程监听器
        ArrayList<EventListener> eventListeners = new ArrayList<>();

        {

            {
                //流程监听器
                EventListener eventListener = new EventListener();

                eventListener.setImplementationType("class");
                eventListener.setImplementation(AllEventListener.class.getCanonicalName());
                eventListeners.add(eventListener);
            }


        }
        process.setEventListeners(eventListeners);

        NodeUtil.addEndNode(nodeDto);


        //创建所有的节点
        buildAllNode(process, nodeDto, flowId, bpmnModel, tenantId);
        //创建所有的内部节点连接线
        buildAllNodeInnerSequence(process, nodeDto, flowId);
        //创建节点间连线
        buildAllNodeOuterSequence(process, nodeDto, null, tenantId);


        bpmnModel.addProcess(process);
        return bpmnModel;
    }


    /**
     * 先创建所有的节点
     *
     * @param process
     * @param nodeDto
     * @param flowId
     * @param bpmnModel
     * @param tenantId
     */
    public static void buildAllNode(Process process, Node nodeDto, String flowId, BpmnModel bpmnModel, String tenantId) {
        if (!NodeUtil.isNode(nodeDto)) {
            return;
        }


        List<FlowElement> flowElementList = buildNode(nodeDto, flowId, bpmnModel, tenantId);
        for (FlowElement flowElement : flowElementList) {
            if (process.getFlowElement(flowElement.getId()) == null) {
                process.addFlowElement(flowElement);
            }
        }

        //子节点
        Node children = nodeDto.getChildNode();

        if (NodeTypeEnum.getByValue(nodeDto.getType()).getBranch()) {

            GatewayNode gatewayNode = (GatewayNode) nodeDto;

            //条件分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                buildAllNode(process, branch.getChildNode(),
                        flowId, bpmnModel, tenantId);


            }
            if (NodeUtil.isNode(children)) {
                buildAllNode(process, children, flowId, bpmnModel, tenantId);
            }

        } else {

            if (NodeUtil.isNode(children)) {
                buildAllNode(process, children, flowId, bpmnModel, tenantId);
            }
        }


    }

    /**
     * 先创建所有的内部节点连接线
     *
     * @param process
     * @param nodeDto
     * @param flowId
     */
    public static void buildAllNodeInnerSequence(Process process, Node nodeDto, String flowId) {
        if (!NodeUtil.isNode(nodeDto)) {
            return;
        }

        //画内部线
        List<SequenceFlow> flowList = buildInnerSequenceFlow(nodeDto, flowId);
        for (SequenceFlow sequenceFlow : flowList) {
            process.addFlowElement(sequenceFlow);
        }

        //子节点
        Node children = nodeDto.getChildNode();
        if (NodeTypeEnum.getByValue(nodeDto.getType()).getBranch()) {
            GatewayNode gatewayNode = (GatewayNode) nodeDto;

            //条件分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            for (Node branch : branchs) {
                buildAllNodeInnerSequence(process, branch.getChildNode(),
                        flowId);


            }
            if (NodeUtil.isNode(children)) {
                buildAllNodeInnerSequence(process, children, flowId);
            }

        } else {

            if (NodeUtil.isNode(children)) {
                buildAllNodeInnerSequence(process, children, flowId);
            }
        }


    }


    /**
     * 递归创建节点间连线
     *
     * @param process  流程
     * @param nodeDto  节点对象
     * @param nextId
     * @param tenantId
     */
    public static void buildAllNodeOuterSequence(Process process, Node nodeDto, String nextId, String tenantId) {

        if (!NodeUtil.isNode(nodeDto)) {
            return;
        }

        //子节点
        Node children = nodeDto.getChildNode();
        if (NodeTypeEnum.getByValue(nodeDto.getType()).getBranch()) {
            GatewayNode gatewayNode = (GatewayNode) nodeDto;

            //条件分支
            List<Node> branchs = gatewayNode.getConditionNodes();
            int ord = 1;
            int size = branchs.size();
            for (Node branch : branchs) {

                EmptyNode emptyNode = (EmptyNode) branch;

                //保存分支数据
                IDataStoreHandler nodeDataStoreHandler = ParamDataStoreFactory.getInstance();
                nodeDataStoreHandler.saveNode(process.getId(), branch.getId(), tenantId, branch);


                buildAllNodeOuterSequence(process, branch.getChildNode(), nodeDto.getTailId(), tenantId);

                String expression = null;

                if (nodeDto.getType() == NodeTypeEnum.EXCLUSIVE_GATEWAY.getValue().intValue() || nodeDto.getType() == NodeTypeEnum.INCLUSIVE_GATEWAY.getValue().intValue()) {
                    if (ord == size) {
                        expression = NodeExpressionStrategyFactory.handleDefaultBranch(branchs, ord - 1);
                    } else if (nodeDto.getType() == NodeTypeEnum.EXCLUSIVE_GATEWAY.getValue().intValue() && ord > 1) {
                        expression = NodeExpressionStrategyFactory.handleDefaultBranch(branchs, ord - 1);
                    } else {
                        expression = NodeExpressionStrategyFactory.handle(SpringUtil.getBean(MatchConditionConvert.class).toFromEmptyNode(emptyNode));
                    }

                }


                //添加连线
                if (!NodeUtil.isNode(branch.getChildNode())) {
                    //当前分支 没有其他节点了  所有就是网关和网关后面节点直接连线

                    SequenceFlow sequenceFlow = buildSingleSequenceFlow(nodeDto.getId(), nodeDto.getTailId(),
                            expression,
                            CharSequenceUtil.format("{}->{}", nodeDto.getNodeName(), nodeDto.getNodeName()),
                            branch.getId(), ord - 1);
                    process.addFlowElement(sequenceFlow);
                } else {

                    SequenceFlow sequenceFlow = buildSingleSequenceFlow(nodeDto.getId(), branch.getChildNode().getHeadId(),
                            expression,
                            CharSequenceUtil.format("{}->{}", nodeDto.getNodeName(), branch.getChildNode().getNodeName()),
                            branch.getId(), ord - 1);
                    process.addFlowElement(sequenceFlow);
                }
                ord++;

            }
            //分支结尾的合并分支节点-》下一个节点
            if (children != null && CharSequenceUtil.isNotBlank(children.getHeadId()) && CharSequenceUtil.isNotBlank(nodeDto.getTailId())) {

                SequenceFlow sequenceFlow = buildSingleSequenceFlow(nodeDto.getTailId(), children.getHeadId(),
                        "",
                        CharSequenceUtil.format("{}->{}", nodeDto.getNodeName(), children.getNodeName()),
                        null, null);
                process.addFlowElement(sequenceFlow);

            } else if (CharSequenceUtil.isAllNotBlank(nodeDto.getTailId(), nextId)) {
                SequenceFlow sequenceFlow = buildSingleSequenceFlow(nodeDto.getTailId(), nextId,
                        "",
                        CharSequenceUtil.format("{}->{}", nodeDto.getNodeName(), nextId),
                        null, null);
                process.addFlowElement(sequenceFlow);
            }


            buildAllNodeOuterSequence(process, children, nextId, tenantId);


        } else {
            //添加连线
            if (NodeUtil.isNode(children)) {
                List<SequenceFlow> sequenceFlowList = buildSequenceFlow(children, nodeDto, "");
                for (SequenceFlow sequenceFlow : sequenceFlowList) {
                    process.addFlowElement(sequenceFlow);
                }
                buildAllNodeOuterSequence(process, children, nextId, tenantId);
            } else if (nodeDto.getType() != NodeTypeEnum.END.getValue().intValue()) {
                SequenceFlow seq = buildSingleSequenceFlow(nodeDto.getTailId(), nextId, "", CharSequenceUtil.format("{}->{}",
                        nodeDto.getNodeName(), nextId), null, null);

                process.addFlowElement(seq);

            }
        }

    }


    /**
     * 构建节点
     *
     * @param node      前端传输节点
     * @param flowId
     * @param bpmnModel
     * @param tenantId
     * @return
     */
    private static List<FlowElement> buildNode(Node node, String flowId, BpmnModel bpmnModel,
                                               String tenantId) {
        List<FlowElement> flowElementList = new ArrayList<>();
        if (!NodeUtil.isNode(node)) {
            return flowElementList;
        }

        //设置节点的连线头节点
        node.setHeadId(node.getId());
        //设置节点的连线尾节点
        node.setTailId(node.getId());
//        node.setNodeName(CharSequenceUtil.format("{}[{}]", node.getNodeName(), RandomUtil.randomNumbers(5)));

        //存储节点数据
        IDataStoreHandler nodeDataStoreHandler = ParamDataStoreFactory.getInstance();
        nodeDataStoreHandler.saveNode(flowId, node.getId(), tenantId, node);

        //开始
        if (node.getType() == NodeTypeEnum.ROOT.getValue().intValue()) {
            flowElementList.addAll(buildStartNode(node));
        }

        //结束
        if (node.getType() == NodeTypeEnum.END.getValue().intValue()) {
            flowElementList.add(buildEndNode(node, false));
        }

        //审批
        if (node.getType() == NodeTypeEnum.APPROVAL.getValue().intValue()) {


            flowElementList.addAll(buildApproveNode(node));
        }
        //分组审批
        if (node.getType() == NodeTypeEnum.GROUP_APPROVAL.getValue().intValue()) {


            flowElementList.addAll(buildGroupApproveNode(node));
        }
        //跨租户审批
        if (node.getType() == NodeTypeEnum.CROSS_TENANT_APPROVAL.getValue().intValue()) {


            flowElementList.addAll(buildCrossTenantApproveNode(node));
        }
        //办理
        if (node.getType() == NodeTypeEnum.HANDLE.getValue().intValue()) {


            flowElementList.addAll(buildHandleNode(node));
        }
        //跨租户办理
        if (node.getType() == NodeTypeEnum.CROSS_TENANT_HANDLE.getValue().intValue()) {


            flowElementList.addAll(buildCrossTenantHandleNode(node));
        }
        //投票
        if (node.getType() == NodeTypeEnum.VOTE.getValue().intValue()) {


            flowElementList.addAll(buildVoteNode(node));
        }

        //抢单
        if (node.getType() == NodeTypeEnum.CLAIM.getValue().intValue()) {


            flowElementList.addAll(buildClaimNode(node));
        }
        //签署合同
        if (node.getType() == NodeTypeEnum.SIGN_CONTRACT.getValue().intValue()) {


            flowElementList.addAll(buildSignContractNode(node));
        }

        //抄送
        if (node.getType() == NodeTypeEnum.CC.getValue().intValue()) {


            flowElementList.add(buildCCNode(node));
        }

        //异步子流程
        if (node.getType() == NodeTypeEnum.ASYNC_SUB_PROCESS.getValue().intValue()) {


            flowElementList.add(buildAsyncSubProcess(node));
        }
        //触发器
        if (node.getType() == NodeTypeEnum.TRIGGER.getValue().intValue()) {


            flowElementList.add(buildTriggerNode(node));
        }
        //空执行节点
        if (node.getType() == NodeTypeEnum.EMPTY_EXEC.getValue().intValue()) {
            flowElementList.add(buildEmptyExecNode(node));
        }
        //编辑数据
        if (node.getType() == NodeTypeEnum.EDIT_DATA.getValue().intValue()) {


            flowElementList.add(buildEditDataNode(node));
        }
        //删除数据
        if (node.getType() == NodeTypeEnum.DEL_DATA.getValue().intValue()) {


            flowElementList.add(buildDelDataNode(node));
        }
        //异步触发器
        if (node.getType() == NodeTypeEnum.ASYN_TRIGGER.getValue().intValue()) {


            flowElementList.addAll(buildAsyncTriggerNode(node, bpmnModel));
        }
        //路由
        if (node.getType() == NodeTypeEnum.ROUTE.getValue().intValue()) {


            flowElementList.addAll(buildRouteNode(node));
        }
        //延时器
        if (node.getType() == NodeTypeEnum.DELAY.getValue().intValue()) {


            flowElementList.add(buildDelayNode(node));
        }
        //子流程
        if (node.getType() == NodeTypeEnum.SUB_PROCESS.getValue().intValue()) {


            flowElementList.addAll(buildCallActivityNode(node, flowId));
        }
        //条件分支
        if (node.getType() == NodeTypeEnum.EXCLUSIVE_GATEWAY.getValue().intValue()) {

            flowElementList.addAll(buildInclusiveGatewayNode(node));
        }
        //并行分支
        if (node.getType() == NodeTypeEnum.PARALLEL_GATEWAY.getValue().intValue()) {

            flowElementList.addAll(buildParallelGatewayNode(node));
        }
        //包容分支
        if (node.getType() == NodeTypeEnum.INCLUSIVE_GATEWAY.getValue().intValue()) {

            flowElementList.addAll(buildInclusiveGatewayNode(node));
        }
        return flowElementList;
    }

    /**
     * 构建开始节点
     * 添加一个自动完成任务的用户任务节点
     *
     * @param node 前端传输节点
     * @return
     */
    private static List<FlowElement> buildStartNode(Node node) {

        node.setHeadId(CharSequenceUtil.format("{}_start", node.getId()));
        node.setTailId(CharSequenceUtil.format("{}_service_task_end", node.getId()));


        List<FlowElement> flowElementList = new ArrayList<>();


        StartEvent startEvent = new StartEvent();
        startEvent.setId(node.getHeadId());
        startEvent.setName(StrUtil.format("{}_开始", node.getNodeName()));

        startEvent.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId())
                )
        ));


        flowElementList.add(startEvent);

        {
            //建立审批--服务任务--结束的

            ServiceTask serviceTask = new ServiceTask();
            serviceTask.setId(node.getTailId());
            serviceTask.setName(CharSequenceUtil.format("{}_服务任务_结束", node.getNodeName()));
            serviceTask.setImplementationType("class");
            serviceTask.setImplementation(StartNodeServiceTask.class.getCanonicalName());
            serviceTask.setAsynchronous(false);


            serviceTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                    CollUtil.newArrayList(
                            FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                            FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_END_KEY, "true")
                    )
            ));


            flowElementList.add(serviceTask);
        }

        {
            //建立审批--服务任务--开始的

            ServiceTask serviceTask = new ServiceTask();
            serviceTask.setId(node.getId());
            serviceTask.setName(CharSequenceUtil.format("{}_服务任务_开始", node.getNodeName()));
            serviceTask.setImplementationType("class");
            serviceTask.setImplementation(EmptyServiceTask.class.getCanonicalName());
            serviceTask.setAsynchronous(false);


            serviceTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                    CollUtil.newArrayList(
                            FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                            FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_START_KEY, "true")
                    )
            ));


            flowElementList.add(serviceTask);
        }
        {
            //网关

            InclusiveGateway inclusiveGateway = new InclusiveGateway();
            inclusiveGateway.setId(StrUtil.format("{}_gateway", node.getId()));
            inclusiveGateway.setName(CharSequenceUtil.format("{}_网关", node.getNodeName()));
            inclusiveGateway.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                    CollUtil.newArrayList(
                            FlowableUtils.generateFlowNodeIdExtension(node.getId())

                    )
            ));

            flowElementList.add(inclusiveGateway);

            //合并网关
            InclusiveGateway gateway = new InclusiveGateway();
            gateway.setId(CharSequenceUtil.format("{}{}", node.getId(), MERGE_GATEWAY_FLAG));
            gateway.setName(CharSequenceUtil.format("{}_合并网关", node.getNodeName()));

            gateway.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                    CollUtil.newArrayList(
                            FlowableUtils.generateFlowNodeIdExtension(node.getId())

                    )
            ));
            flowElementList.add(gateway);

        }

        {


            FlowableListener createListener = new FlowableListener();
            createListener.setImplementation(StarterUserTaskCreateListener.class.getCanonicalName());
            createListener.setImplementationType("class");
            createListener.setEvent("create");


            UserTask userTask = buildUserTask(StrUtil.format(NodeTypeEnum.ROOT.getCoreNodeIdFormat(), node.getId()), node.getNodeName(), node.getId(), createListener);
//            String exp = CharSequenceUtil.format("expressionHandler.skipRootNode(execution)");

//            userTask.setSkipExpression(CharSequenceUtil.format("${{}}", exp));


            {
                //发起人用户任务 用来处理驳回


                //执行人处理

                String inputDataItem = "${multiInstanceHandler.resolveRootNodeAssignee(execution)}";


                //串行

                boolean isSequential = false;
                MultiInstanceLoopCharacteristics loopCharacteristics = new MultiInstanceLoopCharacteristics();
                loopCharacteristics.setSequential(isSequential);
                loopCharacteristics.setInputDataItem(inputDataItem);
                loopCharacteristics.setElementVariable(CharSequenceUtil.format("{}_assignee_temp", node.getId()));
                loopCharacteristics.setCompletionCondition("${multiInstanceHandler.completionConditionAtRoot(execution)}");
                userTask.setLoopCharacteristics(loopCharacteristics);
                String format = CharSequenceUtil.format("${{}_assignee_temp}", node.getId());
                userTask.setAssignee(format);
            }
            userTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                    CollUtil.newArrayList(
                            FlowableUtils.generateFlowNodeIdExtension(node.getId())

                    )
            ));

            flowElementList.add(userTask);

        }


        return flowElementList;
    }

    /**
     * 构建分组审批节点
     *
     * @param node
     * @return
     */
    private static List<FlowElement> buildGroupApproveNode(Node node) {

        GroupApproveNode groupApproveNode = (GroupApproveNode) node;

        List<FlowElement> flowElementList = new ArrayList<>();

        //并行网关节点 - 多个审批节点 -并行网关节点  -- 服务任务节点

        node.setTailId(CharSequenceUtil.format("{}_service_task_tail", node.getId()));


        //服务任务

        ServiceTask headServiceTask = new ServiceTask();
        headServiceTask.setId(node.getId());
        headServiceTask.setName(CharSequenceUtil.format("{}_服务任务_开始", node.getNodeName()));
        headServiceTask.setImplementationType("class");
        headServiceTask.setImplementation(EmptyServiceTask.class.getCanonicalName());
        headServiceTask.setAsynchronous(false);


        headServiceTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_START_KEY, "true")

                )
        ));
        flowElementList.add(headServiceTask);


        ParallelGateway inclusiveGateway = new ParallelGateway();
        inclusiveGateway.setId(CharSequenceUtil.format("{}_head_gateway", node.getId()));
        inclusiveGateway.setName(CharSequenceUtil.format("{}_并行网关", node.getNodeName()));
        inclusiveGateway.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId())
                )
        ));
        flowElementList.add(inclusiveGateway);
        //审批节点
        int uIdex = -1;
        for (SuperUserNode baseApproveConfig : groupApproveNode.getGroupUserList()) {

            uIdex++;

            //创建了任务执行监听器
            //先执行指派人 后创建
            //https://tkjohn.github.io/flowable-userguide/#eventDispatcher
            FlowableListener createListener = new FlowableListener();
            createListener.setImplementation(GroupApprovalCreateListener.class.getCanonicalName());
            createListener.setImplementationType("class");
            createListener.setEvent("create");


            UserTask userTask = buildUserTask(baseApproveConfig.getId(), StrUtil.format("{}_{}", node.getNodeName(), uIdex + 1), node.getId(), createListener);
            //设置过期时间
            ExpireSetting expireSetting = groupApproveNode.getExpireSetting();
            if (expireSetting != null && expireSetting.getEnable()) {
                Integer value = expireSetting.getValue();
                String valueUnit = expireSetting.getValueUnit();
                String iso8601BPMN = cc.flyflow.plugins.flowable.utils.DateUtil.buildISO8601BPMN(value, valueUnit);
                userTask.setDueDate(iso8601BPMN);
                if (valueUnit.equals("WD")) {
                    //工作日
                    userTask.setBusinessCalendarName(ChinaWorkDayDurationBusinessCalendar.NAME);
                }


                //定时器边界事件

                BoundaryEvent boundaryEvent = new BoundaryEvent();
                boundaryEvent.setId(CharSequenceUtil.format("id_boundary_{}_{}", node.getId(), uIdex));
                //不中断任务
                boundaryEvent.setCancelActivity(false);
                boundaryEvent.setAttachedToRef(userTask);
                TimerEventDefinition eventDefinition = new TimerEventDefinition();
                if (!expireSetting.getOnce()) {
                    //非一次--永远重复
                    eventDefinition.setCalendarName(ChinaWorkDayCycleBusinessCalendar.NAME);
                    eventDefinition.setTimeCycle(CharSequenceUtil.format("R{}/{}|{}", expireSetting.getAlertTimes(),
                            userTask.getDueDate(),
                            cc.flyflow.plugins.flowable.utils.DateUtil.buildISO8601BPMN(expireSetting.getAlertValue(),
                                    expireSetting.getAlertValueUnit())

                    ));

                } else {
                    eventDefinition.setTimeDuration(userTask.getDueDate());
                    if (valueUnit.equals("WD")) {
                        //工作日
                        eventDefinition.setCalendarName(ChinaWorkDayDurationBusinessCalendar.NAME);
                    }
                }
                boundaryEvent.addEventDefinition(eventDefinition);


                boundaryEvent.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                        CollUtil.newArrayList(
                                FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                                FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.GROUP_APPROVAL_CHILD_NODE_ID, baseApproveConfig.getId()),
                                FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.GROUP_APPROVAL_USER_INDEX, String.valueOf(uIdex))

                        )
                ));
                flowElementList.add(boundaryEvent);

            }
            userTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                    CollUtil.newArrayList(
                            FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                            FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_START_KEY, "false"),
                            FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.GROUP_APPROVAL_USER_INDEX, String.valueOf(uIdex))
                    )
            ));


            {


                //执行人处理

                String inputDataItem = StrUtil.format("${multiInstanceHandler.resolveGroupAssignee(execution,{})}", uIdex);


                //默认并行
                boolean isSequential = false;

                Integer multipleMode = baseApproveConfig.getMultipleMode();
                //多人
                if ((multipleMode == FlyFlowConstant.MULTIPLE_MODE_ALL_SAME)) {
                    //并行会签
                    isSequential = false;
                }
                if ((multipleMode == FlyFlowConstant.MULTIPLE_MODE_ALL_SORT)) {

                    //串行会签
                    isSequential = true;
                }
                if ((multipleMode == FlyFlowConstant.MULTIPLE_MODE_ONE)) {

                    //或签
                    isSequential = false;
                }

                MultiInstanceLoopCharacteristics loopCharacteristics = new MultiInstanceLoopCharacteristics();
                loopCharacteristics.setSequential(isSequential);

                loopCharacteristics.setInputDataItem(inputDataItem);
                loopCharacteristics.setElementVariable(CharSequenceUtil.format("{}_{}_assignee_temp", node.getId(), uIdex));

                loopCharacteristics.setCompletionCondition(StrUtil.format("${multiInstanceHandler.completionConditionOfGroupApproval(execution,{})}", uIdex));

                userTask.setLoopCharacteristics(loopCharacteristics);
                String format = CharSequenceUtil.format("${{}_{}_assignee_temp}", node.getId(), uIdex);
                userTask.setAssignee(format);

            }
            flowElementList.add(userTask);


            //跟着一个serviceTask
            ServiceTask tailServiceTask = new ServiceTask();
            tailServiceTask.setId(StrUtil.format("{}_service_task", baseApproveConfig.getId()));
            tailServiceTask.setName(CharSequenceUtil.format("{}_子服务任务_{}", node.getNodeName(), uIdex + 1));
            tailServiceTask.setImplementationType("class");
            tailServiceTask.setImplementation(GroupApproveUserTaskServiceTask.class.getCanonicalName());
            tailServiceTask.setAsynchronous(false);


            tailServiceTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                    CollUtil.newArrayList(
                            FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                            FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.GROUP_APPROVAL_CHILD_NODE_ID, baseApproveConfig.getId()),
                            FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.GROUP_APPROVAL_USER_INDEX, String.valueOf(uIdex))

                    )
            ));
            flowElementList.add(tailServiceTask);
        }


        //合并网关
        ParallelGateway parallelGateway = new ParallelGateway();
        parallelGateway.setId(CharSequenceUtil.format("{}{}", node.getId(), MERGE_GATEWAY_FLAG));
        parallelGateway.setName(CharSequenceUtil.format("{}_合并网关", node.getNodeName()));
        parallelGateway.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_END_KEY, "false")
                )
        ));
        flowElementList.add(parallelGateway);

        //服务任务

        ServiceTask tailServiceTask = new ServiceTask();
        tailServiceTask.setId(node.getTailId());
        tailServiceTask.setName(CharSequenceUtil.format("{}_服务任务_结束", node.getNodeName()));
        tailServiceTask.setImplementationType("class");
        tailServiceTask.setImplementation(GroupApproveServiceTask.class.getCanonicalName());
        tailServiceTask.setAsynchronous(false);


        tailServiceTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_END_KEY, "true")
                )
        ));
        flowElementList.add(tailServiceTask);
        return flowElementList;
    }


    /**
     * 构建审批节点
     *
     * @param node
     * @return
     */
    private static List<FlowElement> buildApproveNode(Node node) {

        ApproveNode approveNode = (ApproveNode) node;

        List<FlowElement> flowElementList = new ArrayList<>();


        node.setTailId(CharSequenceUtil.format("approve_service_task_{}", node.getId()));


        //创建了任务执行监听器
        //先执行指派人 后创建
        //https://tkjohn.github.io/flowable-userguide/#eventDispatcher
        FlowableListener createListener = new FlowableListener();
        createListener.setImplementation(ApprovalCreateListener.class.getCanonicalName());
        createListener.setImplementationType("class");
        createListener.setEvent("create");


        UserTask userTask = buildUserTask(node, node.getId(), createListener);
        //设置过期时间
        ExpireSetting expireSetting = approveNode.getExpireSetting();
        if (expireSetting != null && expireSetting.getEnable()) {
            Integer value = expireSetting.getValue();
            String valueUnit = expireSetting.getValueUnit();
            String iso8601BPMN = cc.flyflow.plugins.flowable.utils.DateUtil.buildISO8601BPMN(value, valueUnit);
            userTask.setDueDate(iso8601BPMN);
            if (valueUnit.equals("WD")) {
                //工作日
                userTask.setBusinessCalendarName(ChinaWorkDayDurationBusinessCalendar.NAME);
            }


            //定时器边界事件

            BoundaryEvent boundaryEvent = new BoundaryEvent();
            boundaryEvent.setId(CharSequenceUtil.format("id_boundary_{}", node.getId()));
            //不中断任务
            boundaryEvent.setCancelActivity(false);
            boundaryEvent.setAttachedToRef(userTask);
            TimerEventDefinition eventDefinition = new TimerEventDefinition();
            if (!expireSetting.getOnce()) {
                //非一次--永远重复
                eventDefinition.setCalendarName(ChinaWorkDayCycleBusinessCalendar.NAME);
                eventDefinition.setTimeCycle(CharSequenceUtil.format("R{}/{}|{}", expireSetting.getAlertTimes(),
                        userTask.getDueDate(),
                        cc.flyflow.plugins.flowable.utils.DateUtil.buildISO8601BPMN(expireSetting.getAlertValue(),
                                expireSetting.getAlertValueUnit())

                ));

            } else {
                eventDefinition.setTimeDuration(userTask.getDueDate());
                if (valueUnit.equals("WD")) {
                    //工作日
                    eventDefinition.setCalendarName(ChinaWorkDayDurationBusinessCalendar.NAME);
                }
            }
            boundaryEvent.addEventDefinition(eventDefinition);


            boundaryEvent.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                            CollUtil.newArrayList(
                                    FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                                    FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.GROUP_APPROVAL_CHILD_NODE_ID, node.getId()))

                    )
            );
            flowElementList.add(boundaryEvent);

        }
        userTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_START_KEY, "true")
                )
        ));


        ServiceTask serviceTask = new ServiceTask();
        serviceTask.setId(CharSequenceUtil.format("approve_service_task_{}", node.getId()));
        serviceTask.setName(CharSequenceUtil.format("{}_服务任务", node.getNodeName()));
        serviceTask.setImplementationType("class");
        serviceTask.setImplementation(ApproveServiceTask.class.getCanonicalName());
        serviceTask.setAsynchronous(false);


        serviceTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_END_KEY, "true")
                )
        ));

        flowElementList.add(serviceTask);


        {


            //执行人处理

            String inputDataItem = "${multiInstanceHandler.resolveAssignee(execution)}";


            //默认并行
            boolean isSequential = false;

            Integer multipleMode = approveNode.getMultipleMode();
            //多人
            if ((multipleMode == FlyFlowConstant.MULTIPLE_MODE_ALL_SAME)) {
                //并行会签
                isSequential = false;
            }
            if ((multipleMode == FlyFlowConstant.MULTIPLE_MODE_ALL_SORT)) {

                //串行会签
                isSequential = true;
            }
            if ((multipleMode == FlyFlowConstant.MULTIPLE_MODE_ONE)) {

                //或签
                isSequential = false;
            }

            MultiInstanceLoopCharacteristics loopCharacteristics = new MultiInstanceLoopCharacteristics();
            loopCharacteristics.setSequential(isSequential);

            loopCharacteristics.setInputDataItem(inputDataItem);
            loopCharacteristics.setElementVariable(CharSequenceUtil.format("{}_assignee_temp", node.getId()));

            loopCharacteristics.setCompletionCondition("${multiInstanceHandler.completionCondition(execution)}");

            userTask.setLoopCharacteristics(loopCharacteristics);
            String format = CharSequenceUtil.format("${{}_assignee_temp}", node.getId());
            userTask.setAssignee(format);

        }
        flowElementList.add(userTask);

        return flowElementList;
    }

    /**
     * 构建跨租户审批节点
     *
     * @param node
     * @return
     */
    private static List<FlowElement> buildCrossTenantApproveNode(Node node) {

        CrossTenantApproveNode crossTenantApproveNode = (CrossTenantApproveNode) node;

        List<FlowElement> flowElementList = new ArrayList<>();


        node.setTailId(CharSequenceUtil.format("cross_tenant_approve_service_task_{}", node.getId()));


        //创建了任务执行监听器
        //先执行指派人 后创建
        //https://tkjohn.github.io/flowable-userguide/#eventDispatcher
        FlowableListener createListener = new FlowableListener();
        createListener.setImplementation(CrossTenantApprovalCreateListener.class.getCanonicalName());
        createListener.setImplementationType("class");
        createListener.setEvent("create");


        UserTask userTask = buildUserTask(node, node.getId(), createListener);
        //设置过期时间
        ExpireSetting expireSetting = crossTenantApproveNode.getExpireSetting();
        if (expireSetting != null && expireSetting.getEnable()) {
            Integer value = expireSetting.getValue();
            String valueUnit = expireSetting.getValueUnit();
            String iso8601BPMN = cc.flyflow.plugins.flowable.utils.DateUtil.buildISO8601BPMN(value, valueUnit);
            userTask.setDueDate(iso8601BPMN);
            if (valueUnit.equals("WD")) {
                //工作日
                userTask.setBusinessCalendarName(ChinaWorkDayDurationBusinessCalendar.NAME);
            }


            //定时器边界事件

            BoundaryEvent boundaryEvent = new BoundaryEvent();
            boundaryEvent.setId(CharSequenceUtil.format("id_boundary_{}", node.getId()));
            //不中断任务
            boundaryEvent.setCancelActivity(false);
            boundaryEvent.setAttachedToRef(userTask);
            TimerEventDefinition eventDefinition = new TimerEventDefinition();
            if (!expireSetting.getOnce()) {
                //非一次--永远重复
                eventDefinition.setCalendarName(ChinaWorkDayCycleBusinessCalendar.NAME);
                eventDefinition.setTimeCycle(CharSequenceUtil.format("R{}/{}|{}", expireSetting.getAlertTimes(),
                        userTask.getDueDate(),
                        cc.flyflow.plugins.flowable.utils.DateUtil.buildISO8601BPMN(expireSetting.getAlertValue(),
                                expireSetting.getAlertValueUnit())

                ));

            } else {
                eventDefinition.setTimeDuration(userTask.getDueDate());
                if (valueUnit.equals("WD")) {
                    //工作日
                    eventDefinition.setCalendarName(ChinaWorkDayDurationBusinessCalendar.NAME);
                }
            }
            boundaryEvent.addEventDefinition(eventDefinition);


            boundaryEvent.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                            CollUtil.newArrayList(
                                    FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                                    FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.GROUP_APPROVAL_CHILD_NODE_ID, node.getId()))

                    )
            );
            flowElementList.add(boundaryEvent);

        }
        userTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_START_KEY, "true")
                )
        ));


        ServiceTask serviceTask = new ServiceTask();
        serviceTask.setId(CharSequenceUtil.format("cross_tenant_approve_service_task_{}", node.getId()));
        serviceTask.setName(CharSequenceUtil.format("{}_服务任务", node.getNodeName()));
        serviceTask.setImplementationType("class");
        serviceTask.setImplementation(ApproveServiceTask.class.getCanonicalName());
        serviceTask.setAsynchronous(false);


        serviceTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_END_KEY, "true"),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.CROSS_TENANT_ID, crossTenantApproveNode.getTargetTenantId())
                )
        ));

        flowElementList.add(serviceTask);


        {


            //执行人处理

            String inputDataItem = CharSequenceUtil.format("${multiInstanceHandler.resolveCrossTenantAssignee(\"{}\",execution)}", crossTenantApproveNode.getTargetTenantId());


            //默认并行
            boolean isSequential = false;

            Integer multipleMode = crossTenantApproveNode.getMultipleMode();
            //多人
            if ((multipleMode == FlyFlowConstant.MULTIPLE_MODE_ALL_SAME)) {
                //并行会签
                isSequential = false;
            }
            if ((multipleMode == FlyFlowConstant.MULTIPLE_MODE_ALL_SORT)) {

                //串行会签
                isSequential = true;
            }
            if ((multipleMode == FlyFlowConstant.MULTIPLE_MODE_ONE)) {

                //或签
                isSequential = false;
            }

            MultiInstanceLoopCharacteristics loopCharacteristics = new MultiInstanceLoopCharacteristics();
            loopCharacteristics.setSequential(isSequential);

            loopCharacteristics.setInputDataItem(inputDataItem);
            loopCharacteristics.setElementVariable(CharSequenceUtil.format("{}_assignee_temp", node.getId()));

            loopCharacteristics.setCompletionCondition("${multiInstanceHandler.completionCondition(execution)}");

            userTask.setLoopCharacteristics(loopCharacteristics);
            String format = CharSequenceUtil.format("${{}_assignee_temp}", node.getId());
            userTask.setAssignee(format);

        }
        flowElementList.add(userTask);

        return flowElementList;
    }

    /**
     * 办理节点
     *
     * @param node
     * @return
     */
    private static List<FlowElement> buildHandleNode(Node node) {

        HandleNode handleNode = (HandleNode) node;

        List<FlowElement> flowElementList = new ArrayList<>();


        node.setTailId(CharSequenceUtil.format("handle_service_task_{}", node.getId()));


        //创建了任务执行监听器
        //先执行指派人 后创建
        //https://tkjohn.github.io/flowable-userguide/#eventDispatcher
        FlowableListener createListener = new FlowableListener();
        createListener.setImplementation(HandleCreateListener.class.getCanonicalName());
        createListener.setImplementationType("class");
        createListener.setEvent("create");


        UserTask userTask = buildUserTask(node, node.getId(), createListener);


        userTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_START_KEY, "true")
                )
        ));


        ServiceTask serviceTask = new ServiceTask();
        serviceTask.setId(CharSequenceUtil.format("handle_service_task_{}", node.getId()));
        serviceTask.setName(CharSequenceUtil.format("{}_服务任务", node.getNodeName()));
        serviceTask.setImplementationType("class");
        serviceTask.setImplementation(HandleServiceTask.class.getCanonicalName());
        serviceTask.setAsynchronous(false);


        serviceTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_END_KEY, "true")
                )
        ));

        flowElementList.add(serviceTask);


        {


            //执行人处理

            String inputDataItem = "${multiInstanceHandler.resolveHandleAssignee(execution)}";


            //默认并行
            boolean isSequential = false;

            Integer multipleMode = handleNode.getMultipleMode();

            if ((multipleMode == FlyFlowConstant.MULTIPLE_MODE_ALL_SORT)) {

                //串行会签
                isSequential = true;
            }


            MultiInstanceLoopCharacteristics loopCharacteristics = new MultiInstanceLoopCharacteristics();
            loopCharacteristics.setSequential(isSequential);

            loopCharacteristics.setInputDataItem(inputDataItem);
            loopCharacteristics.setElementVariable(CharSequenceUtil.format("{}_assignee_temp", node.getId()));

            loopCharacteristics.setCompletionCondition("${multiInstanceHandler.completionConditionOfHandle(execution)" +
                    "}");

            userTask.setLoopCharacteristics(loopCharacteristics);
            String format = CharSequenceUtil.format("${{}_assignee_temp}", node.getId());
            userTask.setAssignee(format);

        }
        flowElementList.add(userTask);

        return flowElementList;
    }

    /**
     * 跨租户办理节点
     *
     * @param node
     * @return
     */
    private static List<FlowElement> buildCrossTenantHandleNode(Node node) {

        CrossTenantHandleNode handleNode = (CrossTenantHandleNode) node;

        List<FlowElement> flowElementList = new ArrayList<>();


        node.setTailId(CharSequenceUtil.format("cross_tenant_handle_service_task_{}", node.getId()));


        //创建了任务执行监听器
        //先执行指派人 后创建
        //https://tkjohn.github.io/flowable-userguide/#eventDispatcher
        FlowableListener createListener = new FlowableListener();
        createListener.setImplementation(CrossTenantHandleCreateListener.class.getCanonicalName());
        createListener.setImplementationType("class");
        createListener.setEvent("create");


        UserTask userTask = buildUserTask(node, node.getId(), createListener);


        userTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_START_KEY, "true")
                )
        ));


        ServiceTask serviceTask = new ServiceTask();
        serviceTask.setId(CharSequenceUtil.format("cross_tenant_handle_service_task_{}", node.getId()));
        serviceTask.setName(CharSequenceUtil.format("{}_服务任务", node.getNodeName()));
        serviceTask.setImplementationType("class");
        serviceTask.setImplementation(HandleServiceTask.class.getCanonicalName());
        serviceTask.setAsynchronous(false);


        serviceTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_END_KEY, "true"),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.CROSS_TENANT_ID, handleNode.getTargetTenantId())
                )
        ));

        flowElementList.add(serviceTask);


        {


            //执行人处理

            String inputDataItem = CharSequenceUtil.format("${multiInstanceHandler.resolveCrossTenantHandleAssignee(\"{}\",execution)}", handleNode.getTargetTenantId());


            //默认并行
            boolean isSequential = false;

            Integer multipleMode = handleNode.getMultipleMode();
            //多人
            if ((multipleMode == FlyFlowConstant.MULTIPLE_MODE_ALL_SAME)) {
                //并行会签
                isSequential = false;
            }
            if ((multipleMode == FlyFlowConstant.MULTIPLE_MODE_ALL_SORT)) {

                //串行会签
                isSequential = true;
            }
            if ((multipleMode == FlyFlowConstant.MULTIPLE_MODE_ONE)) {

                //或签
                isSequential = false;
            }

            MultiInstanceLoopCharacteristics loopCharacteristics = new MultiInstanceLoopCharacteristics();
            loopCharacteristics.setSequential(isSequential);

            loopCharacteristics.setInputDataItem(inputDataItem);
            loopCharacteristics.setElementVariable(CharSequenceUtil.format("{}_assignee_temp", node.getId()));

            loopCharacteristics.setCompletionCondition("${multiInstanceHandler.completionConditionOfHandle(execution)" +
                    "}");

            userTask.setLoopCharacteristics(loopCharacteristics);
            String format = CharSequenceUtil.format("${{}_assignee_temp}", node.getId());
            userTask.setAssignee(format);

        }
        flowElementList.add(userTask);

        return flowElementList;
    }

    /**
     * 投票
     *
     * @param node
     * @return
     */
    private static List<FlowElement> buildVoteNode(Node node) {

        VoteNode voteNode = (VoteNode) node;

        List<FlowElement> flowElementList = new ArrayList<>();


        node.setTailId(CharSequenceUtil.format("vote_service_task_{}", node.getId()));


        //创建了任务执行监听器
        //先执行指派人 后创建
        //https://tkjohn.github.io/flowable-userguide/#eventDispatcher
        FlowableListener createListener = new FlowableListener();
        createListener.setImplementation(VoteCreateListener.class.getCanonicalName());
        createListener.setImplementationType("class");
        createListener.setEvent("create");


        UserTask userTask = buildUserTask(node, node.getId(), createListener);


        userTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_START_KEY, "true")
                )
        ));


        ServiceTask serviceTask = new ServiceTask();
        serviceTask.setId(CharSequenceUtil.format("vote_service_task_{}", node.getId()));
        serviceTask.setName(CharSequenceUtil.format("{}_服务任务", node.getNodeName()));
        serviceTask.setImplementationType("class");
        serviceTask.setImplementation(VoteServiceTask.class.getCanonicalName());
        serviceTask.setAsynchronous(false);


        serviceTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_END_KEY, "true")
                )
        ));

        flowElementList.add(serviceTask);


        {


            //执行人处理

            String inputDataItem = "${multiInstanceHandler.resolveVoteAssignee(execution)}";


            //默认并行
            boolean isSequential = false;

            //只有会签
            Integer multipleMode = FlyFlowConstant.MULTIPLE_MODE_ALL_SAME;


            MultiInstanceLoopCharacteristics loopCharacteristics = new MultiInstanceLoopCharacteristics();
            loopCharacteristics.setSequential(isSequential);

            loopCharacteristics.setInputDataItem(inputDataItem);
            loopCharacteristics.setElementVariable(CharSequenceUtil.format("{}_assignee_temp", node.getId()));

            loopCharacteristics.setCompletionCondition("${multiInstanceHandler.completionConditionOfVote(execution)" +
                    "}");

            userTask.setLoopCharacteristics(loopCharacteristics);
            String format = CharSequenceUtil.format("${{}_assignee_temp}", node.getId());
            userTask.setAssignee(format);

        }
        flowElementList.add(userTask);

        return flowElementList;
    }

    /**
     * 抢单节点
     *
     * @param node
     * @return
     */
    private static List<FlowElement> buildClaimNode(Node node) {


        List<FlowElement> flowElementList = new ArrayList<>();


        node.setTailId(CharSequenceUtil.format("claim_service_task_{}", node.getId()));


        UserTask userTask = buildUserTask(node, node.getId());
        userTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_START_KEY, "true")
                )
        ));


        {
            //发起人用户任务 用来处理驳回


            //执行人处理

            String inputDataItem = "${multiInstanceHandler.resolveClaimAssignee(execution)}";


            //串行

            boolean isSequential = false;
            MultiInstanceLoopCharacteristics loopCharacteristics = new MultiInstanceLoopCharacteristics();
            loopCharacteristics.setSequential(isSequential);
            loopCharacteristics.setInputDataItem(inputDataItem);
            loopCharacteristics.setElementVariable(CharSequenceUtil.format("{}_assignee_temp", node.getId()));
            loopCharacteristics.setCompletionCondition("${multiInstanceHandler.completionCondition(execution)}");
            userTask.setLoopCharacteristics(loopCharacteristics);
            String format = CharSequenceUtil.format("${{}_assignee_temp}", node.getId());
            userTask.setAssignee(format);
        }

        flowElementList.add(userTask);


        ServiceTask serviceTask = new ServiceTask();
        serviceTask.setId(CharSequenceUtil.format("claim_service_task_{}", node.getId()));
        serviceTask.setName(CharSequenceUtil.format("{}_服务任务", node.getNodeName()));
        serviceTask.setImplementationType("class");
        serviceTask.setImplementation(ClaimServiceTask.class.getCanonicalName());
        serviceTask.setAsynchronous(false);
        serviceTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_END_KEY, "true")
                )
        ));


        flowElementList.add(serviceTask);

        return flowElementList;
    }


    /**
     * 构建签署合同节点
     *
     * @param node
     * @return
     */
    private static List<FlowElement> buildSignContractNode(Node node) {

        SignContractNode signContractNode = (SignContractNode) node;


        List<FlowElement> flowElementList = new ArrayList<>();


        node.setTailId(CharSequenceUtil.format("sign_contract_service_task_{}", node.getId()));


        //创建了任务执行监听器
        //先执行指派人 后创建
        //https://tkjohn.github.io/flowable-userguide/#eventDispatcher
        FlowableListener createListener = new FlowableListener();
        createListener.setImplementation(SignContractCreateListener.class.getCanonicalName());
        createListener.setImplementationType("class");
        createListener.setEvent("create");


        UserTask userTask = buildUserTask(node, node.getId(), createListener);
        userTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_START_KEY, "true")
                )
        ));

        flowElementList.add(userTask);


        ServiceTask serviceTask = new ServiceTask();
        serviceTask.setId(CharSequenceUtil.format("sign_contract_service_task_{}", node.getId()));
        serviceTask.setName(CharSequenceUtil.format("{}_服务任务", node.getNodeName()));
        serviceTask.setImplementationType("class");
        serviceTask.setImplementation(SignContractServiceTask.class.getCanonicalName());
        serviceTask.setAsynchronous(false);

        serviceTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_END_KEY, "true")
                )
        ));

        flowElementList.add(serviceTask);


        {


            //执行人处理

            String inputDataItem = "${multiInstanceHandler.resolveSignContractAssignee(execution)}";


            //默认并行
            boolean isSequential = true;


            MultiInstanceLoopCharacteristics loopCharacteristics = new MultiInstanceLoopCharacteristics();
            loopCharacteristics.setSequential(isSequential);
            loopCharacteristics.setInputDataItem(inputDataItem);
            loopCharacteristics.setElementVariable(CharSequenceUtil.format("{}_assignee_temp", node.getId()));

            loopCharacteristics.setCompletionCondition("${multiInstanceHandler.completionConditionAtSignContract(execution)}");

            userTask.setLoopCharacteristics(loopCharacteristics);
            String format = CharSequenceUtil.format("${{}_assignee_temp}", node.getId());
            userTask.setAssignee(format);

        }
        return flowElementList;
    }


    /**
     * 构建审批节点
     *
     * @param node
     * @return
     */
    private static IntermediateCatchEvent buildDelayNode(Node node) {

        DelayNode delayNode = (DelayNode) node;

        TimerEventDefinition timerEventDefinition = new TimerEventDefinition();

        if (delayNode.getMode()) {
            String iso8601BPMN = cc.flyflow.plugins.flowable.utils.DateUtil.buildISO8601BPMN(Convert.toInt(delayNode.getValue()),
                    delayNode.getDelayUnit());
            timerEventDefinition.setTimeDuration(iso8601BPMN);
            if (delayNode.getDelayUnit().equals("WD")) {
                //工作日
                timerEventDefinition.setCalendarName(ChinaWorkDayDurationBusinessCalendar.NAME);
            }
        } else if (delayNode.getFixTimeFlag() == FlyFlowConstant.DelayNodeFixTimeFlag.INPUT) {
            DateTime dateTime = DateUtil.parseDateTime(delayNode.getValue().toString());
            timerEventDefinition.setTimeDate(DateUtil.format(dateTime, DateTimeFormatter.ISO_LOCAL_DATE_TIME));

        } else {
            //来自表单

            timerEventDefinition.setTimeDate(CharSequenceUtil.format("${expressionHandler.handleDelayNodeFixTimeFromForm(execution," +
                            "\"{}\")}",
                    delayNode.getFixTimeFormId()));
        }

        IntermediateCatchEvent catchEvent = new IntermediateCatchEvent();
        catchEvent.setId(delayNode.getId());
        catchEvent.setName(delayNode.getNodeName());
        catchEvent.addEventDefinition(timerEventDefinition);


        catchEvent.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_END_KEY, "true"),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_START_KEY, "true")
                )
        ));
        return catchEvent;
    }

    /**
     * 创建用户任务
     *
     * @param node      前端传输节点
     * @param oriNodeId
     * @return
     */
    private static UserTask buildUserTask(Node node, String oriNodeId, FlowableListener... flowableListeners) {
        return buildUserTask(node.getId(), node.getNodeName(), oriNodeId, flowableListeners);

    }

    private static UserTask buildUserTask(String taskId, String taskname, String oriNodeId, FlowableListener... flowableListeners) {
        UserTask userTask = new UserTask();
        userTask.setId(taskId);
        userTask.setName(taskname);

        if (flowableListeners != null) {
            List<FlowableListener> taskListeners = new ArrayList<>();

            for (FlowableListener flowableListener : flowableListeners) {
                taskListeners.add(flowableListener);

            }
            userTask.setTaskListeners(taskListeners);
        }

        if (CharSequenceUtil.isNotBlank(oriNodeId)) {


            userTask.setExtensionElements(FlowableUtils.generateFlowNodeIdExtensionMap(oriNodeId));

        }

        return userTask;
    }


    /**
     * 构建并行网关
     *
     * @param node
     * @return
     */
    private static List<FlowElement> buildParallelGatewayNode(Node node) {
        node.setTailId(CharSequenceUtil.format("{}{}", node.getId(), MERGE_GATEWAY_FLAG));
        List<FlowElement> flowElementList = new ArrayList<>();

        ParallelGateway inclusiveGateway = new ParallelGateway();
        inclusiveGateway.setId(node.getId());
        inclusiveGateway.setName(node.getNodeName());
        inclusiveGateway.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_START_KEY, "true")
                )
        ));
        flowElementList.add(inclusiveGateway);

        //合并网关
        ParallelGateway parallelGateway = new ParallelGateway();
        parallelGateway.setId(CharSequenceUtil.format("{}{}", node.getId(), MERGE_GATEWAY_FLAG));
        parallelGateway.setName(CharSequenceUtil.format("{}_合并网关", node.getNodeName()));
        parallelGateway.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_END_KEY, "true")
                )
        ));
        flowElementList.add(parallelGateway);

        return flowElementList;
    }

    /**
     * 构建包容网关
     *
     * @param node
     * @return
     */
    private static List<FlowElement> buildInclusiveGatewayNode(Node node) {

        node.setTailId(CharSequenceUtil.format("{}{}", node.getId(), MERGE_GATEWAY_FLAG));

        List<FlowElement> flowElementList = new ArrayList<>();

        InclusiveGateway inclusiveGateway = new InclusiveGateway();
        inclusiveGateway.setId(node.getId());
        inclusiveGateway.setName(node.getNodeName());
        inclusiveGateway.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_START_KEY, "true")
                )
        ));

        flowElementList.add(inclusiveGateway);

        //合并网关
        InclusiveGateway gateway = new InclusiveGateway();
        gateway.setId(CharSequenceUtil.format("{}{}", node.getId(), MERGE_GATEWAY_FLAG));
        gateway.setName(CharSequenceUtil.format("{}_合并网关", node.getNodeName()));

        gateway.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_END_KEY, "true")
                )
        ));
        flowElementList.add(gateway);

        return flowElementList;
    }

    /**
     * 构建结束节点
     *
     * @param node         前端传输节点
     * @param terminateAll
     * @return
     */
    private static EndEvent buildEndNode(Node node, boolean terminateAll) {
        EndEvent endEvent = new EndEvent();
        endEvent.setId(node.getId());
        endEvent.setName(node.getNodeName());


        List<EventDefinition> definitionList = new ArrayList<>();
        TerminateEventDefinition definition = new TerminateEventDefinition();
        definition.setTerminateAll(terminateAll);
        definitionList.add(definition);
        endEvent.setEventDefinitions(definitionList);

        return endEvent;
    }

    /**
     * 创建连接线
     *
     * @param node       子级节点
     * @param parentNode 父级节点
     * @param expression
     * @return 所有连接线
     */
    private static List<SequenceFlow> buildSequenceFlow(Node node, Node parentNode, String expression
    ) {
        List<SequenceFlow> sequenceFlowList = new ArrayList<>();
        //没有子级了
        if (!NodeUtil.isNode(node)) {
            return sequenceFlowList;
        }

        String pid = parentNode.getId();

        if (CharSequenceUtil.hasBlank(pid, node.getId())) {
            return sequenceFlowList;
        }


        SequenceFlow sequenceFlow = buildSingleSequenceFlow(parentNode.getTailId(), node.getHeadId(), expression,
                CharSequenceUtil.format("{}->{}", parentNode.getNodeName(), node.getNodeName()),
                null, null);
        sequenceFlowList.add(sequenceFlow);


        return sequenceFlowList;
    }


    /**
     * 创建抄送节点
     *
     * @param node
     * @return
     */
    private static FlowElement buildCCNode(Node node) {

        ServiceTask serviceTask = new ServiceTask();
        serviceTask.setId(node.getId());
        serviceTask.setName(node.getNodeName());
        //是否异步执行 默认同步  同步的好处就是 后面错了 能回滚
        serviceTask.setAsynchronous(false);
        serviceTask.setImplementationType("class");
        serviceTask.setImplementation(CopyServiceTask.class.getCanonicalName());
        serviceTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_END_KEY, "true"),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_START_KEY, "true")
                )
        ));

        return serviceTask;
    }

    /**
     * 构建异步子流程
     *
     * @param node
     * @return
     */
    private static FlowElement buildAsyncSubProcess(Node node) {

        ServiceTask serviceTask = new ServiceTask();
        serviceTask.setId(node.getId());
        serviceTask.setName(node.getNodeName());
        //是否异步执行 默认同步  同步的好处就是 后面错了 能回滚
        serviceTask.setAsynchronous(false);
        serviceTask.setImplementationType("class");
        serviceTask.setImplementation(AsyncSubProcessServiceTask.class.getCanonicalName());
        serviceTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_END_KEY, "true"),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_START_KEY, "true")
                )
        ));

        return serviceTask;
    }

    /**
     * 创建触发器节点
     *
     * @param node
     * @return
     */
    private static FlowElement buildTriggerNode(Node node) {

        ServiceTask serviceTask = new ServiceTask();
        serviceTask.setId(node.getId());
        serviceTask.setName(node.getNodeName());
        serviceTask.setImplementationType("class");
        serviceTask.setImplementation(TriggerServiceTask.class.getCanonicalName());
        serviceTask.setAsynchronous(false);
        ExtensionElement e = new ExtensionElement();
        {


            e.setName("flowable:failedJobRetryTimeCycle");
            //上面的例子会让作业执行器重试5次，并在每次重试前等待30秒。
            e.setElementText("R5/PT30S");

        }
//        serviceTask.addExtensionElement(e);

        serviceTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_END_KEY, "true"),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_START_KEY, "true"),
                        e
                )
        ));

        return serviceTask;
    }

    /**
     * 构造空执行节点
     *
     * @param node
     * @return
     */
    private static FlowElement buildEmptyExecNode(Node node) {

        ServiceTask serviceTask = new ServiceTask();
        serviceTask.setId(node.getId());
        serviceTask.setName(node.getNodeName());
        serviceTask.setImplementationType("class");
        serviceTask.setImplementation(EmptyExecServiceTask.class.getCanonicalName());
        serviceTask.setAsynchronous(false);
        ExtensionElement e = new ExtensionElement();


        serviceTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_END_KEY, "true"),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_START_KEY, "true"),
                        e
                )
        ));

        return serviceTask;
    }

    /**
     * 创建编辑数据节点
     *
     * @param node
     * @return
     */
    private static FlowElement buildEditDataNode(Node node) {

        ServiceTask serviceTask = new ServiceTask();
        serviceTask.setId(node.getId());
        serviceTask.setName(node.getNodeName());
        serviceTask.setImplementationType("class");
        serviceTask.setImplementation(EditDataServiceTask.class.getCanonicalName());
        serviceTask.setAsynchronous(false);
        serviceTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_END_KEY, "true"),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_START_KEY, "true")
                )
        ));

        return serviceTask;
    }

    /**
     * 创建删除数据节点
     *
     * @param node
     * @return
     */
    private static FlowElement buildDelDataNode(Node node) {

        ServiceTask serviceTask = new ServiceTask();
        serviceTask.setId(node.getId());
        serviceTask.setName(node.getNodeName());
        serviceTask.setImplementationType("class");
        serviceTask.setImplementation(DelDataServiceTask.class.getCanonicalName());
        serviceTask.setAsynchronous(false);
        serviceTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_END_KEY, "true"),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_START_KEY, "true")
                )
        ));

        return serviceTask;
    }

    /**
     * 创建异步触发器节点
     *
     * @param node
     * @param bpmnModel
     * @return
     */
    private static List<FlowElement> buildAsyncTriggerNode(Node node, BpmnModel bpmnModel) {


        node.setTailId(StrUtil.format("{}_receive_task", node.getId()));

        List<FlowElement> flowElementList = new ArrayList<>();


        {
            ServiceTask serviceTask = new ServiceTask();
            serviceTask.setId(node.getId());
            serviceTask.setName(CharSequenceUtil.format("{}_开始", node.getNodeName()));
            serviceTask.setImplementationType("class");
            serviceTask.setImplementation(AsynTriggerServiceTask.class.getCanonicalName());
            serviceTask.setAsynchronous(false);

            ExtensionElement e = new ExtensionElement();
            {


                e.setName("flowable:failedJobRetryTimeCycle");
                //上面的例子会让作业执行器重试5次，并在每次重试前等待10秒。
                e.setElementText("R5/PT10S");

            }

            serviceTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                    CollUtil.newArrayList(
                            FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                            FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_START_KEY, "true"),
                            e
                    )
            ));

            flowElementList.add(serviceTask);

        }
        {

            ReceiveTask receiveTask = new ReceiveTask();
            receiveTask.setId(node.getTailId());
            receiveTask.setName(node.getNodeName());


            receiveTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                    CollUtil.newArrayList(
                            FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                            FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_END_KEY, "true")

                    )
            ));

            flowElementList.add(receiveTask);
        }


        return flowElementList;
    }

    /**
     * 创建路由节点
     *
     * @param node
     * @return
     */
    private static List<FlowElement> buildRouteNode(Node node) {
        List<FlowElement> flowElementList = new ArrayList<>();


        ServiceTask serviceTask = new ServiceTask();
        serviceTask.setId(node.getId());
        serviceTask.setName(node.getNodeName());
        serviceTask.setImplementationType("class");
        serviceTask.setImplementation(RouteServiceTask.class.getCanonicalName());
        serviceTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_END_KEY, "true"),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_START_KEY, "true")
                )
        ));
        flowElementList.add(serviceTask);
        return flowElementList;

    }

    /**
     * 构建子流程节点
     *
     * @param node
     * @param flowId
     * @return
     */
    private static List<FlowElement> buildCallActivityNode(Node node, String flowId) {

        SubProcessNode subProcessNode = (SubProcessNode) node;
        node.setTailId(CharSequenceUtil.format("sub_process_service_task_{}", node.getId()));


        List<FlowElement> flowElementList = new ArrayList<>();
        //子流程前面跟着的服务任务
        {
            ServiceTask serviceTask = new ServiceTask();
            serviceTask.setId(node.getId());
            serviceTask.setName(CharSequenceUtil.format("{}_开始服务任务", node.getNodeName()));
            serviceTask.setImplementationType("class");
            serviceTask.setImplementation(EmptyServiceTask.class.getCanonicalName());
            serviceTask.setAsynchronous(false);

            serviceTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                    CollUtil.newArrayList(
                            FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                            FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_START_KEY, "true")
                    )
            ));
            flowElementList.add(serviceTask);
        }


        CallActivity callActivity = new CallActivity();
        callActivity.setId(StrUtil.format("{}_call_activity", subProcessNode.getId()));
        callActivity.setName(subProcessNode.getNodeName());
        callActivity.setCalledElement(subProcessNode.getSubFlowId());
        ProcessDto processDto = BizHttpUtil.queryProcess(subProcessNode.getSubFlowId(), TenantUtil.get()).getData();
        callActivity.setBusinessKey(processDto.getUniqueId());
        callActivity.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                CollUtil.newArrayList(
                        FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                        FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.IS_NODE_END_KEY, "true")
                )
        ));
        if (subProcessNode.getMultiple()) {


            Integer multipleMode = subProcessNode.getMultipleMode();

            //多实例


            MultiInstanceLoopCharacteristics loopCharacteristics = new MultiInstanceLoopCharacteristics();
            loopCharacteristics.setSequential(subProcessNode.getSequential());

            if (FlyFlowConstant.SubProcessMultipleMode.FIX == multipleMode) {
                loopCharacteristics.setLoopCardinality(subProcessNode.getMultipleModeValue().toString());
            } else {
                String inputDataItem = CharSequenceUtil.format("${multiInstanceHandler.resolveCallActivity(execution,\"{}\")}", node.getId());
                loopCharacteristics.setInputDataItem(inputDataItem);
                loopCharacteristics.setElementVariable(CharSequenceUtil.format("{}_call_activity_temp", subProcessNode.getId()));
            }
            loopCharacteristics.setCompletionCondition(CharSequenceUtil.format("${(nrOfCompletedInstances*100)>=" +
                    "(nrOfInstances*{})}", subProcessNode.getCompleteRate()));

            callActivity.setLoopCharacteristics(loopCharacteristics);


        } else {
            //单实例  多实例 1个

            MultiInstanceLoopCharacteristics loopCharacteristics = new MultiInstanceLoopCharacteristics();
            loopCharacteristics.setSequential(subProcessNode.getSequential());
            loopCharacteristics.setLoopCardinality("1");
            loopCharacteristics.setCompletionCondition(CharSequenceUtil.format("${(nrOfCompletedInstances*100)>=" +
                    "(nrOfInstances*{})}", 100));
            callActivity.setLoopCharacteristics(loopCharacteristics);
        }

        HashMap<String, List<ExtensionElement>> extensionElements = new HashMap<>();

        {

            ArrayList<ExtensionElement> value = new ArrayList<>();
            {
                //发起人
                ExtensionElement e = new ExtensionElement();
                e.setName("flowable:in");
                HashMap<String, List<ExtensionAttribute>> attributes = new HashMap<>();

                ArrayList<ExtensionAttribute> value1 = new ArrayList<>();
                {

                    ExtensionAttribute e1 = new ExtensionAttribute();
                    e1.setName("target");
                    e1.setValue(FlyFlowConstant.VariableKey.STARTER_USER);
                    value1.add(e1);

                }


                //同主流程
                if (subProcessNode.getStarterMode() == FlyFlowConstant.SubProcessStarterMode.MAIN) {

                    ExtensionAttribute e1 = new ExtensionAttribute();
                    e1.setName("source");
                    e1.setValue(FlyFlowConstant.VariableKey.STARTER_USER);
                    value1.add(e1);

                }


                //来自表单
                if (subProcessNode.getStarterMode() == FlyFlowConstant.SubProcessStarterMode.FORM) {
                    ExtensionAttribute e1 = new ExtensionAttribute();
                    e1.setName("sourceExpression");

                    e1.setValue(CharSequenceUtil.format("${expressionHandler.callActivityVariables(\"{}\",execution,2,\"{}\")}",
                            CharSequenceUtil.format("{}", subProcessNode.getStarterValue()), subProcessNode.getSubFlowId()));


                    value1.add(e1);
                }

                //来自多实例表单
                if (subProcessNode.getStarterMode() == FlyFlowConstant.SubProcessStarterMode.MULTIPLE_FORM_SINGLE) {


                    ExtensionAttribute e1 = new ExtensionAttribute();
                    e1.setName("sourceExpression");

                    e1.setValue(CharSequenceUtil.format("${expressionHandler.callActivityVariables(\"{}\",execution,1)}",
                            CharSequenceUtil.format("{}_call_activity_temp", subProcessNode.getId())));


                    value1.add(e1);
                }
                attributes.put(IdUtil.fastSimpleUUID(), value1);
                e.setAttributes(attributes);
                value.add(e);
            }

            {
                //发起人部门
                ExtensionElement e = new ExtensionElement();
                e.setName("flowable:in");
                HashMap<String, List<ExtensionAttribute>> attributes = new HashMap<>();

                //发起人部门
                ArrayList<ExtensionAttribute> value2 = new ArrayList<>();
                {


                    ExtensionAttribute e1 = new ExtensionAttribute();
                    e1.setName("target");
                    e1.setValue(FlyFlowConstant.VariableKey.START_USER_MAIN_DEPTID_KEY);
                    value2.add(e1);

                }


                //同主流程
                if (subProcessNode.getStarterMode() == FlyFlowConstant.SubProcessStarterMode.MAIN) {

                    //同主流程发起人

                    ExtensionAttribute e1 = new ExtensionAttribute();
                    e1.setName("source");
                    e1.setValue(FlyFlowConstant.VariableKey.START_USER_MAIN_DEPTID_KEY);
                    value2.add(e1);

                }

                //来自表单
                if (subProcessNode.getStarterMode() == FlyFlowConstant.SubProcessStarterMode.FORM) {
                    ExtensionAttribute e1 = new ExtensionAttribute();
                    e1.setName("sourceExpression");

                    e1.setValue(CharSequenceUtil.format("${expressionHandler.callActivityVariables(\"{}\",execution,21,\"{}\")}",
                            CharSequenceUtil.format("{}", subProcessNode.getStarterValue()), subProcessNode.getSubFlowId()));


                    value2.add(e1);
                }

                //来自多实例表单
                if (subProcessNode.getStarterMode() == FlyFlowConstant.SubProcessStarterMode.MULTIPLE_FORM_SINGLE) {


                    ExtensionAttribute e1 = new ExtensionAttribute();
                    e1.setName("sourceExpression");

                    e1.setValue(CharSequenceUtil.format("${expressionHandler.callActivityVariables(\"{}\",execution,22)}",
                            CharSequenceUtil.format("{}_call_activity_temp", subProcessNode.getId())));


                    value2.add(e1);
                }

                attributes.put(IdUtil.fastSimpleUUID(), value2);
                e.setAttributes(attributes);
                value.add(e);
            }


            List<FormMappingData> pcFormList = subProcessNode.getPcFormList();


            {
                //传递是否自动跳过发起人节点


                ExtensionElement e = new ExtensionElement();
                e.setName("flowable:in");
                HashMap<String, List<ExtensionAttribute>> attributes = new HashMap<>();

                //发起人
                ArrayList<ExtensionAttribute> value1 = new ArrayList<>();

                {
                    ExtensionAttribute e1 = new ExtensionAttribute();
                    e1.setName("target");
                    e1.setValue(SUB_PROCESS_AUTO_SKIP_ROOT_NODE);
                    value1.add(e1);
                }
                {
                    ExtensionAttribute e1 = new ExtensionAttribute();
                    e1.setName("sourceExpression");
                    e1.setValue(CharSequenceUtil.format("${expressionHandler.callActivityVariables(\"{}\",execution,7," +
                                    "\"{}\")}",
                            "", subProcessNode.getAutoSkipRootNode()));
                    value1.add(e1);
                }
                attributes.put(IdUtil.fastSimpleUUID(), value1);
                e.setAttributes(attributes);
                value.add(e);
            }
            //主流程向子流程传递变量
            if (CollUtil.isNotEmpty(pcFormList)) {
                for (FormMappingData formMappingData : pcFormList) {


                    ExtensionElement e = new ExtensionElement();
                    e.setName("flowable:in");
                    HashMap<String, List<ExtensionAttribute>> attributes = new HashMap<>();

                    ArrayList<ExtensionAttribute> value1 = new ArrayList<>();
                    {
                        ExtensionAttribute e1 = new ExtensionAttribute();
                        e1.setName("target");
                        e1.setValue(formMappingData.getValue());
                        value1.add(e1);
                    }
                    {
                        ExtensionAttribute e1 = new ExtensionAttribute();
                        e1.setName("sourceExpression");
                        e1.setValue(CharSequenceUtil.format("${expressionHandler.callActivityVariables(\"{}\",execution,3," +
                                        "\"{}\")}",
                                formMappingData.getField(), formMappingData.getChildren() == null ? "" :
                                        Base64.encode(JsonUtil.toJSONString(formMappingData.getChildren()))));
                        value1.add(e1);
                    }
                    attributes.put(IdUtil.fastSimpleUUID(), value1);
                    e.setAttributes(attributes);
                    value.add(e);

                }
            }

            {
                //传递主流程节点id
                ExtensionElement e = new ExtensionElement();
                e.setName("flowable:in");
                HashMap<String, List<ExtensionAttribute>> attributes = new HashMap<>();

                ArrayList<ExtensionAttribute> value1 = new ArrayList<>();
                {
                    ExtensionAttribute e1 = new ExtensionAttribute();
                    e1.setName("target");
                    e1.setValue(SUB_PROCESS_PARENT_NODE_ID);
                    value1.add(e1);
                }
                {
                    ExtensionAttribute e1 = new ExtensionAttribute();
                    e1.setName("sourceExpression");
                    e1.setValue(CharSequenceUtil.format("${expressionHandler.callActivityVariables(\"{}\",execution,8," +
                                    "\"{}\")}",
                            "", node.getId()));
                    value1.add(e1);
                }
                attributes.put(IdUtil.fastSimpleUUID(), value1);
                e.setAttributes(attributes);
                value.add(e);
            }

            List<FormMappingData> cpFormList = subProcessNode.getCpFormList();

//子流程向主流程传递变量
            if (CollUtil.isNotEmpty(cpFormList) && !subProcessNode.getMultiple()) {
                for (FormMappingData formMappingData : cpFormList) {


                    ExtensionElement e = new ExtensionElement();
                    e.setName("flowable:out");
                    HashMap<String, List<ExtensionAttribute>> attributes = new HashMap<>();

                    ArrayList<ExtensionAttribute> value1 = new ArrayList<>();
                    {
                        ExtensionAttribute e1 = new ExtensionAttribute();
                        e1.setName("target");
                        e1.setValue(formMappingData.getValue());
                        value1.add(e1);
                    }
                    {
                        ExtensionAttribute e1 = new ExtensionAttribute();
                        e1.setName("sourceExpression");
                        e1.setValue(CharSequenceUtil.format("${expressionHandler.callActivityVariables(\"{}\",execution,3," +
                                        "\"{}\")}",
                                formMappingData.getField(), formMappingData.getChildren() == null ? "" :
                                        Base64.encode(JsonUtil.toJSONString(formMappingData.getChildren()))));
                        value1.add(e1);
                    }
                    attributes.put(IdUtil.fastSimpleUUID(), value1);
                    e.setAttributes(attributes);
                    value.add(e);

                }
            }

            {
                //多实例子流程 --多项表单 -- 多项表单传递给子流程单向表单
                if (subProcessNode.getMultiple()) {


                    Integer multipleMode = subProcessNode.getMultipleMode();
                    if (FlyFlowConstant.SubProcessMultipleMode.FORM_MULTIPLE == multipleMode.intValue() || FlyFlowConstant.SubProcessMultipleMode.ROLE == multipleMode.intValue()) {
                        if (CharSequenceUtil.isNotBlank(subProcessNode.getMultipleSubFormId())) {


                            ExtensionElement e = new ExtensionElement();
                            e.setName("flowable:in");
                            HashMap<String, List<ExtensionAttribute>> attributes = new HashMap<>();

                            ArrayList<ExtensionAttribute> value1 = new ArrayList<>();
                            {
                                ExtensionAttribute e1 = new ExtensionAttribute();
                                e1.setName("target");
                                e1.setValue(subProcessNode.getMultipleSubFormId());
                                value1.add(e1);
                            }
                            {
                                ExtensionAttribute e1 = new ExtensionAttribute();
                                e1.setName("sourceExpression");
                                e1.setValue(CharSequenceUtil.format("${expressionHandler.callActivityVariables(\"{}\"," +
                                                "execution,4)}",
                                        CharSequenceUtil.format("{}_call_activity_temp", subProcessNode.getId())));
                                value1.add(e1);
                            }
                            attributes.put(IdUtil.fastSimpleUUID(), value1);
                            e.setAttributes(attributes);
                            value.add(e);
                        }

                    }
                }
            }

            extensionElements.put("flowable", value);
        }
        extensionElements.putAll(callActivity.getExtensionElements());
        callActivity.setExtensionElements(extensionElements);

        //判断是否有设置子流程过期时间 若设置了 则过期之后中断子流程执行
        FlowDelayTimeConfig flowDelayTimeConfig = subProcessNode.getTimeoutSetting();
        if (flowDelayTimeConfig != null && flowDelayTimeConfig.getEnable()) {

            //定时器边界事件
            BoundaryEvent boundaryEvent = new BoundaryEvent();
            boundaryEvent.setId(CharSequenceUtil.format("id_boundary_{}", node.getId()));
            //中断
            boundaryEvent.setCancelActivity(true);
            //绑定的节点
            boundaryEvent.setAttachedToRef(callActivity);
            TimerEventDefinition eventDefinition = new TimerEventDefinition();


            if (flowDelayTimeConfig.getMode()) {
                String iso8601BPMN = cc.flyflow.plugins.flowable.utils.DateUtil.buildISO8601BPMN(Convert.toInt(flowDelayTimeConfig.getValue()),
                        flowDelayTimeConfig.getDelayUnit());
                eventDefinition.setTimeDuration(iso8601BPMN);
                if (flowDelayTimeConfig.getDelayUnit().equals("WD")) {
                    //工作日
                    eventDefinition.setCalendarName(ChinaWorkDayDurationBusinessCalendar.NAME);
                }
            } else {
                //具体时间点
                DateTime dateTime = DateUtil.parseDateTime(flowDelayTimeConfig.getValue().toString());
                eventDefinition.setTimeDate(DateUtil.format(dateTime, DateTimeFormatter.ISO_LOCAL_DATE_TIME));

            }

            boundaryEvent.addEventDefinition(eventDefinition);

            boundaryEvent.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                            CollUtil.newArrayList(
                                    FlowableUtils.generateFlowNodeIdExtension(node.getId()),
                                    FlowableUtils.generateFlowExtension(FlyFlowConstant.VariableKey.GROUP_APPROVAL_CHILD_NODE_ID, callActivity.getId()))

                    )
            );
            flowElementList.add(boundaryEvent);

        }


        //子流程后面跟着的服务任务
        {
            ServiceTask serviceTask = new ServiceTask();
            serviceTask.setId(node.getTailId());
            serviceTask.setName(CharSequenceUtil.format("{}_服务任务", node.getNodeName()));
            serviceTask.setImplementationType("class");
            serviceTask.setImplementation(SubProcessServiceTask.class.getCanonicalName());
            serviceTask.setAsynchronous(false);

            serviceTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                    CollUtil.newArrayList(
                            FlowableUtils.generateFlowNodeIdExtension(node.getId())
                    )
            ));
            flowElementList.add(serviceTask);
        }

        flowElementList.add(callActivity);


        //判断是否有跳转的节点
        SubProcessTimeOutConfig timeoutSetting = subProcessNode.getTimeoutSetting();
        if (timeoutSetting.getEnable() && timeoutSetting.getRedirectNode()) {
            String targetNodeId = CharSequenceUtil.format("id_redirect_{}", node.getId());
            ServiceTask serviceTask = new ServiceTask();
            serviceTask.setId(targetNodeId);
            serviceTask.setName(CharSequenceUtil.format("{}_跳转服务任务", node.getNodeName()));
            serviceTask.setImplementationType("class");
            serviceTask.setImplementation(SubProcessTimeOutServiceTask.class.getCanonicalName());
            serviceTask.setAsynchronous(false);

            serviceTask.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                    CollUtil.newArrayList(
                            FlowableUtils.generateFlowNodeIdExtension(node.getId())
                    )
            ));
            flowElementList.add(serviceTask);
        }
        return flowElementList;
    }

    /**
     * 创建连接线
     *
     * @param node   父级节点
     * @param flowId
     * @return 所有连接线
     */
    private static List<SequenceFlow> buildInnerSequenceFlow(Node node, String flowId
    ) {


        List<SequenceFlow> sequenceFlowList = new ArrayList<>();
        if (!NodeUtil.isNode(node)) {
            return sequenceFlowList;
        }


        String nodeId = node.getId();
        if (CharSequenceUtil.hasBlank(nodeId)) {
            return sequenceFlowList;
        }
        if (node.getType() == NodeTypeEnum.APPROVAL.getValue().intValue()) {


            String serviceTaskId = CharSequenceUtil.format("approve_service_task_{}", nodeId);


            SequenceFlow sequenceFlow = buildSingleSequenceFlow(
                    StrUtil.format(NodeTypeEnum.APPROVAL.getCoreNodeIdFormat(), nodeId)
                    , serviceTaskId, "${12==12}", null, null, null);
            sequenceFlowList.add(sequenceFlow);


        }
        if (node.getType() == NodeTypeEnum.GROUP_APPROVAL.getValue().intValue()) {

            //分组审批
            GroupApproveNode groupApproveNode = (GroupApproveNode) node;

            String headId = CharSequenceUtil.format("{}_head_gateway", node.getId());

            {
                SequenceFlow sequenceFlow = buildSingleSequenceFlow(node.getId(), headId, "${12==12}", null, null, null);
                sequenceFlowList.add(sequenceFlow);
            }
            String mergeGatewayId = CharSequenceUtil.format("{}{}", node.getId(), MERGE_GATEWAY_FLAG);

            for (SuperUserNode baseApproveConfig : groupApproveNode.getGroupUserList()) {

                String childServiceTaskId = StrUtil.format("{}_service_task", baseApproveConfig.getId());

                {
                    SequenceFlow sequenceFlow = buildSingleSequenceFlow(headId, baseApproveConfig.getId(), "${12==12}", null, null, null);
                    sequenceFlowList.add(sequenceFlow);
                }
                {
                    SequenceFlow sequenceFlow = buildSingleSequenceFlow(baseApproveConfig.getId(), childServiceTaskId, "${12==12}", null, null, null);
                    sequenceFlowList.add(sequenceFlow);
                }
                {
                    SequenceFlow sequenceFlow = buildSingleSequenceFlow(childServiceTaskId, mergeGatewayId, "${12==12}", null, null, null);
                    sequenceFlowList.add(sequenceFlow);
                }
            }

            String tailId = CharSequenceUtil.format("{}_service_task_tail", node.getId());
            {
                SequenceFlow sequenceFlow = buildSingleSequenceFlow(mergeGatewayId, tailId, "${12==12}", null, null, null);
                sequenceFlowList.add(sequenceFlow);
            }


        }
        if (node.getType() == NodeTypeEnum.CROSS_TENANT_APPROVAL.getValue().intValue()) {


            String gatewayId = CharSequenceUtil.format("cross_tenant_approve_service_task_{}", nodeId);


            {
                SequenceFlow sequenceFlow = buildSingleSequenceFlow(nodeId, gatewayId, "${12==12}", null, null, null);
                sequenceFlowList.add(sequenceFlow);
            }


        }
        if (node.getType() == NodeTypeEnum.SUB_PROCESS.getValue().intValue()) {
            //子流程 要处理 定时器边界事件连线
            String serviceId = CharSequenceUtil.format("sub_process_service_task_{}", node.getId());
            String callActivityId = CharSequenceUtil.format("{}_call_activity", node.getId());

            {
                SequenceFlow sequenceFlow = buildSingleSequenceFlow(callActivityId, serviceId, "${12==12}", null, null, null);
                sequenceFlowList.add(sequenceFlow);
            }
            {
                SequenceFlow sequenceFlow = buildSingleSequenceFlow(nodeId, callActivityId, "${12==12}", null, null, null);
                sequenceFlowList.add(sequenceFlow);
            }

            SubProcessNode subProcessNode = (SubProcessNode) node;
            SubProcessTimeOutConfig expireSetting = subProcessNode.getTimeoutSetting();
            if (expireSetting != null && expireSetting.getEnable()) {

                Boolean redirectNode = expireSetting.getRedirectNode();

                String fromNodeId = CharSequenceUtil.format("id_boundary_{}", node.getId());
                if (redirectNode.booleanValue()) {

                    String targetNodeId = CharSequenceUtil.format("id_redirect_{}", node.getId());


                    SequenceFlow sequenceFlow = buildSingleSequenceFlow(fromNodeId, targetNodeId, "${12==12}",
                            "子流程超时处理[跳转节点]", null, null);
                    sequenceFlowList.add(sequenceFlow);
                } else {
                    SequenceFlow sequenceFlow = buildSingleSequenceFlow(fromNodeId, serviceId, "${12==12}",
                            "子流程超时处理[不跳转继续流转]", null, null);
                    sequenceFlowList.add(sequenceFlow);
                }

            }


        }
        if (node.getType() == NodeTypeEnum.HANDLE.getValue().intValue()) {


            String gatewayId = CharSequenceUtil.format("handle_service_task_{}", nodeId);


            {
                SequenceFlow sequenceFlow = buildSingleSequenceFlow(nodeId, gatewayId, "${12==12}", null, null, null);
                sequenceFlowList.add(sequenceFlow);
            }


        }
        if (node.getType() == NodeTypeEnum.CROSS_TENANT_HANDLE.getValue().intValue()) {


            String gatewayId = CharSequenceUtil.format("cross_tenant_handle_service_task_{}", nodeId);


            {
                SequenceFlow sequenceFlow = buildSingleSequenceFlow(nodeId, gatewayId, "${12==12}", null, null, null);
                sequenceFlowList.add(sequenceFlow);
            }


        }
        if (node.getType() == NodeTypeEnum.VOTE.getValue().intValue()) {


            String gatewayId = CharSequenceUtil.format("vote_service_task_{}", nodeId);


            {
                SequenceFlow sequenceFlow = buildSingleSequenceFlow(nodeId, gatewayId, "${12==12}", null, null, null);
                sequenceFlowList.add(sequenceFlow);
            }


        }
        if (node.getType() == NodeTypeEnum.CLAIM.getValue().intValue()) {


            String gatewayId = CharSequenceUtil.format("claim_service_task_{}", nodeId);


            {
                SequenceFlow sequenceFlow = buildSingleSequenceFlow(nodeId, gatewayId, "${12==12}", null, null, null);
                sequenceFlowList.add(sequenceFlow);
            }


        }
        if (node.getType() == NodeTypeEnum.SIGN_CONTRACT.getValue().intValue()) {


            String gatewayId = CharSequenceUtil.format("sign_contract_service_task_{}", nodeId);


            {
                SequenceFlow sequenceFlow = buildSingleSequenceFlow(nodeId, gatewayId, "${12==12}", null, null, null);
                sequenceFlowList.add(sequenceFlow);
            }


        }


        if (node.getType() == NodeTypeEnum.ROOT.getValue().intValue()) {


            SequenceFlow sequenceFlow1 = buildSingleSequenceFlow(CharSequenceUtil.format("{}_start",
                    node.getId()), node.getId(), "${12==12}", null, null, null);
            sequenceFlowList.add(sequenceFlow1);


            SequenceFlow sequenceFlow2 = buildSingleSequenceFlow(CharSequenceUtil.format("{}",
                    node.getId()), CharSequenceUtil.format("{}_gateway",
                    node.getId()), "${12==12}", null, null, null);
            sequenceFlowList.add(sequenceFlow2);

            //两个分支

            SequenceFlow sequenceFlow21 = buildSingleSequenceFlow(CharSequenceUtil.format("{}_gateway", node.getId()),
                    CharSequenceUtil.format(NodeTypeEnum.ROOT.getCoreNodeIdFormat(), node.getId()),
                    "${!expressionHandler.skipRootNode(execution)}", null, null, 0);
            sequenceFlowList.add(sequenceFlow21);
            SequenceFlow sequenceFlow22 = buildSingleSequenceFlow(CharSequenceUtil.format("{}_gateway",
                    node.getId()), CharSequenceUtil.format("{}{}", node.getId(), MERGE_GATEWAY_FLAG), "${expressionHandler.skipRootNode(execution)}", null, null, 1);
            sequenceFlowList.add(sequenceFlow22);
            SequenceFlow sequenceFlow23 = buildSingleSequenceFlow(CharSequenceUtil.format(NodeTypeEnum.ROOT.getCoreNodeIdFormat(), node.getId()),
                    CharSequenceUtil.format("{}{}", node.getId(), MERGE_GATEWAY_FLAG),
                    "${12==12}", null, null, 0);
            sequenceFlowList.add(sequenceFlow23);

            //聚合网关到servicetask

            SequenceFlow sequenceFlow3 = buildSingleSequenceFlow(CharSequenceUtil.format("{}{}", node.getId(), MERGE_GATEWAY_FLAG),
                    CharSequenceUtil.format("{}_service_task_end", node.getId()),
                    "${12==12}", null, null, null);
            sequenceFlowList.add(sequenceFlow3);


        }
        if (node.getType() == NodeTypeEnum.ASYN_TRIGGER.getValue().intValue()) {


            SequenceFlow sequenceFlow1 = buildSingleSequenceFlow(node.getId(), CharSequenceUtil.format("{}_receive_task",
                    node.getId()), "${12==12}", null, null, null);
            sequenceFlowList.add(sequenceFlow1);


        }

        return sequenceFlowList;
    }

    /**
     * 创建单个连接线
     *
     * @param pId        父级id
     * @param childId    子级id
     * @param expression 表达式
     * @param name
     * @param id
     * @param index
     * @return
     */
    private static SequenceFlow buildSingleSequenceFlow(String pId, String childId, String expression, String name, String id, Integer index) {
        if (CharSequenceUtil.hasBlank(pId, childId)) {
            return null;
        }
        SequenceFlow sequenceFlow = new SequenceFlow(pId, childId);
        sequenceFlow.setConditionExpression(expression);
        sequenceFlow.setName(CharSequenceUtil.format("{}|{}", pId, childId));
        sequenceFlow.setName(CharSequenceUtil.format("连线[{}]", RandomUtil.randomString(5)));
        if (CharSequenceUtil.isNotBlank(name)) {
            sequenceFlow.setName(name);
        }
        if (index != null) {
            sequenceFlow.setExtensionElements(FlowableUtils.generateFlowExtensionMap(
                    CollUtil.newArrayList(
                            FlowableUtils.generateSequenceFlowIndexExtension(index)
                    )
            ));
        }
        sequenceFlow.setId(CharSequenceUtil.isBlank(id) ? (CharSequenceUtil.format("id_{}", IdUtil.fastSimpleUUID())) : id);
        return sequenceFlow;
    }


}
