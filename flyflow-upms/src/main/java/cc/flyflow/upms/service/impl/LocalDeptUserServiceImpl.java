package cc.flyflow.upms.service.impl;

import cc.flyflow.upms.convert.DeptConvert;
import cc.flyflow.upms.entity.DeptUser;
import cc.flyflow.upms.mapper.DeptUserMapper;
import cc.flyflow.upms.service.ILocalDeptUserService;
import cc.flyflow.upms.service.ITenantClearService;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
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
        List<String> userIdList = list.stream().map(DeptUser::getUserId).toList();
        return CollUtil.newArrayList(userIdList);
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
                .eq(DeptUser::getTenantId, tenantId, CharSequenceUtil.isNotBlank(tenantId))));

        List<String> deptIdList = list.stream().map(DeptUser::getDeptId).toList();
        return CollUtil.newArrayList(deptIdList);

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
            List<String> deptIdList = entry.getValue().stream().map(DeptUser::getDeptId).toList();
            map.put(key, deptIdList);
        }

        return map;

    }


}
