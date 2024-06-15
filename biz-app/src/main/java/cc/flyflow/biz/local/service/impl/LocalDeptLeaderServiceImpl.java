package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.entity.DeptLeader;
import cc.flyflow.biz.local.mapper.DeptLeaderMapper;
import cc.flyflow.biz.local.service.ILocalDeptLeaderService;
import cc.flyflow.biz.service.ITenantClearService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 部门主管
 */
@Service
@Slf4j
public class LocalDeptLeaderServiceImpl extends ServiceImpl<DeptLeaderMapper,DeptLeader> implements ILocalDeptLeaderService , ITenantClearService {

    /**
     * 清理租户数据
     */
    @Override
    public void clearTenant() {
        this.lambdaUpdate().remove();
    }
    /**
     * 查询所有的主管id
     *
     * @param deptId
     * @return
     */
    @Override
    public List<String> queryLeaderIdList(String deptId) {
        return this.lambdaQuery().eq(DeptLeader::getDeptId,deptId).list().stream().map(DeptLeader::getUserId).collect(Collectors.toList());
    }

    /**
     * 查询人员所属的部门jid
     *
     * @param userId
     * @return
     */
    @Override
    public List<String> queryDeptIdList(String userId) {
        return this.lambdaQuery().eq(DeptLeader::getUserId,userId).list().stream().map(DeptLeader::getDeptId).collect(Collectors.toList());

    }
}
