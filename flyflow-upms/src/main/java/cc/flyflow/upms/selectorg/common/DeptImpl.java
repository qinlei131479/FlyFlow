package cc.flyflow.upms.selectorg.common;

import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeUserTypeEnum;
import cc.flyflow.outer.api.dto.third.DeptDto;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.upms.dto.response.OrgDataVo;
import cc.flyflow.upms.dto.response.OrgSelectShowVo;
import cc.flyflow.upms.selectorg.OrgStrategy;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @date 2024/11/21 9:39
 */
@Component("selectOrgCommonDept")
@Slf4j
public class DeptImpl implements OrgStrategy, InitializingBean {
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
        afterPropertiesSet(FlyFlowConstant.SelectOrgType.DEPT);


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


        List<DeptDto> deptList = ApiStrategyFactory.getStrategy().loadAllDept(deptId, null);

        //查询所有部门及员工
       
            List<OrgDataVo> deptVoList = new ArrayList<>();
            for (DeptDto dept : deptList) {
                OrgDataVo orgTreeDataVo = new OrgDataVo();
                orgTreeDataVo.setId(dept.getId());
                orgTreeDataVo.setName(dept.getName());
                orgTreeDataVo.setType(NodeUserTypeEnum.DEPT.getValue());
                orgTreeDataVo.setSelected(false);
                orgTreeDataVo.setStatus(dept.getStatus());
                deptVoList.add(orgTreeDataVo);
            }
            orgSelectShowVo.setChildDepartments(deptVoList);
  


        if (CharSequenceUtil.isNotBlank(deptId)) {
            List<DeptDto> deptDtos = ApiStrategyFactory.getStrategy().loadParentDept(deptId, null);
            orgSelectShowVo.setTitleDepartments(CollUtil.reverse(deptDtos));

        }

        return orgSelectShowVo;
    }
}
