package cc.flyflow.upms.service;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.DeptDto;
import cc.flyflow.upms.dto.request.dept.CreateOrEditDeptParam;
import cc.flyflow.upms.entity.Dept;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * <p>
 * 部门表 服务类
 * </p>
 *
 * @author xiaoge
 * @since 2023-05-05
 */
public interface ILocalDeptService extends IService<Dept> {

    /**
     * 创建部门
     *
     * @param dept
     * @return
     */
    R<String> create(CreateOrEditDeptParam deptVO);

    /**
     * 修改部门
     *
     * @param deptVO
     * @return
     */
    R<Object> updateDept(CreateOrEditDeptParam deptVO);

    /**
     * 查询部门集合
     *
     * @param userId
     * @return
     */
    List<DeptDto> queryDeptList(String userId);


}
