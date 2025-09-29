package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.convert.ProcessInstanceCommentConvert;
import cc.flyflow.biz.entity.ProcessInstanceComment;
import cc.flyflow.biz.entity.ProcessInstanceCopy;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.mapper.ProcessInstanceCommentMapper;
import cc.flyflow.biz.middle.MessageAsyncHandler;
import cc.flyflow.biz.service.IProcessClearService;
import cc.flyflow.biz.service.IProcessInstanceCommentService;
import cc.flyflow.biz.service.IProcessInstanceCopyService;
import cc.flyflow.biz.service.IProcessInstanceRecordService;
import cc.flyflow.biz.vo.comment.ProcessInstanceCommentParamVo;
import cc.flyflow.biz.vo.comment.ProcessInstanceCommentResultVO;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.inner.api.utils.UserUtil;
import cc.flyflow.outer.api.constants.MessageTypeEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.MessageDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.utils.DateUtil;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class ProcessInstanceCommentServiceImpl extends ServiceImpl<ProcessInstanceCommentMapper, ProcessInstanceComment>
        implements IProcessInstanceCommentService, IProcessClearService {
    @Resource
    private IProcessInstanceCopyService processInstanceCopyService;
    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;

    @Resource
    private ProcessInstanceCommentConvert commentConvert;

    @Resource
    private MessageAsyncHandler messageAsyncHandler;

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
        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getByProcessInstanceIdWithoutLargeData(processInstanceId, null);

        if (StrUtil.isBlank(flowId)) {
            flowId = processInstanceRecord.getFlowId();
        }
        ProcessInstanceComment parentComment = null;
        if (StrUtil.isNotBlank(processInstanceCommentParamVo.getParentId())) {
            parentComment = TenantManager.withoutTenantCondition(() -> this.queryChain()
                    .eq(ProcessInstanceComment::getId, processInstanceCommentParamVo.getParentId())
                    .eq(ProcessInstanceComment::getProcessTenantId, processInstanceRecord.getTenantId())
                    .eq(ProcessInstanceComment::getProcessInstanceId, processInstanceRecord.getProcessInstanceId()).one());
        }

        ProcessInstanceComment processInstanceComment = new ProcessInstanceComment();
        processInstanceComment.setUserId(UserUtil.getCurrentUserId());
        processInstanceComment.setParentId(processInstanceCommentParamVo.getParentId());
        processInstanceComment.setParentUserId(processInstanceCommentParamVo.getParentUserId());
        processInstanceComment.setParentUserTenantId(parentComment == null ? null : parentComment.getTenantId());
        processInstanceComment.setParentId(processInstanceCommentParamVo.getParentId());
        processInstanceComment.setFlowId(flowId);
        processInstanceComment.setProcessTenantId(processInstanceRecord.getTenantId());
        processInstanceComment.setProcessInstanceId(processInstanceId);
        processInstanceComment.setContent(processInstanceCommentParamVo.getApproveDesc());
        processInstanceComment.setImageList(JsonUtil.toJSONString(processInstanceCommentParamVo.getApproveImageList()));
        processInstanceComment.setFileList(JsonUtil.toJSONString(processInstanceCommentParamVo.getApproveFileList()));

        this.save(processInstanceComment);

        //发送消息
        MessageDto messageDto = new MessageDto();
        messageDto.setType(MessageTypeEnum.PROCESS_COMMENT.getValue());
        messageDto.setReaded(false);
        messageDto.setUserId(processInstanceRecord.getUserId());
        messageDto.setBizUniqueId(processInstanceComment.getProcessInstanceId());
//        messageDto.setParam();
//        messageDto.setContent();
//        messageDto.setTitle();
        messageDto.setFlowId(processInstanceComment.getFlowId());
        messageDto.setProcessInstanceId(processInstanceComment.getProcessInstanceId());
        messageDto.setTenantId(processInstanceRecord.getTenantId());
        messageDto.setProcessTenantId(processInstanceRecord.getTenantId());
        messageDto.setStartUserId(processInstanceComment.getUserId());
//        messageDto.setStartUserName();
//        messageDto.setGroupName();
//        messageDto.setFlowName();
        messageDto.setCurrentUserId(processInstanceComment.getUserId());
        messageDto.setCurrentUserTenantId(TenantUtil.get());
        messageDto.setRemark(processInstanceComment.getContent());

        messageAsyncHandler.handleMessageToSend(messageDto);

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
        List<ProcessInstanceComment> list = TenantManager.withoutTenantCondition(() -> this.queryChain().eq(ProcessInstanceComment::getProcessInstanceId, processInstanceId)
                .orderBy(ProcessInstanceComment::getCreateTime).asc().list());
        List<ProcessInstanceCommentResultVO> dtoList = commentConvert.toDtoList(list);
        if (CollUtil.isNotEmpty(dtoList)) {
            for (ProcessInstanceCommentResultVO processInstanceCommentResultVO : dtoList) {
                UserDto userDto = ApiStrategyFactory.getStrategy().getUser(processInstanceCommentResultVO.getUserId(), processInstanceCommentResultVO.getTenantId());
                processInstanceCommentResultVO.setUserAvatar(userDto.getAvatarUrl());
                processInstanceCommentResultVO.setUserName(userDto.getName());
                if (StrUtil.isNotBlank(processInstanceCommentResultVO.getParentUserId())) {
                    UserDto parentUserDto = ApiStrategyFactory.getStrategy().getUser(processInstanceCommentResultVO.getParentUserId(), processInstanceCommentResultVO.getParentUserTenantId());
                    processInstanceCommentResultVO.setParentUserName(parentUserDto.getName());
                }

                processInstanceCommentResultVO.setShowTimeStr(DateUtil.dateShow(processInstanceCommentResultVO.getCreateTime()));

            }

        }
        return R.success(dtoList);
    }
}
