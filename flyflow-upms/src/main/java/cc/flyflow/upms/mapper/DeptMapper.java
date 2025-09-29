package cc.flyflow.upms.mapper;

import cc.flyflow.upms.dto.response.DbDeptInnerVO;
import cc.flyflow.upms.entity.Dept;
import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 部门表 Mapper 接口
 * </p>
 *
 * @author xiaoge
 * @since 2023-05-05
 */
public interface DeptMapper extends BaseMapper<Dept> {


    /**
     * 查询上级的部门列表 包括自己部门
     *
     * @param deptId
     * @return
     */
    List<DbDeptInnerVO> selectParentDeptList(@Param("deptId") String deptId,

                                             @Param("tenantId") String tenantId
    );

    /**
     * 查询下级部门列表，包括自己
     *
     * @param deptId
     * @return
     */
    List<DbDeptInnerVO> selectChildDeptList(@Param("deptId") String deptId, @Param("level") Integer level,
                                            @Param("maxLevel") Integer maxLevel,
                                            @Param("deptIdList") List<String> deptIdList,

                                            @Param("tenantId") String tenantId
    );

    /**
     * 查询部门列表
     *
     * @param parentDeptId
     * @return
     */
    List<DbDeptInnerVO> list(@Param("parentDeptId") String parentDeptId, @Param("tenantId") String tenantId);


}
