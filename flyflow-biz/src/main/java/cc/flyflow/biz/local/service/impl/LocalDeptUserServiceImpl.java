package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.convert.DeptConvert;
import cc.flyflow.biz.entity.DeptUser;
import cc.flyflow.biz.local.mapper.DeptUserMapper;
import cc.flyflow.biz.local.service.ILocalDeptUserService;
import cc.flyflow.biz.service.ITenantClearService;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 部门主管
 */
@Service
@Slf4j
public class LocalDeptUserServiceImpl extends ServiceImpl<DeptUserMapper, DeptUser> implements ILocalDeptUserService,
        ITenantClearService<DeptUser> {

    @Resource
    private DeptConvert deptConvert;

    /**
     * 查询所有的用户id
     *
     * @param deptId
     * @return
     */
    @Override
    public List<String> queryUserIdList(String deptId) {
        List<DeptUser> list = this.list(QueryWrapper.create().eq(DeptUser::getDeptId, deptId));
        return list.stream().map(DeptUser::getUserId).collect(Collectors.toList());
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
        List<DeptUser> list = TenantManager.withoutTenantCondition(() -> this.list(QueryWrapper.create()
                 .eq(DeptUser::getUserId, userId)
                 .eq(DeptUser::getTenantId, tenantId,StrUtil.isNotBlank(tenantId))));

        return list.stream().map(DeptUser::getDeptId).collect(Collectors.toList());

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
        List<DeptUser> list = this.list(QueryWrapper.create().in(DeptUser::getUserId, userIdList));

        Map<String, List<DeptUser>> collect = list.stream().collect(Collectors.groupingBy(DeptUser::getUserId));

        Map<String, List<String>> map = new HashMap<>();
        for (Map.Entry<String, List<DeptUser>> entry : collect.entrySet()) {
            String key = entry.getKey();
            List<String> deptIdList = entry.getValue().stream().map(DeptUser::getDeptId).collect(Collectors.toList());
            map.put(key, deptIdList);
        }

        return map;

    }



}
