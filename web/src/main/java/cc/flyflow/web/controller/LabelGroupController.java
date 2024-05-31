package cc.flyflow.web.controller;

import cc.flyflow.biz.service.ILabelGroupBizService;
import cc.flyflow.biz.local.service.ILocalLabelGroupService;
import cc.flyflow.common.constants.ValidGroup;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.LabelGroupDto;
import lombok.SneakyThrows;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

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
     * @param postDto
     * @return
     */
    @PostMapping("create")
    public Object create(@Validated(value= ValidGroup.Crud.Create.class) @RequestBody LabelGroupDto postDto){
        return labelGroupService.create(postDto);
    }
    /**
     * 修改角色
     * @param postDto
     * @return
     */
    @PutMapping("edit")
    public Object edit(@RequestBody LabelGroupDto postDto){
        return labelGroupService.edit(postDto);
    }


    /**
     * 删除角色
     *
     * @param postDto
     * @return
     */
    @SneakyThrows
    @DeleteMapping("delete")
    public Object delete(@RequestBody LabelGroupDto postDto) {

        return labelGroupService.delete(postDto);

    }


    /**
     * 查询所有
     * @param
     * @return
     */
    @GetMapping("queryAll")
    public R queryAll(){
        return labelGroupBizService.queryAll();
    }




}
