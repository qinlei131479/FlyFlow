package com.cxygzl.biz.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cxygzl.biz.entity.Process;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author cxygzl
 * @since 2023-05-25
 */
public interface ProcessMapper extends BaseMapper<Process> {

    @Select("select * from  `process` where flow_id=#{flowId}")
    Process selectByFlowId(@Param("flowId") String flowId);

}
