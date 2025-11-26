package cc.flyflow.plugins.flowable.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.runtime.Execution;

import java.util.ArrayList;
import java.util.List;

/**
 * @author: xiaoge
 * @version 1.0
 * @description: 执行工具类
 * @date 2024/2/18 15:54
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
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
        return execution.getParentId();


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
        if (CharSequenceUtil.isBlank(executionParentId)) {
            return new ArrayList<>();
        }

        List<Execution> executionList = runtimeService.createExecutionQuery().parentId(executionParentId).list();

        List<String> collect = executionList.stream().map(Execution::getId).toList();

        return CollUtil.newArrayList(collect);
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

        List<String> collect = executionList.stream().map(Execution::getId).toList();

        return CollUtil.newArrayList(collect);
    }

}
