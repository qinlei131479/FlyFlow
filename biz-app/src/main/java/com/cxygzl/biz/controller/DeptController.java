package com.cxygzl.biz.controller;

import com.cxygzl.biz.entity.Dept;
import com.cxygzl.biz.service.IDeptService;
import com.cxygzl.biz.service.IOrgService;
import com.cxygzl.common.dto.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 部门接口控制器
 */
@RestController
@RequestMapping(value = {"dept"})
public class DeptController {

    @Autowired
    private IDeptService deptService;

    @Resource
    private IOrgService orgService;








    /**
     * 创建部门
     * @param dept 部门对象
     * @return
     */
    @PostMapping("create")
    public R create(@RequestBody Dept dept){
        return deptService.create(dept);
    }

    /**
     * 修改部门
     * @param dept 部门对象
     * @return
     */
    @PutMapping("update")
    public R update(@RequestBody Dept dept){
        return deptService.updateDept(dept);
    }


    /**
     * 创建部门
     *
     * @param dept 部门对象
     * @return
     */
    @DeleteMapping("delete")
    public R delete(@RequestBody Dept dept){
        return orgService.delete(dept);
    }


}
