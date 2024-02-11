package com.cxygzl.biz.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.cxygzl.biz.api.ApiStrategyFactory;
import com.cxygzl.biz.entity.Process;
import com.cxygzl.biz.entity.*;
import com.cxygzl.biz.service.*;
import com.cxygzl.biz.utils.CoreHttpUtil;
import com.cxygzl.biz.utils.DbUtil;
import com.cxygzl.biz.vo.FormGroupVo;
import com.cxygzl.common.constants.NodeUserTypeEnum;
import com.cxygzl.common.dto.ClearProcessParamDto;
import com.cxygzl.common.dto.FlowSettingDto;
import com.cxygzl.common.dto.R;
import com.cxygzl.common.dto.third.UserDto;
import com.cxygzl.common.utils.JsonUtil;
import com.cxygzl.common.utils.TenantUtil;
import lombok.extern.slf4j.Slf4j;
import org.anyline.service.AnylineService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CombinationGroupServiceImpl implements ICombinationGroupService {
    @Resource
    private IProcessGroupService processGroupService;

    @Resource
    private IUserService userService;

    @Resource
    private IProcessMainService processMainService;

    @Resource
    private IProcessService processService;
    @Resource
    public AnylineService anylineService;
    @Resource
    private IProcessStarterService processStarterService;


    @Resource
    private IMessageService messageService;

    @Resource
    private IProcessFormService processFormService;
    @Resource
    private IProcessInstanceAssignUserRecordService processInstanceAssignUserRecordService;
    @Resource
    private IProcessInstanceCopyService processInstanceCopyService;
    @Resource
    private IProcessInstanceExecutionService processInstanceExecutionService;
    @Resource
    private IProcessInstanceNodeRecordService processInstanceNodeRecordService;
    @Resource
    private IProcessInstanceOperRecordService processInstanceOperRecordService;
    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;
    @Resource
    private IProcessInstanceUserCopyService processInstanceUserCopyService;
    @Resource
    private IProcessSubProcessService processSubProcessService;
    /**
     * 查询表单组包含流程
     *
     * @param hidden
     * @return 表单组数据
     */
    @Override
    public R<List<FormGroupVo>> listGroupWithProcess(Boolean hidden) {

        List<FormGroupVo> formGroupVos = new LinkedList<>();

        List<ProcessGroup> processGroupList = processGroupService.lambdaQuery()
                .eq(ProcessGroup::getTenantId, TenantUtil.get())
                .orderByDesc(ProcessGroup::getSort).list();

        processGroupList.forEach(group -> {
            FormGroupVo formGroupVo = FormGroupVo.builder()
                    .id((group.getId()))
                    .name(group.getGroupName())
                    .items(new LinkedList<>())
                    .build();
            formGroupVos.add(formGroupVo);

            List<Process> processList = processService.lambdaQuery()
                    .eq(Process::getGroupId, group.getId())
                    .eq(Process::getTenantId, TenantUtil.get())
                    .eq(hidden != null, Process::getHidden, hidden)
                    .eq(Process::getStop, false)
                    .orderByAsc(Process::getSort).orderByDesc(Process::getCreateTime).list();

            processList.forEach(process -> {


                formGroupVo.getItems().add(FormGroupVo.FlowVo.builder()
                        .flowId(process.getFlowId())
                        .rangeShow(process.getRangeShow())
                        .name(process.getName())
                        .logo(process.getLogo())
                        .remark(process.getRemark())
                        .stop(process.getStop())
                        .uniqueId(process.getUniqueId())
                        .updated(process.getUpdateTime())
                        .build());
            });
        });
        return com.cxygzl.common.dto.R.success(formGroupVos);
    }

    /**
     * 查询流程组和主流程
     *
     * @return
     */
    @Override
    public R<List<FormGroupVo>> listGroupWithProcessMain() {

        List<FormGroupVo> formGroupVos = new LinkedList<>();

        List<ProcessGroup> processGroupList = processGroupService.lambdaQuery()

                .eq(ProcessGroup::getTenantId, TenantUtil.get())
                .orderByDesc(ProcessGroup::getSort).list();

        processGroupList.forEach(group -> {
            FormGroupVo formGroupVo = FormGroupVo.builder()
                    .id((group.getId()))
                    .name(group.getGroupName())
                    .items(new LinkedList<>())
                    .build();
            formGroupVos.add(formGroupVo);

            List<ProcessMain> processMainList = processMainService.lambdaQuery()
                    .eq(ProcessMain::getTenantId, TenantUtil.get())
                    .eq(ProcessMain::getGroupId, group.getId())
                    .eq(ProcessMain::getTenantId, TenantUtil.get())
                    .orderByAsc(ProcessMain::getSort).orderByDesc(ProcessMain::getCreateTime).list();

            processMainList.forEach(processMain -> {

                List<Process> processList = processService.lambdaQuery()

                        .eq(Process::getUniqueId, processMain.getUniqueId())
                        .eq(Process::getTenantId, TenantUtil.get())
                        .eq(Process::getHidden
                                , false).orderByDesc(Process::getUpdateTime).list();
                Process process = null;
                {
                    process = processList.stream().filter(w -> !w.getStop()).findAny().orElse(null);
                    if (process == null) {
                        process = processList.get(0);
                    }
                }

                String settings = process.getSettings();
                FlowSettingDto flowSettingDto = JsonUtil.parseObject(settings, FlowSettingDto.class);
                Boolean dbRecordEnable = false;

                if (flowSettingDto != null) {
                    FlowSettingDto.DbRecord dbRecord = flowSettingDto.getDbRecord();


                    if (dbRecord != null) {
                        dbRecordEnable = dbRecord.getEnable();
                    }

                } else {
                    log.info("流程设置为空:{}", process.getFlowId());
                }

                formGroupVo.getItems().add(FormGroupVo.FlowVo.builder()
                        .flowId(process.getFlowId())
                        .uniqueId(process.getUniqueId())
                        .rangeShow(processMain.getRangeShow())
                        .name(processMain.getName())
                        .remark(process.getRemark())
                        .logo(processMain.getLogo())
                        .dbRecordEnable(dbRecordEnable)
                        .stop(process.getStop())
                        .uniqueId(processMain.getUniqueId())
                        .updated(processMain.getUpdateTime())
                        .build());
            });
        });
        return com.cxygzl.common.dto.R.success(formGroupVos);
    }

    /**
     * 查询所有我可以发起的表单组
     *
     * @return
     */
    @Override
    public R<List<FormGroupVo>> listCurrentUserStartGroup() {


        String userId = StpUtil.getLoginIdAsString();

        UserDto user = ApiStrategyFactory.getStrategy().getUser(userId);

        List<FormGroupVo> formGroupVos = new LinkedList<>();

        List<ProcessGroup> processGroupList = processGroupService.lambdaQuery()
                .eq(ProcessGroup::getTenantId, TenantUtil.get())
                .orderByDesc(ProcessGroup::getSort).list();

        processGroupList.forEach(group -> {
            FormGroupVo formGroupVo = FormGroupVo.builder()
                    .id((group.getId()))
                    .name(group.getGroupName())
                    .items(new LinkedList<>())
                    .build();
            formGroupVos.add(formGroupVo);

            List<Process> processList = processService.lambdaQuery()
                    .eq(Process::getTenantId, TenantUtil.get())
                    .eq(Process::getGroupId, group.getId())
                    .eq(Process::getHidden, false)
                    .eq(Process::getStop, false)
                    .orderByAsc(Process::getSort).list();

            Map<Long, Boolean> existMap = new HashMap<>();

            if (!processList.isEmpty()) {
                List<Long> idList = processList.stream().map(w -> w.getId()).collect(Collectors.toList());
                //查询发起人集合
                List<ProcessStarter> processStarterList = processStarterService.lambdaQuery()
                        .eq(ProcessStarter::getTenantId, TenantUtil.get())
                        .in(ProcessStarter::getProcessId, idList).list();
                Map<Long, List<ProcessStarter>> groupmap = processStarterList.stream().collect(Collectors.groupingBy(ProcessStarter::getProcessId));

                for (Process process : processList) {
                    List<ProcessStarter> processStarters = groupmap.get(process.getId());
                    if (processStarters == null) {
                        existMap.put(process.getId(), true);
                        continue;
                    }
                    boolean match =
                            processStarters.stream().anyMatch(w -> w.getTypeId().equals(userId) && w.getType().equals(NodeUserTypeEnum.USER.getKey()));
                    if (match) {
                        existMap.put(process.getId(), true);
                        continue;
                    }
                    Set<String> deptIdSet =
                            processStarters.stream().filter(w -> w.getType().equals(NodeUserTypeEnum.DEPT.getKey())).map(w -> w.getTypeId()).collect(Collectors.toSet());

                    existMap.put(process.getId(), deptIdSet.contains(user.getDeptId()));


                }

            }


            processList.forEach(process -> {

                if (!existMap.get(process.getId())) {
                    return;
                }

                formGroupVo.getItems().add(FormGroupVo.FlowVo.builder()
                        .flowId(process.getFlowId())
                        .uniqueId(process.getUniqueId())
                        .name(process.getName())
                        .logo(process.getLogo())
                        .remark(process.getRemark())
                        .stop(process.getStop())
                        .updated(process.getUpdateTime())
                        .build());
            });
        });
        return com.cxygzl.common.dto.R.success(formGroupVos);
    }

    /**
     * 删除主流程
     *
     * @param uniqueId
     * @return
     */
    @Transactional
    @Override
    public R deleteProcessMain(String uniqueId) {
        processMainService.lambdaUpdate()
                .eq(ProcessMain::getUniqueId, uniqueId)
                .eq(ProcessMain::getTenantId, TenantUtil.get())
                .remove();
        processService.lambdaUpdate().set(Process::getHidden, true)
                .eq(Process::getHidden, false)
                .eq(Process::getUniqueId, uniqueId)
                .eq(Process::getTenantId, TenantUtil.get())
                .update(new Process());
        return R.success();
    }

    /**
     * 清理所有流程
     *
     * @param uniqueId 流程唯一id
     * @return
     */
    @Transactional
    @Override
    public R clear(String uniqueId) {

        String tenantId = TenantUtil.get();
        List<Process> processList = processService.lambdaQuery()
                .eq(Process::getUniqueId, uniqueId)
                .eq(Process::getTenantId, tenantId)
                .list();
        if(CollUtil.isEmpty(processList)){
            return R.success();
        }
        List<String> flowIdList = processList.stream().map(Process::getFlowId).collect(Collectors.toList());
        List<Long> processIdList = processList.stream().map(BaseEntity::getId).collect(Collectors.toList());


        Map<String, IClearService> serviceMap = SpringUtil.getBeansOfType(IClearService.class);
        for (Map.Entry<String, IClearService> entry : serviceMap.entrySet()) {
            entry.getValue().clearProcess(uniqueId,flowIdList,processIdList,tenantId);
        }

        String userId = StpUtil.getLoginIdAsString();
        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(userId);
        //删除报表
        DbUtil.dropTable(uniqueId);


        //清理flowable
        ClearProcessParamDto clearProcessParamDto = new ClearProcessParamDto();
        clearProcessParamDto.setFlowIdList(flowIdList);
        clearProcessParamDto.setUserId(userId);
        clearProcessParamDto.setUserName(userDto.getName());


        R r = CoreHttpUtil.clearProcess(clearProcessParamDto);
        if(!r.isOk()){
            throw new RuntimeException("清理流程失败");
        }

        return R.success();
    }
}
