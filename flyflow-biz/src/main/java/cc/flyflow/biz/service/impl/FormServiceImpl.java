package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.entity.ProcessInstanceCopy;
import cc.flyflow.biz.entity.ProcessInstanceFormValueChangeRecord;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.form.FormStrategy;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.biz.service.*;
import cc.flyflow.biz.utils.CoreHttpUtil;
import cc.flyflow.biz.utils.FormUtil;
import cc.flyflow.biz.utils.UserUtil;
import cc.flyflow.biz.vo.DynamicFormIndexVo;
import cc.flyflow.biz.vo.FormRemoteSelectOptionParamVo;
import cc.flyflow.biz.vo.QueryFormListParamVo;
import cc.flyflow.biz.vo.form.DynamicFormListParamVo;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.NodeTypeEnum;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.dto.FormChangeRecordDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.TaskResultDto;
import cc.flyflow.common.dto.flow.*;
import cc.flyflow.common.dto.flow.node.CopyNode;
import cc.flyflow.common.dto.flow.node.RootNode;
import cc.flyflow.common.dto.flow.node.VoteNode;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.exception.BusinessException;
import cc.flyflow.common.utils.HttpUtil;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.bean.BeanPath;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNode;
import cn.hutool.core.lang.tree.TreeNodeConfig;
import cn.hutool.core.lang.tree.TreeUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cc.flyflow.common.constants.FlyFlowConstant.RedisKeyClass.DYNAMIC_CHANGE_PERM_KEY;

@Service
@Slf4j
public class FormServiceImpl implements IFormService {

    @Resource
    private IProcessService processService;

    @Resource
    private IParamDataService paramDataService;

    @Resource
    private IProcessInstanceFormValueChangeRecordService processInstanceFormValueChangeRecordService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;


    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;
    @Resource
    private IProcessInstanceCopyService processCopyService;

    /**
     * 远程请求下拉选项
     *
     * @param formRemoteSelectOptionParamVo
     * @return
     */
    @Override
    public R selectOptions(FormRemoteSelectOptionParamVo formRemoteSelectOptionParamVo) {

        HttpSetting httpSetting = formRemoteSelectOptionParamVo.getHttpSetting();
        String s =
                HttpUtil.flowExtensionHttpRequest(httpSetting,
                        formRemoteSelectOptionParamVo.getParamMap(), formRemoteSelectOptionParamVo.getFlowId(),
                        formRemoteSelectOptionParamVo.getProcessInstanceId(), null, null, Dict.create().set("parentId", formRemoteSelectOptionParamVo.getParentId()),
                        TenantUtil.get(), null, null, null);
        if(StrUtil.isBlank(s)){
            return R.fail("选项下载失败");
        }

        String resultKey = httpSetting.getResultKey();

        List<?> list=new ArrayList<>();
        if(StrUtil.isNotBlank(resultKey)) {

            Map<Object, Object> jsonObject = JsonUtil.parseObject(s);

            BeanPath beanPath = new BeanPath(resultKey);
            Object o = beanPath.get(jsonObject);
            list=JsonUtil.toList(o);
        }else{
            list = JsonUtil.parseArray(s, Object.class);
        }

        List finalList=new ArrayList();
        List<HttpSettingData> result = httpSetting.getResult();
        if(CollUtil.isNotEmpty(result)){
            for (Object o : list) {
                Map m=new HashMap();
                for (HttpSettingData httpSettingData : result) {
                    String field = httpSettingData.getField();
                    String value = httpSettingData.getValue();


                    BeanPath beanPath = new BeanPath(value);
                    Object t = beanPath.get(o);
                    m.put(field,t);
                }
                finalList.add(m);
            }
        }else{
            return R.success(list);
        }

        return R.success(finalList);
    }

