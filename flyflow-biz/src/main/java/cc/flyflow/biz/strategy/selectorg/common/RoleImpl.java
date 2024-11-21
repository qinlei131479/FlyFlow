package cc.flyflow.biz.strategy.selectorg.common;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.strategy.selectorg.OrgStrategy;
import cc.flyflow.biz.vo.OrgDataVo;
import cc.flyflow.biz.vo.OrgSelectShowVo;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.dto.third.RoleDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/11/21 9:39
 */
@Component("selectOrgCommonRole")
@Slf4j
public class RoleImpl implements OrgStrategy, InitializingBean {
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
                afterPropertiesSet(FlyFlowConstant.SelectOrgType.ROLE);


    }

    /**
     * 构建显示对象
     *
     * @param deptId
     * @return
     */
    @Override
    public OrgSelectShowVo build(String deptId) {

            //角色

            List<RoleDto> roleList = ApiStrategyFactory.getStrategy().loadAllRole();

            List<OrgDataVo> orgs = new LinkedList<>();

            for (RoleDto role : roleList) {
                OrgDataVo orgTreeDataVo = new OrgDataVo();
                orgTreeDataVo.setId(role.getId());
                orgTreeDataVo.setName(role.getName());
                orgTreeDataVo.setStatus(role.getStatus());
                orgTreeDataVo.setType(NodeUserTypeEnum.ROLE.getValue());
                orgTreeDataVo.setSelected(false);
                orgs.add(orgTreeDataVo);
            }
            OrgSelectShowVo orgSelectShowVo = new OrgSelectShowVo(new ArrayList<>(), orgs, new ArrayList<>(), orgs, new ArrayList<>());


            return orgSelectShowVo;
    }
}
