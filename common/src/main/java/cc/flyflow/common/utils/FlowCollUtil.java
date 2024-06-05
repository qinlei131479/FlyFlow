package cc.flyflow.common.utils;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/5/29 10:10
 */
public class FlowCollUtil {

    public static List<String> getUniqueList(List<String> list){
        List<String> dataList=new ArrayList<>();
        for (String s : list) {
            if(dataList.contains(s)){
                continue;
            }
            dataList.add(s);
        }
        return dataList;
    }

}
