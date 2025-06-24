package cc.flyflow.biz.strategy.selectorg.scope;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.strategy.selectorg.OrgScopeStrategy;
import cc.flyflow.biz.vo.OrgDataVo;
import cc.flyflow.biz.vo.OrgSelectShowVo;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.FromOtherNodeScope;
import cc.flyflow.common.dto.third.UserDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/11/21 9:39
 */
@Component("selectOrgScopeUser")
@Slf4j
public class UserImpl implements OrgScopeStrategy, InitializingBean {
    /**
     * Invoked by the containing {@code BeanFactory} after it has set all bean properties
     * and satisfied {@link BeanFactoryAware}, {@code ApplicationContextAware} etc.
     * <p>This method allows the bean instance to perform validation of its overall
     * configuration and final initialization when all bean properties have been set.
     *
     * @throws Exception in the event of misconfiguration (such as failure to set an
     *                   essential property) or if initialization fails for any other reason
     */
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.SelectOrgScopeTypeClass.USER);

    }

    /**
     * 构建显示对象
     *
     * @param deptId
     * @return
     */
    @Override
    public OrgSelectShowVo build(FromOtherNodeScope scopeConfig, String deptId) {


        OrgSelectShowVo orgSelectShowVo = new OrgSelectShowVo(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>());


           List<NodeUser> options = scopeConfig.getOptions();
                Set<String> userIdList = options.stream().map(NodeUser::getId).collect(Collectors.toSet());
                Map<String, UserDto> stringUserDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(userIdList, null);

                List<OrgDataVo> userVoList = new ArrayList();

                for (Map.Entry<String, UserDto> stringUserDtoEntry : stringUserDtoMap.entrySet()) {
                    UserDto user = stringUserDtoEntry.getValue();

                    OrgDataVo orgTreeDataVo = new OrgDataVo();
                    orgTreeDataVo.setId(user.getId());
                    orgTreeDataVo.setName(user.getName());
                    orgTreeDataVo.setType(NodeUserTypeEnum.USER.getValue());
                    orgTreeDataVo.setSelected(false);
                    orgTreeDataVo.setStatus(user.getStatus());
                    orgTreeDataVo.setAvatar(user.getAvatarUrl());
                    userVoList.add(orgTreeDataVo);

                }
                orgSelectShowVo.setEmployees(userVoList);



        return orgSelectShowVo;
    }
}
