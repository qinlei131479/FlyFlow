package cc.flyflow.outer.api.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/5/29 10:10
 */
@NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
public class FlowCollUtil {
    /**
     * 去重唯一的列表
     *
     * @param list
     * @return
     */
    public static List<String> getUniqueList(List<String> list) {
        List<String> dataList = new ArrayList<>();
        for (String s : list) {
            if (dataList.contains(s)) {
                continue;
            }
            dataList.add(s);
        }
        return dataList;
    }

}
