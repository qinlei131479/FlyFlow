package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.entity.AgentUser;
import cc.flyflow.biz.local.service.ILocalAgentUserService;
import cc.flyflow.biz.mapper.AgentUserMapper;
import cc.flyflow.biz.service.IAgentUserBizService;
import cc.flyflow.biz.vo.agent_user.AgentUserCreateParam;
import cc.flyflow.biz.vo.agent_user.AgentUserEditParam;
import cc.flyflow.biz.vo.agent_user.AgentUserQueryListParam;
import cc.flyflow.biz.vo.agent_user.AgentUserQueryListResult;
import cc.flyflow.common.constants.StatusEnum;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.third.PageResultDto;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @className: AgentUserBizServiceImpl
 * @author: zhj
 * @date: 2025/7/18 21:38
 * @Version: 1.0
 * @description:
 */
@Service
@Slf4j
public class AgentUserBizServiceImpl extends ServiceImpl<AgentUserMapper, AgentUser> implements IAgentUserBizService {

    @Resource
    private ILocalAgentUserService agentUserService;

    /**
     * 查询代理用户列表
     *
     * @param param
     * @return
     */
    @Override
    public R<PageResultDto<AgentUserQueryListResult>> queryList(AgentUserQueryListParam param) {
        Page<AgentUser> page = agentUserService.queryChain()
                .orderBy(AgentUser::getUpdateTime, false)
                .page(new Page<>(param.getPageNum(), param.getPageSize()));
        List<AgentUser> records = page.getRecords();
        long totalRow = page.getTotalRow();

        if (CollUtil.isEmpty(records)) {
            return R.success(new PageResultDto<>(totalRow, new ArrayList<>()));
        }

        Set<String> uidSet = records.stream().map(AgentUser::getUserId).collect(Collectors.toSet());
        Set<String> tuidSet = records.stream().map(AgentUser::getTargetUserId).collect(Collectors.toSet());
        uidSet.addAll(tuidSet);

        Map<String, UserDto> userDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(uidSet, null);

        List<AgentUserQueryListResult> resultList = new ArrayList<>();
        for (AgentUser record : records) {
            AgentUserQueryListResult result = new AgentUserQueryListResult();
            result.setStatus(record.getStatus());
            result.setUserId(record.getUserId());

            UserDto userDto = userDtoMap.get(record.getUserId());
            UserDto targetUserDto = userDtoMap.get(record.getTargetUserId());

            result.setUserName(userDto.getName());
            result.setTargetUserId(record.getTargetUserId());
            result.setTargetUserName(targetUserDto.getName());
            result.setStartDate(record.getStartDate());
            result.setEndDate(record.getEndDate());
            result.setId(record.getId());

            result.setUserContent(JsonUtil.parseArray(record.getUserContent(), NodeUser.class));
            result.setTargetUserContent(JsonUtil.parseArray(record.getTargetUserContent(), NodeUser.class));
            result.setDateRange(CollUtil.newArrayList(DateUtil.formatDateTime(record.getStartDate()),DateUtil.formatDateTime(record.getEndDate())));

            resultList.add(result);
        }

        return R.success(new PageResultDto<>(totalRow, resultList));

    }

    /**
     * 创建代理人
     *
     * @param agentUserCreateParam
     * @return
     */
    @Override
    public R create(AgentUserCreateParam agentUserCreateParam) {

        NodeUser nodeUser = agentUserCreateParam.getUserContent().get(0);
        NodeUser targetNodeUser = agentUserCreateParam.getTargetUserContent().get(0);
        List<String> dateRange = agentUserCreateParam.getDateRange();

        AgentUser agentUser = new AgentUser();
        agentUser.setUserId(nodeUser.getId());
        agentUser.setTargetUserId(targetNodeUser.getId());
        agentUser.setStartDate(DateUtil.parseDateTime(dateRange.get(0)));
        agentUser.setEndDate(DateUtil.parseDateTime(dateRange.get(1)));
        agentUser.setStatus(agentUserCreateParam.getStatus());

        //校验数据
        if(StrUtil.equals(agentUser.getUserId(),agentUser.getTargetUserId())){
            return R.fail("代理人和被代理人不能一致");
        }
        //只有启用的采用校验
        if (agentUser.getStatus() == StatusEnum.ENABLE.getValue()) {
            boolean exists = agentUserService.queryChain()
                    .eq(AgentUser::getUserId, nodeUser.getId())
                    .eq(AgentUser::getStatus, StatusEnum.ENABLE.getValue())
                    .le(AgentUser::getStartDate, agentUser.getEndDate())
                    .ge(AgentUser::getEndDate, agentUser.getStartDate())
                    .exists();
            if(exists){
                return R.fail("被代理人在该代理时间内已经有启用的配置了，请勿重复配置");
            }
        }


        agentUser.setUserContent(JsonUtil.toJSONString(agentUserCreateParam.getUserContent()));
        agentUser.setTargetUserContent(JsonUtil.toJSONString(agentUserCreateParam.getTargetUserContent()));


        agentUserService.save(agentUser);

        return R.success();
    }

    /**
     * 修改代理人
     *
     * @param agentUserEditParam
     * @return
     */
    @Override
    public R edit(AgentUserEditParam agentUserEditParam) {
        NodeUser nodeUser = agentUserEditParam.getUserContent().get(0);
        NodeUser targetNodeUser = agentUserEditParam.getTargetUserContent().get(0);
        List<String> dateRange = agentUserEditParam.getDateRange();

        AgentUser agentUser = agentUserService.getById(agentUserEditParam.getId());
        if (agentUser == null) {
            return R.fail("代理用户不存在");
        }

        if(!StrUtil.equals(agentUser.getUserId(), nodeUser.getId())){
            return R.fail("不能修改被代理人");
        }

        agentUser.setTargetUserId(targetNodeUser.getId());
        agentUser.setStartDate(DateUtil.parseDateTime(dateRange.get(0)));
        agentUser.setEndDate(DateUtil.parseDateTime(dateRange.get(1)));
        agentUser.setStatus(agentUserEditParam.getStatus());

        //校验数据
        if(StrUtil.equals(agentUser.getUserId(),agentUser.getTargetUserId())){
            return R.fail("代理人和被代理人不能一致");
        }
        //只有启用的采用校验
        if (agentUser.getStatus() == StatusEnum.ENABLE.getValue()) {
            boolean exists = agentUserService.queryChain()
                    .eq(AgentUser::getUserId, nodeUser.getId())
                    .ne(AgentUser::getId, agentUserEditParam.getId())
                    .eq(AgentUser::getStatus, StatusEnum.ENABLE.getValue())
                    .le(AgentUser::getStartDate, agentUser.getEndDate())
                    .ge(AgentUser::getEndDate, agentUser.getStartDate())
                    .exists();
            if(exists){
                return R.fail("被代理人在该代理时间内已经有启用的配置了，请勿重复配置");
            }
        }


        agentUser.setTargetUserContent(JsonUtil.toJSONString(agentUserEditParam.getTargetUserContent()));


        agentUserService.updateById(agentUser);

        return R.success();
    }

    /**
     * 删除
     *
     * @param id
     * @return
     */
    @Override
    public R delete(String id) {
        agentUserService.removeById(id);
        return R.success();
    }
}