    /**
     * 获取级联下拉选项
     *
     * @param formRemoteSelectOptionParamVo
     * @return
     */
    @Override
    public R selectCascadeOptions(FormRemoteSelectOptionParamVo formRemoteSelectOptionParamVo) {
        HttpSetting httpSetting = formRemoteSelectOptionParamVo.getHttpSetting();
        String s =
                HttpUtil.flowExtensionHttpRequest(httpSetting,
                        formRemoteSelectOptionParamVo.getParamMap(), formRemoteSelectOptionParamVo.getFlowId(),
                        formRemoteSelectOptionParamVo.getProcessInstanceId(), null, null, Dict.create().set("parentId", formRemoteSelectOptionParamVo.getParentId()),
                        TenantUtil.get(), null, null, null);
        if(StrUtil.isBlank(s)){
            return R.fail("获取选项失败");
        }

        String resultKey = httpSetting.getResultKey();

        List<?> list=new ArrayList<>();
        if(StrUtil.isNotBlank(resultKey)) {

            Map<Object, Object> jsonObject = JsonUtil.parseObject(s);

            BeanPath beanPath = new BeanPath(resultKey);
            Object o = beanPath.get(jsonObject);
            list=JsonUtil.toList(o);
        }else{
            list = JsonUtil.parseArray(s, Object.class);
        }

        List finalList=new ArrayList();
        List<HttpSettingData> result = httpSetting.getResult();
        if(CollUtil.isNotEmpty(result)){
            for (Object o : list) {
                Map m=new HashMap();
                for (HttpSettingData httpSettingData : result) {
                    String field = httpSettingData.getField();
                    String value = httpSettingData.getValue();
                    BeanPath beanPath = new BeanPath(value);
                    Object t = beanPath.get(o);
                    m.put(field,t);
                }
                finalList.add(m);
            }
        }else{
            finalList.addAll(list);
        }

        List<TreeNode<String>> nodeList = CollUtil.newArrayList();
        for (Object o : finalList) {
            Object key = new BeanPath("key").get(o);
            Object okey = new BeanPath("pkey").get(o);
            Object label = new BeanPath("label").get(o);
            nodeList.add(new TreeNode<>(Convert.toStr(key), Convert.toStr(okey), Convert.toStr(label), 0));
        }

        //配置
        TreeNodeConfig treeNodeConfig = new TreeNodeConfig();
// 自定义属性名 都要默认值的
        treeNodeConfig.setIdKey("key");
        treeNodeConfig.setNameKey("label");
        treeNodeConfig.setParentIdKey("pkey");
        treeNodeConfig.setChildrenKey("children");

//转换器
        List<Tree<String>> treeNodes = TreeUtil.build(nodeList, null, treeNodeConfig,
                (treeNode, tree) -> {
                    tree.setId(treeNode.getId());
                    tree.setParentId(treeNode.getParentId());
                    tree.setWeight(treeNode.getWeight());
                    tree.setName(treeNode.getName());
                });
        return R.success(treeNodes);
    }

    /**
     * 获取表单数据
     *
     * @param taskDto
     * @return
     */
    @Override
    public R<List<FormItemVO>> getFormList(QueryFormListParamVo taskDto) {
        String processInstanceId = taskDto.getProcessInstanceId();
        String flowId = taskDto.getFlowId();
        String taskId = taskDto.getTaskId();
        String ccId = taskDto.getCcId();

        List<FormItemVO> formItemVOList = new ArrayList<>();

        if (StrUtil.isNotBlank(ccId)) {
            formItemVOList.addAll(getCCFormList(ccId));

        } else if (StrUtil.isAllBlank(processInstanceId, taskId) || StrUtil.equals(taskDto.getFrom(), "start")) {
            //没有流程实例 没有任务


            formItemVOList.addAll(getStartFormList(flowId, processInstanceId));

        } else if (StrUtil.isNotBlank(taskId)) {

            formItemVOList.addAll(getTaskFormList(taskId));

        } else if (StrUtil.isNotBlank(processInstanceId)) {
            formItemVOList.addAll(getStartedProcessInstanceFormList(processInstanceId));

        }


        return R.success(formItemVOList);
    }

