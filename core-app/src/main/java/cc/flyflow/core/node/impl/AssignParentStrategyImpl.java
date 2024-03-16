package cc.flyflow.core.node.impl;

import cc.flyflow.core.node.AssignUserStrategy;
import cc.flyflow.core.utils.BizHttpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.third.UserDto;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 直属领导
 * @author Huijun Zhao
 * @description
 * @date 2023-07-07 13:42
 */
@Component
public class AssignParentStrategyImpl implements InitializingBean, AssignUserStrategy {
    @Override
    public List<String> handle(Node node, String rootUserId, Map<String, Object> variables, String tenantId) {

        Map<String, Object> data = BizHttpUtil.queryUserInfo(rootUserId,tenantId ).getData();
        UserDto userDto = BeanUtil.mapToBean(data, UserDto.class, true, CopyOptions.create());

        String parentId = userDto.getParentId();
        if(StrUtil.isBlank(parentId)){
            return new ArrayList<>();
        }

        return CollUtil.newArrayList(parentId);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(ProcessInstanceConstant.AssignedTypeClass.PARENT_LEADER);

    }
}
