package cc.flyflow.outer.api.sync.api.biz;

import cc.flyflow.outer.api.dto.R;

import java.util.List;

/**
 * @author xiaoge
 * @version 1.0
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
    R<Object> createDept(String deptId, String deptName, String parentDeptId);

    /**
     * 删除部门
     *
     * @param deptId
     * @return
     */
    R<Object> deleteDept(String deptId);

    /**
     * 修改了部门
     *
     * @param deptId
     * @param leaderUserIdList
     * @param deptName
     * @param parentDeptId
     * @return
     */
    R<Object> modifyDept(String deptId, List<String> leaderUserIdList, String deptName, String parentDeptId);

}
