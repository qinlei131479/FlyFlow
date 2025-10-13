package cc.flyflow.upms.utils;

import cc.flyflow.upms.entity.MenuTemplate;
import cn.hutool.core.collection.CollUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @className: DataUtils
 * @author: zhj
 * @date: 2025/9/28 15:03
 * @Version: 1.0
 * @description:
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class DataUtils {

    /**
     * 根据当前菜单id，向下查找所有的菜单
     *
     * @param menuId
     * @param allMenuList
     * @return 返回包括自己在内的所有子级菜单
     */
    public static List<MenuTemplate> selectChildrenByMenu(String menuId, List<MenuTemplate> allMenuList) {
        List<MenuTemplate> list = new ArrayList<>();
        list.add(allMenuList.stream().filter(w -> w.getId().equals(menuId)).findFirst().orElse(null));

        List<MenuTemplate> collect = allMenuList.stream().filter(w -> w.getParentId().equals(menuId)).collect(Collectors.toList());
        if (CollUtil.isEmpty(collect)) {
            return list;
        }
        for (MenuTemplate dept : collect) {
            List<MenuTemplate> depts = selectChildrenByMenu(dept.getId(), allMenuList);
            list.addAll(depts);
        }
        return list;

    }

}
