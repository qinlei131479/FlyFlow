package cc.flyflow.upms.service.impl;

import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.constants.StatusEnum;
import cc.flyflow.outer.api.dto.PageQueryDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.upms.dto.request.agentuser.AgentUserCreateParam;
import cc.flyflow.upms.dto.request.agentuser.AgentUserEditParam;
import cc.flyflow.upms.dto.response.AgentUserQueryListResult;
import cc.flyflow.upms.entity.AgentUser;
import cc.flyflow.upms.mapper.AgentUserMapper;
import cc.flyflow.upms.service.IAgentUserBizService;
import cc.flyflow.upms.service.ILocalAgentUserService;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @className: AgentUserBizServiceImpl
 * @author: xiaoge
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
    public R<PageResultDto<AgentUserQueryListResult>> queryList(PageQueryDto param) {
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
        for (AgentUser agentUser : records) {
            AgentUserQueryListResult result = new AgentUserQueryListResult();
            result.setStatus(agentUser.getStatus());
            result.setUserId(agentUser.getUserId());

            UserDto userDto = userDtoMap.get(agentUser.getUserId());
            UserDto targetUserDto = userDtoMap.get(agentUser.getTargetUserId());

            result.setUserName(userDto.getName());
            result.setTargetUserId(agentUser.getTargetUserId());
            result.setTargetUserName(targetUserDto.getName());
            result.setStartDate(agentUser.getStartDate());
            result.setEndDate(agentUser.getEndDate());
            result.setId(agentUser.getId());

            result.setUserContent(JsonUtil.parseArray(agentUser.getUserContent(), NodeUser.class));
            result.setTargetUserContent(JsonUtil.parseArray(agentUser.getTargetUserContent(), NodeUser.class));
            result.setDateRange(CollUtil.newArrayList(DateUtil.formatDateTime(agentUser.getStartDate()), DateUtil.formatDateTime(agentUser.getEndDate())));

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
    public R<Object> create(AgentUserCreateParam agentUserCreateParam) {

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
        if (CharSequenceUtil.equals(agentUser.getUserId(), agentUser.getTargetUserId())) {
            return R.fail("代理人和被代理人不能一致");
        }
        //只有启用的采用校验
        if (agentUser.getStatus() == StatusEnum.ENABLE.getValue().intValue()) {
            boolean exists = agentUserService.queryChain()
                    .eq(AgentUser::getUserId, nodeUser.getId())
                    .eq(AgentUser::getStatus, StatusEnum.ENABLE.getValue())
                    .le(AgentUser::getStartDate, agentUser.getEndDate())
                    .ge(AgentUser::getEndDate, agentUser.getStartDate())
                    .exists();
            if (exists) {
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
    public R<Object> edit(AgentUserEditParam agentUserEditParam) {
        NodeUser nodeUser = agentUserEditParam.getUserContent().get(0);
        NodeUser targetNodeUser = agentUserEditParam.getTargetUserContent().get(0);
        List<String> dateRange = agentUserEditParam.getDateRange();

        AgentUser agentUser = agentUserService.getById(agentUserEditParam.getId());
        if (agentUser == null) {
            return R.fail("代理用户不存在");
        }

        if (!CharSequenceUtil.equals(agentUser.getUserId(), nodeUser.getId())) {
            return R.fail("不能修改被代理人");
        }

        agentUser.setTargetUserId(targetNodeUser.getId());
        agentUser.setStartDate(DateUtil.parseDateTime(dateRange.get(0)));
        agentUser.setEndDate(DateUtil.parseDateTime(dateRange.get(1)));
        agentUser.setStatus(agentUserEditParam.getStatus());

        //校验数据
        if (CharSequenceUtil.equals(agentUser.getUserId(), agentUser.getTargetUserId())) {
            return R.fail("代理人和被代理人不能一致");
        }
        //只有启用的采用校验
        if (agentUser.getStatus() == StatusEnum.ENABLE.getValue().intValue()) {
            boolean exists = agentUserService.queryChain()
                    .eq(AgentUser::getUserId, nodeUser.getId())
                    .ne(AgentUser::getId, agentUserEditParam.getId())
                    .eq(AgentUser::getStatus, StatusEnum.ENABLE.getValue())
                    .le(AgentUser::getStartDate, agentUser.getEndDate())
                    .ge(AgentUser::getEndDate, agentUser.getStartDate())
                    .exists();
            if (exists) {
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
    public R<Object> delete(String id) {
        agentUserService.removeById(id);
        return R.success();
    }
}
