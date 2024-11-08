package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.convert.DeptConvert;
import cc.flyflow.biz.entity.Dept;
import cc.flyflow.biz.entity.DeptLeader;
import cc.flyflow.biz.local.mapper.DeptMapper;
import cc.flyflow.biz.local.service.ILocalDeptLeaderService;
import cc.flyflow.biz.local.service.ILocalDeptService;
import cc.flyflow.biz.service.ITenantClearService;
import cc.flyflow.biz.vo.DeptVO;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.third.DeptDto;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.List;

import static cc.flyflow.biz.entity.table.DeptTableDef.DEPT;
import static cc.flyflow.biz.entity.table.DeptUserTableDef.DEPT_USER;

/**
 * <p>
 * 部门表 服务实现类
 * </p>
 *
 * @author xiaoge
 * @since 2023-05-05
 */
@Service
public class LocalDeptServiceImpl extends ServiceImpl<DeptMapper, Dept> implements ILocalDeptService ,
        ITenantClearService<Dept> {

    @Resource
    private ILocalDeptLeaderService deptLeaderService;

    @Resource
    private DeptConvert deptConvert;

    @PostConstruct
    public void init(){
//        List<Dept> list = this.lambdaQuery().list();
//        List<String> idList = list.stream().map(Dept::getId).collect(Collectors.toList());
//
//        //初始化10000个部门
//        for (int i = 0; i < 300; i++) {
//            String id = String.valueOf(i + 10);
//            Dept dept = new Dept();
//            dept.setId(id);
//            dept.setName("部门" + i);
//            dept.setParentId(idList.get(RandomUtil.randomInt(idList.size() - 1)));
//            dept.setSort(i);
//            this.save(dept);
//
//            idList.add(id);
//        }
    }

    /**
     * 创建部门
     *
     * @param deptVO
     * @return
     */
    @Transactional
    @Override
    public R<String> create(DeptVO deptVO) {

        this.save(deptVO);
        List<NodeUser> leaderUser = deptVO.getLeaderUser();
        if (leaderUser != null) {
            for (NodeUser nodeUser : leaderUser) {
                DeptLeader deptLeader = new DeptLeader();
                deptLeader.setDeptId(String.valueOf(deptVO.getId()));
                deptLeader.setUserId(nodeUser.getId());
                deptLeaderService.save(deptLeader);

            }
        }

        return R.success(deptVO.getId());
    }

    @Transactional
    @Override
    public R updateDept(DeptVO deptVO) {

        List<DeptDto> deptList = ApiStrategyFactory.getStrategy().loadChildDept(deptVO.getId(),null,null);


        boolean b = deptList.stream().anyMatch(w -> w.getId().equals(deptVO.getParentId()));
        if(b){
            return R.fail("当前部门的父级部门不能是当前部门或者当前部门的子级部门");
        }

        this.updateById(deptVO);

        deptLeaderService.remove(QueryWrapper.create().eq(DeptLeader::getDeptId,deptVO.getId()));

        for (NodeUser nodeUser : deptVO.getLeaderUser()) {
            DeptLeader deptLeader = new DeptLeader();
            deptLeader.setDeptId(String.valueOf(deptVO.getId()));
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
        QueryWrapper queryWrapper = QueryWrapper.create().select(DEPT.DEFAULT_COLUMNS).from(DEPT_USER.as("du"))
                .leftJoin(DEPT).as("d").on(DEPT_USER.DEPT_ID.eq(DEPT.ID))
                .where(DEPT_USER.USER_ID.eq(userId));
        List<Dept> list = this.list(queryWrapper);
       return  deptConvert.toDtoList(list);
    }
}
