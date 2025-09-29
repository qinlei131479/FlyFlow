package cc.flyflow.biz.service;

import java.util.List;

public interface IProcessClearService {
    /**
     * 清理流程数据
     *
     * @param uniqueId              流程唯一id
     * @param flowIdList            process表 流程id集合
     * @param processIdList         process表的注解id集合
     * @param tenantId              租户id
     * @param processInstanceIdList 流程实例id集合
     */
    void clearProcess(String uniqueId, List<String> flowIdList, List<String> processIdList, String tenantId,
                      List<String> processInstanceIdList);

}
