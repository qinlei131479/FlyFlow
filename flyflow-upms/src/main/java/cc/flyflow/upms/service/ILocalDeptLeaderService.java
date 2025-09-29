package cc.flyflow.upms.service;

import cc.flyflow.upms.entity.DeptLeader;
import com.mybatisflex.core.service.IService;

import java.util.List;

public interface ILocalDeptLeaderService extends IService<DeptLeader> {
    /**
     * 查询所有的主管id
     *
     * @param deptId
     * @return
     */
    List<String> queryLeaderIdList(String deptId);

    /**
     * 查询人员所属的部门jid
     *
     * @param userId
     * @return
     */
    List<String> queryDeptIdList(String userId);

}
