package cc.flyflow.upms.controller;

import cc.flyflow.outer.api.constants.ValidGroup;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.LabelGroupDto;
import cc.flyflow.upms.dto.request.labelgroup.CreateLabelGroupParam;
import cc.flyflow.upms.dto.request.labelgroup.DelLabelGroupParam;
import cc.flyflow.upms.dto.request.labelgroup.EditLabelGroupParam;
import cc.flyflow.upms.service.ILabelGroupBizService;
import cc.flyflow.upms.service.ILocalLabelGroupService;
import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 标签组
 */
@RestController
@RequestMapping(value = {"labelGroup"})
public class LabelGroupController {


    @Resource
    private ILocalLabelGroupService labelGroupService;


    @Resource
    private ILabelGroupBizService labelGroupBizService;


    /**
     * 创建角色
     *
     * @param createLabelGroupParam
     * @return
     */
    @SaCheckPermission({"sys:label:add"})
    @PostMapping("create")
    public R<Object> create(@Validated(value = ValidGroup.Crud.Create.class) @RequestBody CreateLabelGroupParam createLabelGroupParam) {
        return labelGroupService.create(createLabelGroupParam);
    }

    /**
     * 修改角色
     *
     * @param editLabelGroupParam
     * @return
     */
    @SaCheckPermission({"sys:label:edit"})
    @PutMapping("edit")
    public R<Object> edit(@RequestBody EditLabelGroupParam editLabelGroupParam) {
        return labelGroupService.edit(editLabelGroupParam);
    }


    /**
     * 删除角色
     *
     * @param delLabelGroupParam
     * @return
     */
    @SaCheckPermission({"sys:label:delete"})
    @SneakyThrows
    @DeleteMapping("delete")
    public R<Object> delete(@RequestBody DelLabelGroupParam delLabelGroupParam) {

        return labelGroupService.delete(delLabelGroupParam);

    }


    /**
     * 查询所有
     *
     * @param
     * @return
     */
    @GetMapping("queryAll")
    public R<List<LabelGroupDto>> queryAll() {
        return labelGroupBizService.queryAll();
    }


}
