package cc.flyflow.common.utils;

import cc.flyflow.common.dto.flow.NodeUser;

import java.util.Map;

import static cc.flyflow.common.constants.ProcessInstanceConstant.VariableKey.STARTER_USER;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/5/24 9:53
 */
public class FlowUtil {

    /**
     * 获取发起人用户id
     *
     * @param execution 执行实例
     * @return
     */
    public static String getStartUserId(Map<String, Object> execution) {
        Object rootUserObj = execution.get(STARTER_USER);
        if (rootUserObj == null) {
            return null;
        }
        NodeUser rootUser = JsonUtil.parseArray(JsonUtil.toJSONString(rootUserObj), NodeUser.class).get(0);
        return rootUser.getId();
    }
}
