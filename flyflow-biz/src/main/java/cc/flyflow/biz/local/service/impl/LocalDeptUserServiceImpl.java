package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.entity.Dept;
import cc.flyflow.biz.entity.DeptUser;
import cc.flyflow.biz.local.mapper.DeptUserMapper;
import cc.flyflow.biz.local.service.ILocalDeptUserService;
import cc.flyflow.biz.service.ITenantClearService;
import cc.flyflow.common.dto.third.DeptDto;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.github.yulichang.base.MPJBaseServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 部门主管
 */
@Service
@Slf4j
public class LocalDeptUserServiceImpl extends MPJBaseServiceImpl<DeptUserMapper, DeptUser> implements ILocalDeptUserService, ITenantClearService {

    /**
     * 清理租户数据
     */
    @Override
    public void clearTenant() {
        this.lambdaUpdate().remove();
    }
    /**
     * 查询所有的用户id
     *
     * @param deptId
     * @return
     */
    @Override
    public List<String> queryUserIdList(String deptId) {
        return this.lambdaQuery().eq(DeptUser::getDeptId, deptId).list().stream().map(DeptUser::getUserId).collect(Collectors.toList());
    }

    /**
     * 查询人员所属的部门jid
     *
     * @param userId
     * @param tenantId
     * @return
     */
    @Override
    public List<String> queryDeptIdList(String userId, String tenantId) {
        return this.lambdaQuery()
                .eq(DeptUser::getUserId, userId)
                .eq(StrUtil.isNotBlank(tenantId), DeptUser::getTenantId, tenantId)
                .list().stream().map(DeptUser::getDeptId).collect(Collectors.toList());

    }

    /**
     * 批量查询人员部门id集合
     *
     * @param userIdList
     * @return
     */
    @Override
    public Map<String, List<String>> queryDeptIdList(List<String> userIdList) {
        if (CollUtil.isEmpty(userIdList)) {
            return new HashMap<>();
        }
        List<DeptUser> list = this.lambdaQuery().in(DeptUser::getUserId, userIdList).list();

        Map<String, List<DeptUser>> collect = list.stream().collect(Collectors.groupingBy(DeptUser::getUserId));

        Map<String, List<String>> map = new HashMap<>();
        for (Map.Entry<String, List<DeptUser>> entry : collect.entrySet()) {
            String key = entry.getKey();
            List<String> deptIdList = entry.getValue().stream().map(DeptUser::getDeptId).collect(Collectors.toList());
            map.put(key, deptIdList);
        }

        return map;

    }

    /**
     * 查询部门集合
     *
     * @param userId
     * @return
     */
    @Override
    public List<DeptDto> queryDeptList(String userId) {

        MPJLambdaWrapper<DeptUser> lambdaQueryWrapper = new MPJLambdaWrapper<DeptUser>()
                .selectAll(Dept.class)
                .leftJoin(Dept.class, Dept::getId, DeptUser::getDeptId)
                .eq(DeptUser::getUserId, userId);
        List<Dept> deptList = this.selectJoinList(Dept.class, lambdaQueryWrapper);
        List<DeptDto> deptDtoList = BeanUtil.copyToList(deptList, DeptDto.class);

        return deptDtoList;
    }
}
