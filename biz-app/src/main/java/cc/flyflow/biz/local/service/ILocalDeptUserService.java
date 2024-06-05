package cc.flyflow.biz.local.service;

import cc.flyflow.biz.entity.DeptUser;
import cc.flyflow.common.dto.third.DeptDto;
import com.github.yulichang.base.MPJBaseService;

import java.util.List;
import java.util.Map;

public interface ILocalDeptUserService extends MPJBaseService<DeptUser> {
    /**
     * 查询所有的用户id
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
    List<String> queryDeptIdList(String userId,String tenantId);

    /**
     * 批量查询人员部门id集合
     *
     * @param userIdList
     * @return
     */
    Map<String,List<String>> queryDeptIdList(List<String> userIdList);

    /**
     * 查询部门集合
     * @param userId
     * @return
     */
    List<DeptDto> queryDeptList(String userId);

}
