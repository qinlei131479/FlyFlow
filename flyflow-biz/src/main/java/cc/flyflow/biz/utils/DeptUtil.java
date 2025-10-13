package cc.flyflow.biz.utils;

import cc.flyflow.outer.api.dto.third.DeptDto;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class DeptUtil {


    /**
     * 根据当前部门id，向上查找所有的部门
     *
     * @param deptId
     * @param allDeptList
     * @return 返回包括自己部门在内的所有父级部门
     */
    public static List<DeptDto> selectParentByDept(String deptId, List<DeptDto> allDeptList) {
        List<DeptDto> list = new ArrayList<>();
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
        List<DeptDto> list = new ArrayList<>();
        list.add(allDeptList.stream().filter(w -> w.getId().equals(deptId)).findFirst().orElse(null));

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

    /**
     * 给所有指定的部门 标记层级
     *
     * @param allDeptList 所有的部门
     * @param pId         初始部门
     * @param level       层级
     * @return
     */
    public static Map<String, Integer> markLevel(List<DeptDto> allDeptList, String pId, int level) {

        Map<String, Integer> map = new HashMap<>();

        boolean parentMatch = allDeptList.stream().anyMatch(w -> CharSequenceUtil.equals(w.getId(), pId));
        if (parentMatch) {
            map.put(pId, level);
        }

        List<DeptDto> collect = allDeptList.stream().filter(w -> w.getParentId().equals(pId)).toList();
        for (DeptDto deptDto : collect) {
            Map<String, Integer> m = markLevel(allDeptList, deptDto.getId(), parentMatch ? (level + 1) : level);
            map.putAll(m);

        }

        return map;
    }

}
