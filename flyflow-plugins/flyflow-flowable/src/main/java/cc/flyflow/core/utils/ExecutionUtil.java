package cc.flyflow.core.utils;

import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.runtime.Execution;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zhj
 * @version 1.0
 * @description: 执行工具类
 * @date 2024/2/18 15:54
 */
public class ExecutionUtil {
    /**
     * 查询上级的执行id
     *
     * @param executionId 当前的执行id
     * @return 上级执行id
     */
    public static String getParentExecutionId(String executionId) {
        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);
        Execution execution = runtimeService.createExecutionQuery().executionId(executionId).singleResult();
        if (execution == null) {
            return null;
        }
        String executionParentId = execution.getParentId();


        return executionParentId;
    }

    /**
     * 查询上级所有的执行id
     *
     * @param executionId
     * @return
     */
    public static List<String> getParentExecutionIdList(String executionId) {

        List<String> list = new ArrayList<>();

        String parentExecutionId = getParentExecutionId(executionId);
        if (StrUtil.isBlank(parentExecutionId)) {
            return list;
        }
        List<String> parentExecutionIdList = getParentExecutionIdList(parentExecutionId);
        list.add(parentExecutionId);
        list.addAll(parentExecutionIdList);

        return list;
    }

    /**
     * 获取同一级的所有执行id
     *
     * @param executionId 执行id
     * @return
     */
    public static List<String> getSameLevelExecutionIdList(String executionId) {

        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);
        Execution execution = runtimeService.createExecutionQuery().executionId(executionId).singleResult();
        if (execution == null) {
            return new ArrayList<>();
        }
        String executionParentId = execution.getParentId();
        if (StrUtil.isBlank(executionParentId)) {
            return new ArrayList<>();
        }

        List<Execution> executionList = runtimeService.createExecutionQuery().parentId(executionParentId).list();

        List<String> collect = executionList.stream().map(Execution::getId).collect(Collectors.toList());

        return collect;
    }

    /**
     * 获取子级执行id集合
     *
     * @param executionId
     * @return
     */
    public static List<String> getChildExecutionIdList(String executionId, String processInstanceId, String tenantId) {

        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);


        List<Execution> executionList =
                runtimeService.createExecutionQuery().processInstanceId(processInstanceId).executionTenantId(tenantId).parentId(executionId).list();

        List<String> collect = executionList.stream().map(Execution::getId).collect(Collectors.toList());

        return collect;
    }

}
