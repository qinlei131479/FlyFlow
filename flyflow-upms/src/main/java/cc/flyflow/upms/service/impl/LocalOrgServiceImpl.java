package cc.flyflow.upms.service.impl;


import cc.flyflow.inner.api.api.upms.DeptApi;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.DeptDto;
import cc.flyflow.upms.entity.Dept;
import cc.flyflow.upms.entity.DeptUser;
import cc.flyflow.upms.service.ILocalDeptService;
import cc.flyflow.upms.service.ILocalDeptUserService;
import cc.flyflow.upms.service.ILocalOrgService;
import com.mybatisflex.core.query.QueryWrapper;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LocalOrgServiceImpl implements ILocalOrgService {


    private final DeptApi deptApi;
    @Resource
    private ILocalDeptUserService deptUserService;
    @Resource
    private ILocalDeptService deptService;

    /**
     * 删除部门
     *
     * @param dept
     * @return
     */
    @Override
    public R<Object> delete(Dept dept) {
        String id = dept.getId();


        List<DeptDto> deptList = deptApi.loadChildDept(id, null, null);

        Set<String> depIdSet = deptList.stream().map(DeptDto::getId).collect(Collectors.toSet());

        Long count = deptUserService.count(QueryWrapper.create().in(DeptUser::getDeptId, depIdSet));


        if (count > 0) {
            return R.fail("当前部门下有用户，不能删除");
        }

        deptService.removeById(id);
        return R.success();
    }


}
