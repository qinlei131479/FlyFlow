package cc.flyflow.biz.strategy.selectorg.common;

import cc.flyflow.biz.strategy.selectorg.OrgStrategy;
import cc.flyflow.biz.strategy.selectorg.OrgStrategyFactory;
import cc.flyflow.biz.vo.OrgSelectShowVo;
import cc.flyflow.common.constants.FlyFlowConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/11/21 9:39
 */
@Component("selectOrgCommonOrg")
@Slf4j
public class OrgImpl implements OrgStrategy, InitializingBean {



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
        afterPropertiesSet(FlyFlowConstant.SelectOrgType.ORG);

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



        {

            OrgSelectShowVo build = OrgStrategyFactory.getStrategy(FlyFlowConstant.SelectOrgType.USER).build(deptId);

            orgSelectShowVo.setEmployees(build.getEmployees());
        }
        OrgSelectShowVo build = OrgStrategyFactory.getStrategy(FlyFlowConstant.SelectOrgType.DEPT).build(deptId);
        orgSelectShowVo.setChildDepartments(build.getChildDepartments());
        orgSelectShowVo.setTitleDepartments(build.getTitleDepartments());


        return orgSelectShowVo;
    }
}
