package cc.flyflow.upms.service.impl;


import cc.flyflow.upms.entity.DeptLeader;
import cc.flyflow.upms.mapper.DeptLeaderMapper;
import cc.flyflow.upms.service.ILocalDeptLeaderService;
import cc.flyflow.upms.service.ITenantClearService;
import cn.hutool.core.collection.CollUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 部门主管
 */
@Service
@Slf4j
public class LocalDeptLeaderServiceImpl extends ServiceImpl<DeptLeaderMapper, DeptLeader> implements ILocalDeptLeaderService, ITenantClearService<DeptLeader> {


    /**
     * 查询所有的主管id
     *
     * @param deptId
     * @return
     */
    @Override
    public List<String> queryLeaderIdList(String deptId) {
        List<DeptLeader> list = this.list(QueryWrapper.create().eq(DeptLeader::getDeptId, deptId));
        List<String> userIdList = list.stream().map(DeptLeader::getUserId).toList();
        return CollUtil.newArrayList(userIdList);
    }

    /**
     * 查询人员所属的部门jid
     *
     * @param userId
     * @return
     */
    @Override
    public List<String> queryDeptIdList(String userId) {
        List<DeptLeader> list = this.list(QueryWrapper.create().eq(DeptLeader::getUserId, userId));

        List<String> deptIdList = list.stream().map(DeptLeader::getDeptId).toList();
        return CollUtil.newArrayList(deptIdList);

    }
}
