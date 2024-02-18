package com.cxygzl.core.utils;

import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.runtime.Execution;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: 执行工具类
 * @date 2024/2/18 15:54
 */
public class ExecutionUtil {
    /**
     * 根据当前的执行id查询到根的所有执行id
     *
     * @param executionId 当前的执行id
     * @return 根的所有执行id
     */
    public static List<String> getExecutionIdListToRoot(String executionId) {

        List<String> list = new ArrayList<>();

        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);
        Execution execution = runtimeService.createExecutionQuery().executionId(executionId).singleResult();
        if (execution == null) {
            return list;
        }
        String executionParentId = execution.getParentId();
        if(StrUtil.isBlank(executionParentId)){
            return list;
        }
        list.add(executionParentId);
        //递归查询
        List<String> executionIdListToRoot = getExecutionIdListToRoot(executionParentId);
        list.addAll(executionIdListToRoot);

        return list;
    }

}
