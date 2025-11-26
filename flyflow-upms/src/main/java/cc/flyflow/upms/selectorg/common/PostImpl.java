package cc.flyflow.upms.selectorg.common;

import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeUserTypeEnum;
import cc.flyflow.outer.api.dto.third.PostDto;
import cc.flyflow.upms.dto.response.OrgDataVo;
import cc.flyflow.upms.dto.response.OrgSelectShowVo;
import cc.flyflow.upms.selectorg.OrgStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/11/21 9:39
 */
@Component("selectOrgCommonPost")
@Slf4j
public class PostImpl implements OrgStrategy, InitializingBean {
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
        afterPropertiesSet(FlyFlowConstant.SelectOrgType.POST);

    }

    /**
     * 构建显示对象
     *
     * @param deptId
     * @return
     */
    @Override
    public OrgSelectShowVo build(String deptId) {

        //岗位

        List<PostDto> roleList = ApiStrategyFactory.getStrategy().loadAllPost();

        List<OrgDataVo> orgs = new LinkedList<>();

        for (PostDto role : roleList) {
            OrgDataVo orgTreeDataVo = new OrgDataVo();
            orgTreeDataVo.setId(role.getId());
            orgTreeDataVo.setName(role.getName());
            orgTreeDataVo.setStatus(role.getStatus());
            orgTreeDataVo.setType(NodeUserTypeEnum.POST.getValue());
            orgTreeDataVo.setSelected(false);
            orgs.add(orgTreeDataVo);
        }
        return new OrgSelectShowVo(new ArrayList<>(), new ArrayList<>(), orgs, orgs,
                new ArrayList<>());

    }
}
