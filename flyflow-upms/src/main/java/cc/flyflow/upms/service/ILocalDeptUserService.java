package cc.flyflow.upms.service;

import cc.flyflow.upms.entity.DeptUser;
import com.mybatisflex.core.service.IService;

import java.util.List;
import java.util.Map;

public interface ILocalDeptUserService extends IService<DeptUser> {
    /**
     * 查询所有的用户id
     *
     * @param deptId
     * @return
     */
    List<String> queryUserIdList(String deptId);

    /**
     * 查询人员所属的部门jid
     *
     * @param userId
     * @param tenantId
     * @return
     */
    List<String> queryDeptIdList(String userId, String tenantId);

    /**
     * 批量查询人员部门id集合
     *
     * @param userIdList
     * @return
     */
    Map<String, List<String>> queryDeptIdList(List<String> userIdList);


}
