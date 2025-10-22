package cc.flyflow.upms.service.impl;


import cc.flyflow.inner.api.api.upms.DeptApi;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.third.DeptDto;
import cc.flyflow.upms.convert.DeptConvert;
import cc.flyflow.upms.dto.request.dept.CreateOrEditDeptParam;
import cc.flyflow.upms.entity.Dept;
import cc.flyflow.upms.entity.DeptLeader;
import cc.flyflow.upms.mapper.DeptMapper;
import cc.flyflow.upms.service.ILocalDeptLeaderService;
import cc.flyflow.upms.service.ILocalDeptService;
import cc.flyflow.upms.service.ITenantClearService;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static cc.flyflow.upms.entity.table.DeptTableDef.DEPT;
import static cc.flyflow.upms.entity.table.DeptUserTableDef.DEPT_USER;


/**
 * <p>
 * 部门表 服务实现类
 * </p>
 *
 * @author xiaoge
 * @since 2023-05-05
 */
@Service
@RequiredArgsConstructor
public class LocalDeptServiceImpl extends ServiceImpl<DeptMapper, Dept> implements ILocalDeptService,
        ITenantClearService<Dept> {

    private final DeptApi deptApi;
    @Resource
    private ILocalDeptLeaderService deptLeaderService;
    @Resource
    private DeptConvert deptConvert;

    /**
     * 创建部门
     *
     * @param deptVO
     * @return
     */
    @Transactional
    @Override
    public R<String> create(CreateOrEditDeptParam deptVO) {


        Dept entity = new Dept();
        entity.setName(deptVO.getName());
        entity.setParentId(deptVO.getParentId());
        entity.setStatus(deptVO.getStatus());
        entity.setSort(deptVO.getSort());
        entity.setId(deptVO.getId());
        entity.setTenantId(deptVO.getTenantId());


        this.save(entity);
        List<NodeUser> leaderUser = deptVO.getLeaderUser();
        if (leaderUser != null) {
            for (NodeUser nodeUser : leaderUser) {
                DeptLeader deptLeader = new DeptLeader();
                deptLeader.setDeptId(String.valueOf(entity.getId()));
                deptLeader.setUserId(nodeUser.getId());
                deptLeaderService.save(deptLeader);

            }
        }

        return R.success(entity.getId());
    }

    @Transactional
    @Override
    public R<Object> updateDept(CreateOrEditDeptParam deptVO) {

        List<DeptDto> deptList = deptApi.loadChildDept(deptVO.getId(), null, null);


        boolean b = deptList.stream().anyMatch(w -> w.getId().equals(deptVO.getParentId()));
        if (b) {
            return R.fail("当前部门的父级部门不能是当前部门或者当前部门的子级部门");
        }
        Dept entity = new Dept();
        entity.setId(deptVO.getId());
        entity.setName(deptVO.getName());
        entity.setParentId(deptVO.getParentId());
        entity.setStatus(deptVO.getStatus());
        entity.setSort(deptVO.getSort());

        this.updateById(entity);

        deptLeaderService.remove(QueryWrapper.create().eq(DeptLeader::getDeptId, deptVO.getId()));

        for (NodeUser nodeUser : deptVO.getLeaderUser()) {
            DeptLeader deptLeader = new DeptLeader();
            deptLeader.setDeptId(deptVO.getId());
            deptLeader.setUserId(nodeUser.getId());
            deptLeaderService.save(deptLeader);

        }

        return R.success("修改成功");
    }

    /**
     * 查询部门集合
     *
     * @param userId
     * @return
     */
    @Override
    public List<DeptDto> queryDeptList(String userId) {
        List<Dept> list = this.queryChain().select(DEPT.DEFAULT_COLUMNS).from(DEPT_USER.as("du"))
                .leftJoin(DEPT.as("d")).on(DEPT_USER.DEPT_ID.eq(DEPT.ID))
                .where(DEPT_USER.USER_ID.eq(userId)).list();
        return deptConvert.toDtoList(list);
    }
}
