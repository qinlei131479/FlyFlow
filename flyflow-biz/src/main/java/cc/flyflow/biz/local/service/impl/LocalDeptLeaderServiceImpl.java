package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.entity.DeptLeader;
import cc.flyflow.biz.local.mapper.DeptLeaderMapper;
import cc.flyflow.biz.local.service.ILocalDeptLeaderService;
import cc.flyflow.biz.service.ITenantClearService;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 部门主管
 */
@Service
@Slf4j
public class LocalDeptLeaderServiceImpl extends ServiceImpl<DeptLeaderMapper,DeptLeader> implements ILocalDeptLeaderService , ITenantClearService<DeptLeader> {


    /**
     * 查询所有的主管id
     *
     * @param deptId
     * @return
     */
    @Override
    public List<String> queryLeaderIdList(String deptId) {
        List<DeptLeader> list = this.list(QueryWrapper.create().eq(DeptLeader::getDeptId, deptId));
        return list.stream().map(DeptLeader::getUserId).collect(Collectors.toList());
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

        return list.stream().map(DeptLeader::getDeptId).collect(Collectors.toList());

    }
}
