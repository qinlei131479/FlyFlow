package cc.flyflow.inner.api.utils;

import cc.flyflow.outer.api.dto.FlowSettingDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.flow.HttpSetting;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.PROCESS_DEFINE_UNIQUE_ID;
import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.STARTER_USER;

/**
 * @author zhj
 * @version 1.0
 * @date 2024/5/24 9:53
 */
@NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
@Slf4j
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

    /**
     * 获取业务唯一id 流程定义的
     *
     * @param paramMap
     * @return
     */
    public static String getBizDefineUniqueId(Map<String, Object> paramMap) {
        return MapUtil.getStr(paramMap, PROCESS_DEFINE_UNIQUE_ID);
    }


    /**
     * 前置检查
     *
     * @param flowId
     * @return
     */
    public static R<Object> frontCheck(String flowId, Map<String, Object> paramMap, FlowSettingDto flowSettingDto,
                                       String processInstanceId, String nodeId) {
        //前置检查

        if (flowSettingDto != null) {
            HttpSetting frontCheck = flowSettingDto.getFrontCheck();
            if (frontCheck != null && frontCheck.getEnable()) {

                log.info("开始调用接口前置校验：flowId--{}  paramMap---{} flowSettingDto---{}", flowId,
                        JsonUtil.toJSONString(paramMap), JsonUtil.toJSONString(flowSettingDto));
                String result = HttpUtil.flowExtensionHttpRequest(
                        new HttpUtil.ExtensionHttpRequestParams(frontCheck, paramMap, flowId, processInstanceId, null, null, null, TenantUtil.get(), nodeId, null, getBizDefineUniqueId(paramMap), null, null));


                if (CharSequenceUtil.isNotBlank(result)) {
                    return JsonUtil.parseObject(result, new JsonUtil.TypeReference<R<Object>>() {
                    });
                } else {
                    return R.fail("网络连接异常");
                }

            }
        }
        return R.success();
    }

}