    /**
     * 表单详情
     *
     * @param taskDto
     * @return
     */
    @Override
    public R getFormDetail(QueryFormListParamVo taskDto) {


        String flowId = taskDto.getFlowId();
        String taskId = taskDto.getTaskId();
        String processInstanceId = taskDto.getProcessInstanceId();
        String ccId = taskDto.getCcId();

        TaskResultDto taskResultDto = null;
        if (StrUtil.isNotBlank(taskId)) {
            taskResultDto = CoreHttpUtil.queryTask(taskId, UserUtil.getCurrentUserId()).getData();

        }

        if (StrUtil.isBlank(flowId)) {
            if (StrUtil.isNotBlank(ccId)) {
                ProcessInstanceCopy processCopy = processCopyService.getById(ccId);
                flowId = processCopy.getFlowId();
                processInstanceId = processCopy.getProcessInstanceId();
            } else if (StrUtil.isNotBlank(taskId)) {
                flowId = taskResultDto.getFlowId();
                processInstanceId = taskResultDto.getProcessInstanceId();
            } else if (StrUtil.isNotBlank(processInstanceId)) {


                ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceId(processInstanceId);

                flowId = processInstanceRecord.getFlowId();

            }
        }


        Process process = processService.getByFlowId(flowId);
        if (process == null) {
            return R.fail("流程不存在");
        }
        List<FormItemVO> formItemVOList = getFormList(taskDto).getData();

        Node node = JsonUtil.parseObject(process.getProcess(), Node.class);

        RootNode rootNode = (RootNode) node;

        //是否包含动态表单
        Boolean dynamic = FormUtil.containDynamicFormConfig(rootNode,formItemVOList);
        //是否包含远程动态表单
        Boolean dynamicOfRemote = FormUtil.containRemoteDynamicFormConfig(rootNode);

        //处理流程里表单变更记录
        Map<String, List<FormChangeRecordDto>> formChangeRecordMap = new HashMap<>();
        if (StrUtil.isNotBlank(processInstanceId)) {

            List<ProcessInstanceFormValueChangeRecord> formValueChangeRecordList = processInstanceFormValueChangeRecordService

                    .list(QueryWrapper.create()     .eq(ProcessInstanceFormValueChangeRecord::getProcessInstanceId, processInstanceId)
                            .orderBy(ProcessInstanceFormValueChangeRecord::getCreateTime,true));


            for (FormItemVO formItemVO : formItemVOList) {
                Map<String, List<FormChangeRecordDto>> stringListMap = FormStrategyFactory.getStrategy(formItemVO.getType()).handValueChangeRecord(formItemVO,
                        formValueChangeRecordList);
                formChangeRecordMap.putAll(stringListMap);
            }
        }


        //查询动态表单触发的表单id集合
        Map<String, List<String>> dynamicFormRelatedFormIdList = FormUtil.getDynamicFormRelatedFormIdList(formItemVOList);


        Dict set = Dict.create()
                .set("flowId", flowId)
                .set("processName", process.getName())
                .set("processRemark", process.getRemark())
                .set("taskId", taskId)
                .set("dynamicFormRelatedFormIdList", dynamicFormRelatedFormIdList)
                .set("processInstanceId", processInstanceId)
                .set("nodeId", taskResultDto == null ? null : taskResultDto.getNodeId())
                .set("executionId", taskResultDto == null ? null : taskResultDto.getExecutionId())
                .set("formList", formItemVOList)
                .set("dynamic", dynamic)
                .set("dynamicOfRemote", dynamicOfRemote)
                .set("formChangeRecord", formChangeRecordMap)
                .set("selectStartDept", false)
                .set("startUserDeptList", new ArrayList<>());

        //如果是发起表单 选择当前发起流程的部门
        if (StrUtil.equals("start", taskDto.getFrom())) {
            String loginIdAsString = UserUtil.getCurrentUserId();
            UserDto userDto = ApiStrategyFactory.getStrategy().getUser(loginIdAsString, null);
            List<String> deptIdList = userDto.getDeptIdList();

            List<DeptDto> deptList = ApiStrategyFactory.getStrategy().getDeptList(deptIdList);

            //说明是重新发起的
            if (StrUtil.isBlank(processInstanceId)) {
                set.put("startUserDeptList", deptList);
                set.put("selectStartDept", true);
            } else {
                ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceId(processInstanceId);
                String mainDeptId = processInstanceRecord.getMainDeptId();
                //找出来不同于流程的主部门id
                List<DeptDto> neDeptList =
                        deptList.stream().filter(w -> !StrUtil.equals(w.getId(), mainDeptId)).collect(Collectors.toList());
                //找出来相同的部门id 将之前流程发起的部门放在第一位
                List<DeptDto> eqDeptList =
                        deptList.stream().filter(w -> StrUtil.equals(w.getId(), mainDeptId)).collect(Collectors.toList());
                eqDeptList.addAll(neDeptList);
                set.put("startUserDeptList", eqDeptList);
                set.put("selectStartDept", true);

            }

        } else if (StrUtil.isNotBlank(processInstanceId) && StrUtil.isNotBlank(taskId) && taskResultDto.getCurrentTask()) {
            ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceId(processInstanceId);
            String mainDeptId = processInstanceRecord.getMainDeptId();
            if (StrUtil.isBlank(mainDeptId)) {
                set.put("selectStartDept", true);

                String loginIdAsString = UserUtil.getCurrentUserId();
                UserDto userDto = ApiStrategyFactory.getStrategy().getUser(loginIdAsString, null);
                List<String> deptIdList = userDto.getDeptIdList();

                List<DeptDto> deptList = ApiStrategyFactory.getStrategy().getDeptList(deptIdList);
                set.put("startUserDeptList", deptList);
            }

        }

        //如果是投票表单 需要将投票的表单传递过去
        if(taskResultDto!=null){
            Integer nodeType = taskResultDto.getNodeType();
            if (nodeType != null&&nodeType== NodeTypeEnum.VOTE.getValue().intValue()) {
                VoteNode voteNode = (VoteNode) paramDataService.getNode(flowId, taskResultDto.getNodeId()).getData();
                List<FormItemVO> formList = voteNode.getFormList();
                for (FormItemVO formItemVO : formList) {
                    //全部置为可编辑
                    FormStrategyFactory.getStrategy(formItemVO.getType()).handFormPerm(formItemVO,new HashMap<>(),
                            FlyFlowConstant.FormPermClass.EDIT,FlyFlowConstant.FormPermClass.EDIT);
                }
                set.put("voteFormList", formList);

            }

        }

        //添加表单随机数 在完成任务的时候会校验是否一致 如果不一致 说明别人先提交了 需要重新刷新页面提交
        String randomedString = RandomUtil.randomString(32);
        set.put("randomId", randomedString);
        if(StrUtil.isNotBlank(processInstanceId)) {
            stringRedisTemplate.opsForValue().set(StrUtil.format(FlyFlowConstant.VariableKey.PROCESSINSTANCE_TASK_RANDOM_ID, processInstanceId), randomedString,
                    Duration.ofDays(1));
        }

        //存入缓存--用来解决动态表单第一次变化的的数据对比
        Map paramMap=new HashMap();
        for (FormItemVO formItemVO : formItemVOList) {
            Object formMapValue = FormStrategyFactory.getStrategy(formItemVO.getType()).getFormMapValue(formItemVO);
            paramMap.put(formItemVO.getId(),formMapValue);
        }
//        String rediskey = StrUtil.format(FlyFlowConstant.RedisKeyClass.DYNAMIC_FORM_KEY, flowId, randomedString);
//
//        stringRedisTemplate.opsForValue().set(rediskey, JsonUtil.toJSONString(paramMap), Duration.ofDays(2));

        return R.success(set);
    }

