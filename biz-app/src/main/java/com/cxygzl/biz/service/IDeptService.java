package com.cxygzl.biz.service;

import com.cxygzl.biz.entity.Dept;
import com.cxygzl.biz.vo.DeptVO;
import com.cxygzl.common.dto.R;
import com.github.yulichang.base.MPJBaseService;

/**
 * <p>
 * 部门表 服务类
 * </p>
 *
 * @author cxygzl
 * @since 2023-05-05
 */
public interface IDeptService extends MPJBaseService<Dept> {

    /**
     * 创建部门
     *
     * @param dept
     * @return
     */
    R create(DeptVO deptVO);

    /**
     * 修改部门
     *
     * @param deptVO
     * @return
     */
    R updateDept(DeptVO deptVO);




}
