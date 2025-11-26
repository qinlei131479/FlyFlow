package cc.flyflow.inner.api.api.upms;

import cc.flyflow.outer.api.dto.third.DeptDto;

import java.util.List;

/**
 * @className: DeptApi
 * @author: xiaoge
 * @date: 2025/9/28 11:16
 * @Version: 1.0
 * @description:
 */
public interface DeptApi {
    /**
     * 查询下级的部门 包括本部门
     *
     * @param deptId   部门id
     * @param level    指定的层级
     * @param maxLevel 最大层级
     * @return
     */
    List<DeptDto> loadChildDept(String deptId, Integer level, Integer maxLevel);

    /**
     * 根据父级id获取所有的部门
     * 若父级id为空 则获取所有的部门
     *
     * @param parentDeptId 父级id
     * @param tenantId
     * @return
     */
    List<DeptDto> loadAllDept(String parentDeptId, String tenantId);

    /**
     * 查询上级部门 包含当前查询的部门
     *
     * @param deptId
     * @param tenantId
     * @return
     */
    List<DeptDto> loadParentDept(String deptId, String tenantId);

    /**
     * 批量查询下级部门
     *
     * @param deptIdList
     * @return
     */
    List<DeptDto> batchLoadChildDept(List<String> deptIdList);

    /**
     * 批量获取部门集合
     *
     * @param deptIdList 部门id集合
     * @return
     */
    List<DeptDto> getDeptList(List<String> deptIdList);
}
