package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.entity.ProcessInstanceUserCopy;
import cc.flyflow.biz.mapper.ProcessInstanceUserCopyMapper;
import cc.flyflow.biz.service.IProcessClearService;
import cc.flyflow.biz.service.IProcessInstanceRecordService;
import cc.flyflow.biz.service.IProcessInstanceUserCopyService;
import cc.flyflow.biz.service.IProcessService;
import cc.flyflow.biz.utils.UserUtil;
import cc.flyflow.biz.vo.ProcessDataQueryVO;
import cc.flyflow.biz.vo.ProcessInstanceCopyVo;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.PageResultDto;
import cc.flyflow.common.dto.third.UserDto;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.base.MPJBaseServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ProcessInstanceUserCopyServiceImpl extends MPJBaseServiceImpl<ProcessInstanceUserCopyMapper,
        ProcessInstanceUserCopy> implements IProcessInstanceUserCopyService, IProcessClearService {

    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;
    @Resource
    private IProcessService processService;
    /**
     * 查询抄送给我的(根据实例id去重)
     *
     * @param pageDto
     * @return
     */
    @Override
    public R queryMineCCProcessInstance(ProcessDataQueryVO pageDto) {

        List<String> uniqueIdList = pageDto.getUniqueIdList();
        List<String> flowIdList = new ArrayList<>();
        if(CollUtil.isNotEmpty(uniqueIdList)){
            List<String> data = processService.getAllRelatedFlowIdByUniqueIdList(uniqueIdList).getData();
            flowIdList.addAll(data);
        }


        String userId = UserUtil.getCurrentUserId();

        MPJLambdaWrapper<ProcessInstanceUserCopy> lambdaQueryWrapper = new MPJLambdaWrapper<ProcessInstanceUserCopy>()
                .selectAll(ProcessInstanceUserCopy.class)
                .selectAs(ProcessInstanceRecord::getCreateTime,ProcessInstanceCopyVo::getStartTime)
                .selectAs(ProcessInstanceRecord::getStatus,ProcessInstanceCopyVo::getProcessInstanceStatus)
                .selectAs(ProcessInstanceRecord::getResult,ProcessInstanceCopyVo::getProcessInstanceResult)
                .eq(ProcessInstanceUserCopy::getUserId, userId)
                .in(CollUtil.isNotEmpty(flowIdList), ProcessInstanceUserCopy::getFlowId,
                        flowIdList)
                .orderByDesc(ProcessInstanceUserCopy::getCreateTime);

            lambdaQueryWrapper.innerJoin(ProcessInstanceRecord.class,ProcessInstanceRecord::getProcessInstanceId,
                    ProcessInstanceUserCopy::getProcessInstanceId)
                    .in( CollUtil.isNotEmpty(pageDto.getStatusList()),ProcessInstanceRecord::getStatus,pageDto.getStatusList());


        Page<ProcessInstanceCopyVo> page = this.selectJoinListPage(new Page<>(pageDto.getPageNum(), pageDto.getPageSize()),
                ProcessInstanceCopyVo.class, lambdaQueryWrapper);



        List<ProcessInstanceCopyVo> records = page.getRecords();

        if (CollUtil.isNotEmpty(records)) {

            //发起人
            Set<String> startUserIdSet = records.stream().map(ProcessInstanceCopyVo::getStartUserId).collect(Collectors.toSet());

            List<UserDto> startUserList = new ArrayList<>();

            Map<String, UserDto> stringUserDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(startUserIdSet);
            startUserList.addAll(stringUserDtoMap.values());



            //流程实例记录


            for (ProcessInstanceCopyVo record : records) {



                UserDto startUser = startUserList.stream().filter(w -> w.getId()
                        .equals(record.getStartUserId())).findAny().orElse(null);
                record.setStartUserName(startUser.getName());


            }
        }

        PageResultDto pageResultDto=new PageResultDto(page.getTotal(),records);

        return R.success(pageResultDto);
    }

    /**
     * 清理数据
     *
     * @param uniqueId              流程唯一id
     * @param flowIdList            process表 流程id集合
     * @param processIdList         process表的注解id集合
     * @param tenantId              租户id
     * @param processInstanceIdList
     */
    @Override
    public void clearProcess(String uniqueId, List<String> flowIdList, List<String> processIdList, String tenantId, List<String> processInstanceIdList) {


        this.lambdaUpdate()
                .in(CollUtil.isNotEmpty(flowIdList),ProcessInstanceUserCopy::getFlowId, flowIdList)
                .in(CollUtil.isNotEmpty(processInstanceIdList),ProcessInstanceUserCopy::getProcessInstanceId, processInstanceIdList)
                .eq(ProcessInstanceUserCopy::getTenantId, tenantId)
                .remove();

    }
}
