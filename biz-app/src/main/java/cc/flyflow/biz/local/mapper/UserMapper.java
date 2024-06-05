package cc.flyflow.biz.local.mapper;

import cc.flyflow.biz.entity.User;
import com.github.yulichang.base.MPJBaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 * 用户表 Mapper 接口
 * </p>
 *
 * @author xiaoge
 * @since 2023-05-05
 */
public interface UserMapper extends MPJBaseMapper<User> {
    /**
     * 根据手机号查询租户id列表
     * @param phone 手机号
     * @return
     */
    @Select("select tenant_id from  user where phone=#{phone}")
    List<String> queryTenantListByPhone(@Param("phone") String phone);

}
