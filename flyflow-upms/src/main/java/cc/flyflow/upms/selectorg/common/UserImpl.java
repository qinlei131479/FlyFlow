package cc.flyflow.upms.selectorg.common;

import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeUserTypeEnum;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.upms.dto.response.OrgDataVo;
import cc.flyflow.upms.dto.response.OrgSelectShowVo;
import cc.flyflow.upms.selectorg.OrgStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/11/21 9:39
 */
@Component("selectOrgCommonUser")
@Slf4j
public class UserImpl implements OrgStrategy, InitializingBean {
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
        afterPropertiesSet(FlyFlowConstant.SelectOrgType.USER);

    }

    /**
     * 构建显示对象
     *
     * @param deptId
     * @return
     */
    @Override
    public OrgSelectShowVo build(String deptId) {


        OrgSelectShowVo orgSelectShowVo = new OrgSelectShowVo(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>());


        List<OrgDataVo> userVoList = new ArrayList<>();


        List<UserDto> userList = ApiStrategyFactory.getStrategy().searchUser(null, deptId);

        for (UserDto user : userList) {
            OrgDataVo orgTreeDataVo = new OrgDataVo();
            orgTreeDataVo.setId(user.getId());
            orgTreeDataVo.setName(user.getName());
            orgTreeDataVo.setType(NodeUserTypeEnum.USER.getValue());
            orgTreeDataVo.setSelected(false);
            orgTreeDataVo.setStatus(user.getStatus());
            orgTreeDataVo.setAvatar(user.getAvatarUrl());
            orgTreeDataVo.setDeptId(deptId);
            userVoList.add(orgTreeDataVo);

        }
        orgSelectShowVo.setEmployees(userVoList);


        return orgSelectShowVo;
    }
}
