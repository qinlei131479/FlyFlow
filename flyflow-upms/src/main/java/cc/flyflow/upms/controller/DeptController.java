package cc.flyflow.upms.controller;

import cc.flyflow.outer.api.constants.ValidGroup;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.dto.request.dept.CreateOrEditDeptParam;
import cc.flyflow.upms.entity.Dept;
import cc.flyflow.upms.service.ILocalDeptService;
import cc.flyflow.upms.service.ILocalOrgService;
import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 部门接口控制器
 *
 * @author xiaoge
 */
@RestController
@RequestMapping(value = {"dept"})
@RequiredArgsConstructor
public class DeptController {
    private final ILocalDeptService deptService;

    private final ILocalOrgService orgService;


    /**
     * 创建部门
     *
     * @param deptVO 部门对象
     * @return
     */
    @SaCheckPermission({"sys:dept:add"})
    @PostMapping("create")
    public R<String> create(@Validated @RequestBody CreateOrEditDeptParam deptVO) {
        return deptService.create(deptVO);
    }

    /**
     * 修改部门
     *
     * @param deptVO 部门对象
     * @return
     */
    @SaCheckPermission({"sys:dept:edit"})
    @PutMapping("update")
    public R<Object> update(@Validated(value = ValidGroup.Crud.Update.class) @RequestBody CreateOrEditDeptParam deptVO) {
        return deptService.updateDept(deptVO);
    }


    /**
     * 创建部门
     *
     * @param dept 部门对象
     * @return
     */
    @SaCheckPermission({"sys:dept:delete"})
    @DeleteMapping("delete")
    public R<Object> delete(@RequestBody Dept dept) {
        return orgService.delete(dept);
    }

}
