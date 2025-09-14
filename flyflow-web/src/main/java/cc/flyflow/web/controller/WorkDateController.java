package cc.flyflow.web.controller;

import cc.flyflow.biz.entity.WorkDate;
import cc.flyflow.biz.service.IWorkDateService;
import cc.flyflow.common.dto.R;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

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
    public R queryAll(int year) {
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
    public R create(@RequestBody WorkDate workDate) {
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
    public R edit(@RequestBody WorkDate workDate) {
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
    public R delete(@RequestBody WorkDate workDate) {
        return workDateService.delete(workDate);
    }


}