    /**
     * 动态表单
     *
     * @param queryFormListParamVo
     * @return
     */
    @Override
    public R<Map<String, Object>> dynamicFormList(DynamicFormListParamVo queryFormListParamVo) {
        String flowId = queryFormListParamVo.getFlowId();
        String processInstanceId = queryFormListParamVo.getProcessInstanceId();
        String taskId = queryFormListParamVo.getTaskId();
        String ccId = queryFormListParamVo.getCcId();
        String randomId = queryFormListParamVo.getRandomId();
        String userId = UserUtil.getCurrentUserId();
        String nodeId = queryFormListParamVo.getNodeId();

        if (StrUtil.isBlank(flowId) && StrUtil.isNotBlank(processInstanceId)) {
            ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceId(processInstanceId);
            flowId = processInstanceRecord.getFlowId();
        }


        Process process = processService.getByFlowId(flowId);
        if (process == null) {
            return R.fail("流程不存在");
        }
        List<FormItemVO> formItemVOList = queryFormListParamVo.getFormItemVOList();
        if (StrUtil.isNotBlank(ccId) || (StrUtil.isBlank(taskId) && StrUtil.isNotBlank(processInstanceId))) {
            //抄送页面 或者不是任务页面
            return R.success(Dict.create().set("afterFormIndex", -1).set("formList", formItemVOList));

        }
        //判断是否是当前待办任务页面
        if (StrUtil.isNotBlank(taskId)) {
            TaskResultDto taskResultDto = CoreHttpUtil.queryTask(taskId, userId).getData();
            if (!taskResultDto.getCurrentTask()) {
                //不是当前待办任务
                return R.success(Dict.create().set("afterFormIndex", -1).set("formList", formItemVOList));

            }
        }
        Map<String, Object> paramMap = queryFormListParamVo.getParamMap();

        DynamicFormListParamVo.PageChangeData pageChangeData = queryFormListParamVo.getPageChangeData();
        DynamicFormIndexVo diffFormValueIndex = new DynamicFormIndexVo(pageChangeData.getForm().getFormIndex(),
                pageChangeData.getLayoutIndex()<0?null:pageChangeData.getLayoutIndex()
                , pageChangeData.getForm().getId(), CollUtil.isEmpty(pageChangeData.getParentFormIdArray())?null:
                pageChangeData.getParentFormIdArray().get(pageChangeData.getParentFormIdArray().size()-1));


        log.info("动态表单当前变化的值的顺序索引：{}", JsonUtil.toJSONString(diffFormValueIndex));


        //当前节点配置的默认权限
        Map<String, String> formPerms =null;
        {


                Node node =
                        paramDataService.getNode(flowId,
                                StrUtil.blankToDefault(nodeId,FlyFlowConstant.VariableKey.START_NODE)).getData();
                if (node instanceof RootNode) {
                    RootNode rootNode = (RootNode) node;
                    formPerms = rootNode.getFormPerms();
                }

                if (node instanceof SuperUserNode) {
                    SuperUserNode rootNode = (SuperUserNode) node;
                    formPerms = rootNode.getFormPerms();
                }

        }
        handleDynamicForm(process.getProcess(), paramMap, formItemVOList, flowId, processInstanceId,
                taskId, diffFormValueIndex.getFormIndex(), diffFormValueIndex.getLayoutArrayIndex(), randomId,formPerms);


        //找出所有的小于等于变化的表单id的表单列表
        List<String> lessThanFormIdList = new ArrayList<>();
        if (diffFormValueIndex.getFormIndex() >= 0) {
            for (FormItemVO formItemVO : formItemVOList) {

                Map<String, Integer> formIndexMap =
                        FormStrategyFactory.getStrategy(formItemVO.getType()).getFormIndex(formItemVO);
                for (Map.Entry<String, Integer> entry : formIndexMap.entrySet()) {
                    if(entry.getValue()==null){
                        continue;
                    }
                    if (entry.getValue() <= diffFormValueIndex.getFormIndex()) {
                        lessThanFormIdList.add(entry.getKey());
                    }
                }


            }
        }

        //存入缓存
        for (FormItemVO formItemVO : formItemVOList) {
            Object formMapValue = FormStrategyFactory.getStrategy(formItemVO.getType()).getFormMapValue(formItemVO);
            paramMap.put(formItemVO.getId(),formMapValue);
        }


        log.info("动态表单渲染后的数据:{}",JsonUtil.toJSONString(formItemVOList));
        return R.success(Dict.create()
                .set("afterFormIndex", diffFormValueIndex.getFormIndex())
                .set("lessThanFormIdList", lessThanFormIdList)
                .set("diffFormInfo", diffFormValueIndex)
                .set("pageChangeData", pageChangeData)
                .set("requestTime", queryFormListParamVo.getRequestTime())
                .set("formList", formItemVOList));
    }

