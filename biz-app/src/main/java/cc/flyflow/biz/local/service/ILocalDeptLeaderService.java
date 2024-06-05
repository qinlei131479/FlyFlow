package cc.flyflow.biz.local.service;

import com.baomidou.mybatisplus.extension.service.IService;
import cc.flyflow.biz.entity.DeptLeader;

import java.util.List;

public interface ILocalDeptLeaderService extends IService<DeptLeader> {
    /**
     * 查询所有的主管id
     * @param deptId
     * @return
     */
    List<String> queryLeaderIdList(String deptId);

    /**
     * 查询人员所属的部门jid
     * @param userId
     * @return
     */
    List<String> queryDeptIdList(String userId);

}
