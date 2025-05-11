package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.convert.ProcessInstanceCommentConvert;
import cc.flyflow.biz.entity.ProcessInstanceComment;
import cc.flyflow.biz.entity.ProcessInstanceCopy;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.mapper.ProcessInstanceCommentMapper;
import cc.flyflow.biz.service.*;
import cc.flyflow.biz.utils.UserUtil;
import cc.flyflow.biz.vo.comment.ProcessInstanceCommentParamVo;
import cc.flyflow.biz.vo.comment.ProcessInstanceCommentResultVO;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.utils.DateUtil;
import cc.flyflow.common.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ProcessInstanceCommentServiceImpl extends ServiceImpl<ProcessInstanceCommentMapper, ProcessInstanceComment>
        implements IProcessInstanceCommentService, IProcessClearService, ITenantClearService<ProcessInstanceComment> {
    @Resource
    private IProcessInstanceCopyService processInstanceCopyService;
    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;

    @Resource
    private ProcessInstanceCommentConvert commentConvert;

    /**
     * 清理流程数据
     *
     * @param uniqueId              流程唯一id
     * @param flowIdList            process表 流程id集合
     * @param processIdList         process表的注解id集合
     * @param tenantId              租户id
     * @param processInstanceIdList 流程实例id集合
     */
    @Override
    public void clearProcess(String uniqueId, List<String> flowIdList, List<String> processIdList, String tenantId, List<String> processInstanceIdList) {

        this

                .remove(QueryWrapper.create().in(ProcessInstanceComment::getFlowId, flowIdList, CollUtil.isNotEmpty(flowIdList))
                        .in(ProcessInstanceComment::getProcessInstanceId,
                                processInstanceIdList, CollUtil.isNotEmpty(processInstanceIdList))
                        .eq(ProcessInstanceComment::getTenantId, tenantId));
    }

    /**
     * 保存评论
     *
     * @param processInstanceCommentParamVo
     * @return
     */
    @Transactional
    @Override
    public R saveComment(ProcessInstanceCommentParamVo processInstanceCommentParamVo) {
        String processInstanceId = processInstanceCommentParamVo.getProcessInstanceId();
        String ccId = processInstanceCommentParamVo.getCcId();
        String flowId = null;
        if (StrUtil.isBlank(processInstanceId)) {
            if (StrUtil.isNotBlank(ccId)) {
                ProcessInstanceCopy processInstanceCopy = processInstanceCopyService.getById(ccId);
                processInstanceId = processInstanceCopy.getProcessInstanceId();
                flowId = processInstanceCopy.getFlowId();
            }
        }
        if (StrUtil.isBlank(processInstanceId)) {
            return R.fail("流程实例id不能为空");
        }
        if (StrUtil.isBlank(flowId)) {
            ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceId(processInstanceId);
            flowId = processInstanceRecord.getFlowId();
        }

        ProcessInstanceComment processInstanceComment = new ProcessInstanceComment();
        processInstanceComment.setUserId(UserUtil.getCurrentUserId());
        processInstanceComment.setParentUserId(processInstanceCommentParamVo.getParentUserId());
        processInstanceComment.setParentId(processInstanceCommentParamVo.getParentId());
        processInstanceComment.setFlowId(flowId);
        processInstanceComment.setProcessInstanceId(processInstanceId);
        processInstanceComment.setContent(processInstanceCommentParamVo.getApproveDesc());
        processInstanceComment.setImageList(JsonUtil.toJSONString(processInstanceCommentParamVo.getApproveImageList()));
        processInstanceComment.setFileList(JsonUtil.toJSONString(processInstanceCommentParamVo.getApproveFileList()));

        this.save(processInstanceComment);


        return R.success();
    }

    /**
     * 获取评论列表
     *
     * @param processInstanceId
     * @return
     */
    @Override
    public R getCommentList(String processInstanceId) {
        List<ProcessInstanceComment> list = this.queryChain().eq(ProcessInstanceComment::getProcessInstanceId, processInstanceId)
                .orderBy(ProcessInstanceComment::getCreateTime).asc().list();
        List<ProcessInstanceCommentResultVO> dtoList = commentConvert.toDtoList(list);
        if(CollUtil.isNotEmpty(dtoList)){
            Set<String> userIdSet = dtoList.stream().map(ProcessInstanceComment::getUserId).collect(Collectors.toSet());
            Set<String> parentUserIdSet = dtoList.stream().map(ProcessInstanceComment::getParentUserId).filter(StrUtil::isNotBlank).collect(Collectors.toSet());
            userIdSet.addAll(parentUserIdSet);

            Map<String, UserDto> stringUserDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(userIdSet);

            for (ProcessInstanceCommentResultVO processInstanceCommentResultVO : dtoList) {
                UserDto userDto = stringUserDtoMap.get(processInstanceCommentResultVO.getUserId());
                processInstanceCommentResultVO.setUserAvatar(userDto.getAvatarUrl());
                processInstanceCommentResultVO.setUserName(userDto.getName());
                if(StrUtil.isNotBlank(processInstanceCommentResultVO.getParentUserId())){
                    UserDto parentUserDto = stringUserDtoMap.get(processInstanceCommentResultVO.getParentUserId());
                    processInstanceCommentResultVO.setParentUserName(parentUserDto.getName());

                }

                processInstanceCommentResultVO.setShowTimeStr(DateUtil.dateShow(processInstanceCommentResultVO.getCreateTime()));

            }

        }
        return R.success(dtoList);
    }
}
