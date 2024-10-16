package cc.flyflow.biz.mapper;

import cc.flyflow.biz.entity.Process;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author xiaoge
 * @since 2023-05-25
 */
public interface ProcessMapper extends BaseMapper<Process> {

    Process selectByFlowId(@Param("flowId") String flowId);

}
