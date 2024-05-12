package cc.flyflow.biz.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cc.flyflow.common.dto.third.DeptDto;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DeptUtil {

    public static List<String> queryRootIdList(String deptId, List<DeptDto> deptList){
        if(StrUtil.isBlank(deptId)||StrUtil.equals(deptId,"0")){
            return new ArrayList<>();
        }
        List<String> list=new ArrayList<>();
        DeptDto oaDepartments = deptList.stream().filter(w -> w.getId().equals(deptId)).findFirst().get();
        String parentId = oaDepartments.getParentId();
        list.add(deptId);
        List<String> integers = queryRootIdList(parentId, deptList);
        list.addAll(integers);
        return list;
    }



    /**
     * 根据当前部门id，向上查找所有的部门
     *
     * @param deptId
     * @param allDeptList
     * @return 返回包括自己部门在内的所有父级部门
     */
    public static List<DeptDto> selectParentByDept(String deptId, List<DeptDto> allDeptList) {
        List<DeptDto> list=new ArrayList<>();
        DeptDto dept = allDeptList.stream().filter(w -> w.getId().equals(deptId)).findAny().orElse(null);
        if (dept == null || dept.getParentId() == null) {
            return list;
        }
        String parentId = dept.getParentId();
        List<DeptDto> depts = selectParentByDept(parentId, allDeptList);
        list.add(dept);
        list.addAll(depts);
        return list;

    }

    /**
     * 根据当前部门id，向下查找所有的部门
     *
     * @param deptId
     * @param allDeptList
     * @return 返回包括自己部门在内的所有子级部门
     */
    public static List<DeptDto> selectChildrenByDept(String deptId, List<DeptDto> allDeptList) {
        List<DeptDto> list=new ArrayList<>();
        list.add(allDeptList.stream().filter(w->w.getId().equals(deptId)).findFirst().get());

        List<DeptDto> collect =
                allDeptList.stream().filter(w -> w.getParentId().equals(deptId)).collect(Collectors.toList());
        if (CollUtil.isEmpty(collect)) {
            return list;
        }
        for (DeptDto dept : collect) {
            List<DeptDto> depts = selectChildrenByDept(dept.getId(), allDeptList);
            list.addAll(depts);
        }
        return list;

    }

}
