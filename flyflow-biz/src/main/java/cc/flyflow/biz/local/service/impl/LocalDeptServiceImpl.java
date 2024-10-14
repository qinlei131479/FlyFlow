package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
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
import com.github.yulichang.base.MPJBaseServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 部门表 服务实现类
 * </p>
 *
 * @author xiaoge
 * @since 2023-05-05
 */
@Service
public class LocalDeptServiceImpl extends MPJBaseServiceImpl<DeptMapper, Dept> implements ILocalDeptService , ITenantClearService {

    @Resource
    private ILocalDeptLeaderService deptLeaderService;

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
     * 清理租户数据
     */
    @Override
    public void clearTenant() {
        this.lambdaUpdate().remove();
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

        deptLeaderService.lambdaUpdate().eq(DeptLeader::getDeptId,deptVO.getId()).remove();
        for (NodeUser nodeUser : deptVO.getLeaderUser()) {
            DeptLeader deptLeader = new DeptLeader();
            deptLeader.setDeptId(String.valueOf(deptVO.getId()));
            deptLeader.setUserId(nodeUser.getId());
            deptLeaderService.save(deptLeader);

        }

        return R.success("修改成功");
    }

}
