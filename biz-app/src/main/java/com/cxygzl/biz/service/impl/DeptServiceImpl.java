package com.cxygzl.biz.service.impl;

import com.cxygzl.biz.api.ApiStrategyFactory;
import com.cxygzl.biz.entity.Dept;
import com.cxygzl.biz.entity.DeptLeader;
import com.cxygzl.biz.mapper.DeptMapper;
import com.cxygzl.biz.service.IDeptLeaderService;
import com.cxygzl.biz.service.IDeptService;
import com.cxygzl.biz.utils.DataUtil;
import com.cxygzl.biz.vo.DeptVO;
import com.cxygzl.common.dto.R;
import com.cxygzl.common.dto.flow.NodeUser;
import com.cxygzl.common.dto.third.DeptDto;
import com.github.yulichang.base.MPJBaseServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 部门表 服务实现类
 * </p>
 *
 * @author cxygzl
 * @since 2023-05-05
 */
@Service
public class DeptServiceImpl extends MPJBaseServiceImpl<DeptMapper, Dept> implements IDeptService {

    @Resource
    private IDeptLeaderService deptLeaderService;

    /**
     * 创建部门
     *
     * @param deptVO
     * @return
     */
    @Transactional
    @Override
    public R create(DeptVO deptVO) {

        this.save(deptVO);
        for (NodeUser nodeUser : deptVO.getLeaderUser()) {
            DeptLeader deptLeader = new DeptLeader();
            deptLeader.setDeptId(String.valueOf(deptVO.getId()));
            deptLeader.setUserId(nodeUser.getId());
            deptLeaderService.save(deptLeader);

        }
        return R.success();
    }

    @Transactional
    @Override
    public R updateDept(DeptVO deptVO) {
        List<DeptDto> allDept = ApiStrategyFactory.getStrategy().loadAllDept(null);

        List<DeptDto> deptList = DataUtil.selectChildrenByDept(String.valueOf(deptVO.getId()), allDept);


        boolean b = deptList.stream().anyMatch(w -> w.getId().equals(deptVO.getParentId()));
        if(b){
            return com.cxygzl.common.dto.R.fail("当前部门的父级部门不能是当前部门或者当前部门的子级部门");
        }

        this.updateById(deptVO);

        deptLeaderService.lambdaUpdate().eq(DeptLeader::getDeptId,deptVO.getId()).remove();
        for (NodeUser nodeUser : deptVO.getLeaderUser()) {
            DeptLeader deptLeader = new DeptLeader();
            deptLeader.setDeptId(String.valueOf(deptVO.getId()));
            deptLeader.setUserId(nodeUser.getId());
            deptLeaderService.save(deptLeader);

        }

        return com.cxygzl.common.dto.R.success("修改成功");
    }

}
