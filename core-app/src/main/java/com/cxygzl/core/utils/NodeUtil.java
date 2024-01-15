package com.cxygzl.core.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.cxygzl.common.constants.ProcessInstanceConstant;
import com.cxygzl.common.dto.flow.Node;
import com.cxygzl.core.node.NodeDataStoreFactory;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.repository.ProcessDefinition;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Slf4j
public class NodeUtil {

    public static String getFlowId(String processDefinitionId,String tenantId) {
        RepositoryService repositoryService = SpringUtil.getBean(RepositoryService.class);


        ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
                .processDefinitionId(processDefinitionId)
                .processDefinitionTenantId(tenantId)
                .singleResult();


        return processDefinition.getKey();
    }

    /**
     * 获取流程实例唯一id
     *
     * @param nodeId
     * @param flowId
     * @param processInstanceId
     * @param tenantId
     * @return
     */
    public static String getFlowUniqueId(String nodeId, String flowId, String processInstanceId,String tenantId) {

        String redisKey = StrUtil.format("flow_unique_id_{}", processInstanceId);

        RedisTemplate redisTemplate = SpringUtil.getBean("redisTemplate", RedisTemplate.class);

        Set<ZSetOperations.TypedTuple<String>> set = redisTemplate.opsForZSet().rangeByScoreWithScores(redisKey,
                Long.MIN_VALUE,
                Long.MAX_VALUE);


        List<SortFlowUniqueId> f=new ArrayList<>();

        for (ZSetOperations.TypedTuple<String> t : set) {
            Double score = t.getScore();
            String value = t.getValue();
            if(StrUtil.startWith(value,nodeId)||StrUtil.startWith(value, ProcessInstanceConstant.VariableKey.STARTER)){

                SortFlowUniqueId sortFlowUniqueId=new SortFlowUniqueId(nodeId,StrUtil.subAfter(value,"||||",true),
                        score);
                f.add(sortFlowUniqueId);

            }

        }



        Node rootNode = NodeDataStoreFactory.getInstance().getNode(flowId,
                ProcessInstanceConstant.VariableKey.STARTER, tenantId);
        List<Node> parentNodeUntilRoot = com.cxygzl.common.utils.NodeUtil.getParentNodeUntilRoot(rootNode, nodeId);
        for (Node n : parentNodeUntilRoot) {
            for (ZSetOperations.TypedTuple<String> t : set) {
                Double score = t.getScore();
                String value = t.getValue();
                if(StrUtil.startWith(value,n.getId())){
                    SortFlowUniqueId sortFlowUniqueId=new SortFlowUniqueId(n.getId(),StrUtil.subAfter(value,"||||",true),

                            score);
                    f.add(sortFlowUniqueId);
                    break;
                }
            }

        }
        CollUtil.sort(f, new Comparator<SortFlowUniqueId>() {
            @Override
            public int compare(SortFlowUniqueId o1, SortFlowUniqueId o2) {
                return o2.getScore().compareTo(o1.getScore());
            }
        });
        return f.get(0).getFlowUniqueId();
    }

    @AllArgsConstructor
    @Data
    private static class SortFlowUniqueId{
        private String nodeId;

        private String flowUniqueId;

        private Double score;
    }

}