    /**
     * 处理动态表单
     *
     * @param paramMap
     * @param formItemVOList
     * @param flowId
     * @param processInstanceId
     * @param randomId
     */
    private void handleDynamicForm(String process, Map<String, Object> paramMap,
                                   List<FormItemVO> formItemVOList, String flowId, String processInstanceId,
                                   String taskId,
                                   int afterFormIndex, Integer layoutFormIndex,
                                   String randomId,Map<String, String> formPerms) {

        Node node = JsonUtil.parseObject(process, Node.class);

        RootNode rootNode = (RootNode) node;

        HttpSetting dynamicFormConfig = rootNode.getDynamicFormConfig();
        if (dynamicFormConfig == null || dynamicFormConfig.getEnable() == null ||
                !dynamicFormConfig.getEnable() || StrUtil.isBlank(dynamicFormConfig.getUrl())) {


            //查看本地是否配置了
            for (FormItemVO formItemVO : formItemVOList) {

                FormUtil.handPageDynamicFormData(formItemVO, processInstanceId, paramMap, afterFormIndex,
                        layoutFormIndex, randomId,formPerms);

            }

            return;
        }


        if (StrUtil.isNotBlank(taskId)) {
            String userId = UserUtil.getCurrentUserId();


            R<TaskResultDto> r = CoreHttpUtil.queryTask(taskId, userId);

            TaskResultDto taskResultDto = r.getData();

            if (!taskResultDto.getCurrentTask()) {
                return;
            }

        } else if (StrUtil.isNotBlank(processInstanceId)) {
            //没有任务id 只有流程实例id 说明是我的发起
            return;
        }
        Map<String, Object> pmap = new HashMap<>();
        if (StrUtil.isNotBlank(processInstanceId)) {
            //先处理流程变量
            Map<String, Object> data = CoreHttpUtil.queryProcessInstanceVariables(processInstanceId).getData();
            pmap.putAll(data);
        } else {
            String userId = UserUtil.getCurrentUserId();
            UserDto user = ApiStrategyFactory.getStrategy().getUser(userId, null);
            NodeUser rootUser = NodeUser.builder().id(userId).name(user.getName()).type(NodeUserTypeEnum.USER.getValue()).build();
            pmap.put(FlyFlowConstant.VariableKey.STARTER_USER, CollUtil.newArrayList(rootUser));

        }
        pmap.putAll(paramMap);
        String result = HttpUtil.flowExtensionHttpRequest(dynamicFormConfig,
                pmap,
                flowId,
                processInstanceId, null, null, null, TenantUtil.get(), null, null, null);
        if (StrUtil.isBlank(result)) {
            throw new BusinessException("网络请求异常");
        }
        //返回值
        Map<Object, Object> jsonObject = JsonUtil.parseObject(result);
        if (jsonObject.isEmpty()) {
            return;
        }
        //动态表单配置项
        List<HttpSettingData> resultConfigList = dynamicFormConfig.getResult();

        FormUtil.handleRemoteUrlDynamicFormData(formItemVOList, resultConfigList, jsonObject);


    }


