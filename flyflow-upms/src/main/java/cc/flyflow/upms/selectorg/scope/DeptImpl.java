package cc.flyflow.upms.selectorg.scope;

import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeUserTypeEnum;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.flow.node.FromOtherNodeScope;
import cc.flyflow.outer.api.dto.third.DeptDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.upms.dto.response.OrgDataVo;
import cc.flyflow.upms.dto.response.OrgSelectShowVo;
import cc.flyflow.upms.selectorg.OrgScopeStrategy;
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
@Component("selectOrgScopeDept")
@Slf4j
public class DeptImpl implements OrgScopeStrategy, InitializingBean {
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
        afterPropertiesSet(FlyFlowConstant.SelectOrgScopeTypeClass.DEPT);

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
        String rootId = ApiStrategyFactory.getStrategy().getDeptRootId();

        //限制具体部门
        List<NodeUser> options = scopeConfig.getOptions();
        List<String> deptIdList = options.stream().map(NodeUser::getId).toList();

        if (CharSequenceUtil.equals(deptId, rootId)) {
            //第一级 只显示部门列表
            List<DeptDto> deptList = ApiStrategyFactory.getStrategy().getDeptList(deptIdList);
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
            return (orgSelectShowVo);
        } else {
            //点击了某个部门了 只显示这个部门下的人员
            List<UserDto> userDtos = ApiStrategyFactory.getStrategy().searchUser(null, deptId);


            List<OrgDataVo> userVoList = new ArrayList<>();
            for (UserDto user : userDtos) {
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

            //显示》》这个部门顺序
            if (CharSequenceUtil.isNotBlank(deptId)) {
                List<DeptDto> deptList = ApiStrategyFactory.getStrategy().getDeptList(CollUtil.newArrayList(deptId));
                orgSelectShowVo.setTitleDepartments(deptList);

            }
            return (orgSelectShowVo);
        }

    }
}
