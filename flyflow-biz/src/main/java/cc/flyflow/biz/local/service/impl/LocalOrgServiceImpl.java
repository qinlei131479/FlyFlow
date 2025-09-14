package cc.flyflow.biz.local.service.impl;


import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.entity.Process;
import cc.flyflow.biz.entity.*;
import cc.flyflow.biz.local.service.*;
import cc.flyflow.biz.service.IProcessService;
import cc.flyflow.biz.utils.CoreHttpUtil;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.TaskDto;
import cc.flyflow.common.dto.TodoTaskQueryParamDto;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.dto.third.PageResultDto;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.query.QueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class LocalOrgServiceImpl implements ILocalOrgService {


    @Resource
    private ILocalUserService userService;
    @Resource
    private ILocalDeptUserService deptUserService;

    @Resource
    private ILocalDeptLeaderService deptLeaderService;
    @Resource
    private ILocalDeptService deptService;

    @Resource
    private ILocalUserRoleService userRoleService;


    @Resource
    private ILocalUserLabelService userLabelService;


    @Resource
    private ILocalUserFieldDataService userFieldDataService;
    @Resource
    private ILocalUserPostService userPostService;

    @Resource
    private IProcessService processService;


    /**
     * 删除部门
     *
     * @param dept
     * @return
     */
    @Override
    public R delete(Dept dept) {
        String id = dept.getId();


        List<DeptDto> deptList = ApiStrategyFactory.getStrategy().loadChildDept(id,null,null);

        Set<String> depIdSet = deptList.stream().map(DeptDto::getId).collect(Collectors.toSet());

        Long count = deptUserService.count(QueryWrapper.create().in(DeptUser::getDeptId, depIdSet));


        if (count > 0) {
            return R.fail("当前部门下有用户，不能删除");
        }

        deptService.removeById(id);
        return R.success();
    }


    /**
     * 用户离职
     *
     * @param user
     * @return
     */
    @Transactional
    @Override
    public R delete(User user) {

        //判断是否有待办任务
        {
            TodoTaskQueryParamDto todoTaskQueryParamDto = new TodoTaskQueryParamDto();
            todoTaskQueryParamDto.setPageNum(1);
            todoTaskQueryParamDto.setPageSize(1);
            todoTaskQueryParamDto.setAssign(String.valueOf(user.getId()));

            R<PageResultDto<TaskDto>> r = CoreHttpUtil.queryTodoTask(todoTaskQueryParamDto);


            PageResultDto<TaskDto> pageResultDto = r.getData();

            Long total = pageResultDto.getTotal();
            if (total > 0) {
                return R.fail("当前用户仍有待办任务，不能离职");
            }

        }
        //判断是否是流程管理员
        {
            List<Process> processList = processService.list(QueryWrapper.create().select(Process::getFlowId,Process::getName).eq(Process::getAdminId, user.getId()));
            if (!processList.isEmpty()) {
                return R.fail(StrUtil.format("当前用户是流程[{}]的管理员，请先修改流程管理员之后才能离职", processList.stream().map(Process::getName).collect(Collectors.joining(","))));
            }
        }
        //判断是否是部门负责人
        {
            List<String> deptIdList = deptLeaderService.queryDeptIdList(String.valueOf(user.getId()));

            if (!deptIdList.isEmpty()) {
                List<Dept> deptList = deptService.list(QueryWrapper.create().in(Dept::getId, deptIdList));
                if (!deptList.isEmpty()) {
                    return R.fail(StrUtil.format("当前用户是部门[{}]的负责人，请先修改部门负责人之后才能离职", deptList.stream().map(Dept::getName).collect(Collectors.joining(","))));
                }
            }

        }


        userService.removeById(user.getId());

        //删除用户和部门的关系
        deptUserService.remove(QueryWrapper.create().eq(DeptUser::getUserId, user.getId()));
        userRoleService.remove(QueryWrapper.create().eq(UserRole::getUserId, user.getId()));
        userPostService.remove(QueryWrapper.create().eq(UserPost::getUserId, user.getId()));
        userLabelService.remove(QueryWrapper.create().eq(UserLabel::getUserId, user.getId()));
        userFieldDataService.remove(QueryWrapper.create().eq(UserFieldData::getUserId, user.getId()));


        return R.success();
    }
}