    private List<FormItemVO> getCCFormList(String ccId) {

        ProcessInstanceCopy processCopy = processCopyService.getById(ccId);
        String processInstanceId = processCopy.getProcessInstanceId();

        String flowId = processCopy.getFlowId();
        Process oaForms = processService.getByFlowId(flowId);

        //获取流程实例中最新的变量
        Map<String, Object> variableMap = CoreHttpUtil.queryProcessInstanceVariables(processInstanceId).getData();

        String nodeId = processCopy.getNodeId();


        String data = paramDataService.getParamValue(flowId, nodeId, TenantUtil.get()).getData();
        Node node = JsonUtil.parseObject(data, Node.class);

        CopyNode copyNode = (CopyNode) node;

        Map<String, String> formPerms = copyNode.getFormPerms();


        String formItemString = oaForms.getFormItemsPc();
//        boolean mobile = ThreadLocalUtil.getUserAgent().isMobile();
//        if (mobile) {
//            formItemString = oaForms.getFormItems();
//        }
        List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItemString, FormItemVO.class);
        for (FormItemVO formItemVO : formItemVOList) {


            FormStrategy strategy = FormStrategyFactory.getStrategy(formItemVO.getType());
            strategy.handFormPerm(formItemVO, formPerms, FlyFlowConstant.FormPermClass.HIDE,
                    FlyFlowConstant.FormPermClass.READ);



            //处理表单值
            strategy.handFormValue(formItemVO, variableMap);

            //处理表单空值显示--主要是数字等特殊表单 如果是空字符串 要处理成null
            strategy.handleFormBlankValue(formItemVO, variableMap);

            //处理表单是否是空值
            strategy.markFormIsBlank(formItemVO);


        }
        return formItemVOList;
    }


    /**
     * 我发起的流程表单
     *
     * @param processInstanceId
     * @return
     */
    private List<FormItemVO> getStartedProcessInstanceFormList(String processInstanceId) {


        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceId(processInstanceId);


        String flowId = processInstanceRecord.getFlowId();
        Process oaForms = processService.getByFlowId(flowId);


        //发起人变量数据
        Map<String, Object> variableMap = CoreHttpUtil.queryProcessInstanceVariables(processInstanceId).getData();
        //发起人表单权限
        String process = oaForms.getProcess();
        Node nodeDto = JsonUtil.parseObject(process, Node.class);
        Map<String, String> formPerms1 = null;

        if (nodeDto instanceof RootNode) {
            RootNode rootNode = (RootNode) nodeDto;
            formPerms1 = rootNode.getFormPerms();
        }

        if (nodeDto instanceof SuperUserNode) {
            SuperUserNode rootNode = (SuperUserNode) nodeDto;
            formPerms1 = rootNode.getFormPerms();
        }


        String formItemString = oaForms.getFormItemsPc();
//        boolean mobile = ThreadLocalUtil.getUserAgent().isMobile();
//        if (mobile) {
//            formItemString = oaForms.getFormItems();
//        }
        List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItemString, FormItemVO.class);
        for (FormItemVO formItemVO : formItemVOList) {

            FormStrategy strategy = FormStrategyFactory.getStrategy(formItemVO.getType());
            strategy.handFormPerm(formItemVO, formPerms1, FlyFlowConstant.FormPermClass.READ, FlyFlowConstant.FormPermClass.READ);

            //处理表单值
            strategy.handFormValue(formItemVO, variableMap);

            //处理表单空值显示
            strategy.handleFormBlankValue(formItemVO, variableMap);


            strategy.markFormIsBlank(formItemVO);


        }
        return formItemVOList;
    }

    /**
     * 查询任务表单列表
     *
     * @param taskId
     * @return
     */
    private List<FormItemVO> getTaskFormList(String taskId) {


        String userId = UserUtil.getCurrentUserId();


        R<TaskResultDto> r = CoreHttpUtil.queryTask(taskId, userId);

        TaskResultDto taskResultDto = r.getData();

        String flowId = taskResultDto.getFlowId();

        String processInstanceId = taskResultDto.getProcessInstanceId();
        Process oaForms = processService.getByFlowId(flowId);


        //变量
        Map<String, Object> paramMap = taskResultDto.getVariableAll();
        Boolean currentTask = taskResultDto.getCurrentTask();
        if (!currentTask) {
            Map<String, Object> map = CoreHttpUtil.queryProcessInstanceVariables(taskResultDto.getProcessInstanceId()).getData();
            paramMap.putAll(map);

        }


        //当前节点数据
        String nodeId = taskResultDto.getNodeId();
        if (StrUtil.startWith(nodeId, FlyFlowConstant.VariableKey.START_NODE)) {
            nodeId = FlyFlowConstant.VariableKey.START_NODE;
        }

        Node node = paramDataService.getNode(flowId, nodeId).getData();
        Map<String, String> formPerms = null;

        if (node instanceof RootNode) {
            RootNode rootNode = (RootNode) node;
            formPerms = rootNode.getFormPerms();
        }

        if (node instanceof SuperUserNode) {
            SuperUserNode rootNode = (SuperUserNode) node;
            formPerms = rootNode.getFormPerms();
        }


        String formItemString = oaForms.getFormItemsPc();
//        boolean mobile = ThreadLocalUtil.getUserAgent().isMobile();
//        if (mobile) {
//            formItemString = oaForms.getFormItems();
//        }
        // 数据表单集合
        Map<String,FormItemVO> dataFormMap= new HashMap<>();
        {

            //此处先去查询动态表单配置下的最新数据
            R<String> rs = paramDataService.getParamValue(FlyFlowConstant.VariableKey.PROCESSINSTANCE_FORM,
                    processInstanceId,
                    TenantUtil.get());

            if(rs.isOk()) {

                //找出受影响的动态表单上级id集合
                Map<String,List<String>> relatedFormIdList = new HashMap<>();

                List<FormItemVO> formItemVOList = JsonUtil.parseArray(rs.getData(), FormItemVO.class);
                for (FormItemVO formItemVO : formItemVOList) {
                    FormStrategy strategy = FormStrategyFactory.getStrategy(formItemVO.getType());
                    strategy.putDataFormToMap(formItemVO, dataFormMap);
                    strategy.handleDynamicParentFormId(formItemVO,relatedFormIdList);
                }
                //只有受影响的才会被修改权限

                StringRedisTemplate stringRedisTemplate = SpringUtil.getBean(StringRedisTemplate.class);
                Map<Object, Object> entries = stringRedisTemplate.opsForHash().entries(StrUtil.format(DYNAMIC_CHANGE_PERM_KEY,
                        processInstanceId));
                for (Map.Entry<String, FormItemVO> entry : dataFormMap.entrySet()) {
                    String formId = entry.getKey();
                    if(relatedFormIdList.containsKey(formId)) {
                        Object o = entries.get(formId);
                        if(o!=null) {
                            formPerms.put(formId, Convert.toStr(o));
                        }
                    }
                }
            }
        }
        List<FormItemVO> formItemVOList = JsonUtil.parseArray(formItemString, FormItemVO.class);
        for (FormItemVO formItemVO : formItemVOList) {
            //已经提交的流程实例下的表单
            FormItemVO f = dataFormMap.get(formItemVO.getId());
            if (f != null) {
                BeanUtil.copyProperties(f, formItemVO);
            }

            //处理表单权限
            FormStrategy strategy = FormStrategyFactory.getStrategy(formItemVO.getType());
            strategy.handFormPerm(formItemVO, formPerms, FlyFlowConstant.FormPermClass.READ,
                    (!currentTask) ?
                            FlyFlowConstant.FormPermClass.READ :
                            null
            );
            //已经提交的流程实例下的表单
            if (f != null) {

//                FormItemVO.Props p = f.getProps();
//                //要处理大小值
//                FormItemVO.Props props = formItemVO.getProps();
//                props.setMax(p.getMax());
//                props.setMin(p.getMin());
//                //最大长度最小长度
//                props.setMaxLength(p.getMaxLength());
//                props.setMinLength(p.getMinLength());
//                //是否必填
//                formItemVO.setRequired(f.getRequired());
//                formItemVO.setPerm(f.getPerm());
//                //字典id  远程url
//                props.setDictType(p.getDictType());
//                HttpSetting remoteConfig = props.getRemoteConfig();
//                HttpSetting re = p.getRemoteConfig();
//                if (remoteConfig != null&&re!=null) {
//                    remoteConfig.setUrl(re.getUrl());
//                }

            }


            //处理表单值
            strategy.handFormValue(formItemVO, paramMap);

            //处理表单空值显示
            strategy.handleFormBlankValue(formItemVO, paramMap);

            //标记是否是空值
            strategy.markFormIsBlank(formItemVO);


        }


        return formItemVOList;

    }

    /**
     * 发起流程表单
     *
     * @param flowId
     * @param processInstanceId
     * @return
     */
    private List<FormItemVO> getStartFormList(String flowId, String processInstanceId) {


        Process oaForms = processService.getByFlowId(flowId);

        String process = oaForms.getProcess();
        String formItemString = oaForms.getFormItemsPc();
//        boolean mobile = ThreadLocalUtil.getUserAgent().isMobile();
//        if (mobile) {
//            formItemString = oaForms.getFormItems();
//        }
        Node startNode = JsonUtil.parseObject(process, Node.class);


        Map<String, String> formPerms = null;

        if (startNode instanceof RootNode) {
            RootNode rootNode = (RootNode) startNode;
            formPerms = rootNode.getFormPerms();
        }

        if (startNode instanceof SuperUserNode) {
            SuperUserNode rootNode = (SuperUserNode) startNode;
            formPerms = rootNode.getFormPerms();
        }

        List<FormItemVO> t = JsonUtil.parseArray(formItemString, FormItemVO.class);


        Map<String, Object> processParamMap = new HashMap<>();

        if (StrUtil.isNotBlank(processInstanceId)) {
            Map<String, Object> data = CoreHttpUtil.queryProcessInstanceVariables(processInstanceId).getData();
            processParamMap.putAll(data);
        }

        for (FormItemVO formItemVO : t) {
            String perm = MapUtil.getStr(formPerms, formItemVO.getId(), FlyFlowConstant.FormPermClass.EDIT);
            formItemVO.setPerm(perm);

            FormStrategyFactory.getStrategy(formItemVO.getType()).handleStartNodeForm(formItemVO, processParamMap,
                    flowId, processInstanceId, formPerms);


        }
        return t;
    }


}
