package com.cxygzl.core.node.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.cxygzl.common.constants.ProcessInstanceConstant;
import com.cxygzl.common.dto.flow.Node;
import com.cxygzl.common.dto.flow.NodeUser;
import com.cxygzl.common.dto.third.UserDto;
import com.cxygzl.core.node.AssignUserStrategy;
import com.cxygzl.core.utils.BizHttpUtil;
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
    public List<String> handle(Node node, NodeUser rootUser, Map<String, Object> variables, String tenantId) {

        Map<String, Object> data = BizHttpUtil.queryUserInfo(rootUser.getId(),tenantId ).getData();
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
