package cc.flyflow.common.sync.api.biz;

import cc.flyflow.common.dto.R;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/16 8:29
 */
public interface DeptSyncEventApi {
    /**
     * 创建部门
     *
     * @param deptId       部门id
     * @param deptName     部门名称
     * @param parentDeptId 上级部门id
     * @return
     */
    R createDept(String deptId, String deptName, String parentDeptId);

    /**
     * 删除部门
     *
     * @param deptId
     * @return
     */
    R deleteDept(String deptId);

    /**
     * 修改了部门
     *
     * @param deptId
     * @param leaderUserIdList
     * @param deptName
     * @param parentDeptId
     * @return
     */
    R modifyDept(String deptId, List<String> leaderUserIdList, String deptName, String parentDeptId);

}
