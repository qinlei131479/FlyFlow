package cc.flyflow.upms.controller;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.inner.api.entity.BaseEntity;
import cc.flyflow.upms.dto.request.workdate.WorkDateParam;
import cc.flyflow.upms.entity.WorkDate;
import cc.flyflow.upms.service.IWorkDateService;
import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 工作日
 */
@RestController
@RequestMapping(value = {"workDate"})
public class WorkDateController {


    @Resource
    private IWorkDateService workDateService;


    /**
     * 查询所有
     *
     * @param
     * @return
     */
    @GetMapping("queryAll")
    public R<List<WorkDate>> queryAll(int year) {
        return workDateService.queryAll(year);
    }

    /**
     * 新增日期
     *
     * @param workDate
     * @return
     */
    @SaCheckPermission({"sys:workdate:add"})
    @PostMapping("create")
    public R<Object> create(@RequestBody WorkDateParam workDate) {
        return workDateService.create(workDate);
    }

    /**
     * 修改日期
     *
     * @param workDate
     * @return
     */
    @SaCheckPermission({"sys:workdate:edit"})
    @PutMapping("edit")
    public R<Object> edit(@RequestBody WorkDateParam workDate) {
        return workDateService.edit(workDate);
    }

    /**
     * 删除日期
     *
     * @param workDate
     * @return
     */
    @SaCheckPermission({"sys:workdate:delete"})
    @DeleteMapping("delete")
    public R<Object> delete(@RequestBody BaseEntity workDate) {
        return workDateService.delete(workDate);
    }


}
