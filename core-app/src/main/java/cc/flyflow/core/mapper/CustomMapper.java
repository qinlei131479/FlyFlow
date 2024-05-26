package cc.flyflow.core.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/5/19 19:40
 */
@Mapper
public interface CustomMapper {


    /**
     * 查询已办的流程id列表
     * @param pageIndex
     * @param pageCount
     * @param userId 人员
     * @param tenantId 租户id
     * @param flowIdList 流程id集合
     * @param statusList 状态集合
     * @return
     */
    List<String> queryCompletedProcessInstanceIdList(@Param("pageIndex") int pageIndex, @Param("pageCount") int pageCount,
                                                     @Param("userId") String userId,
                                                     @Param("tenantId") String tenantId,
                                                     @Param("flowIdList") List<String> flowIdList,
                                                     @Param("statusList") List<Integer> statusList
                                                     );

    /**
     * 查询已办的流程数量
     * @param userId
     * @param tenantId
     * @param flowIdList
     * @param statusList
     * @return
     */
    Long queryCompletedProcessInstanceIdCount(@Param("userId") String userId,
                                              @Param("tenantId") String tenantId,
                                              @Param("flowIdList") List<String> flowIdList,
                                              @Param("statusList") List<Integer> statusList
                                              );

}
