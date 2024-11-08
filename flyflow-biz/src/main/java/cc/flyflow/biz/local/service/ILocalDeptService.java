package cc.flyflow.biz.local.service;

import cc.flyflow.biz.entity.Dept;
import cc.flyflow.biz.vo.DeptVO;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.DeptDto;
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
    R<String> create(DeptVO deptVO);

    /**
     * 修改部门
     *
     * @param deptVO
     * @return
     */
    R updateDept(DeptVO deptVO);

    /**
     * 查询部门集合
     * @param userId
     * @return
     */
    List<DeptDto> queryDeptList(String userId);


}
