package cc.flyflow.web.controller;

import cc.flyflow.biz.local.service.ILocalPostService;
import cc.flyflow.biz.service.IPostBizService;
import cc.flyflow.common.constants.ValidGroup;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.PostDto;
import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.SneakyThrows;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

/**
 * 岗位
 */
@RestController
@RequestMapping(value = {"post"})
public class PostController {


    @Resource
    private ILocalPostService postService;

    @Resource
    private IPostBizService postBizService;

    /**
     * 创建角色
     * @param postDto
     * @return
     */
    @SaCheckPermission({"sys:post:add"})
    @PostMapping("create")
    public Object create(@Validated(value= ValidGroup.Crud.Create.class) @RequestBody PostDto postDto){
        return postService.create(postDto);
    }
    /**
     * 修改角色
     * @param postDto
     * @return
     */
    @SaCheckPermission({"sys:post:edit"})
    @PutMapping("edit")
    public Object edit(@RequestBody PostDto postDto){
        return postService.edit(postDto);
    }


    /**
     * 删除角色
     *
     * @param postDto
     * @return
     */
    @SaCheckPermission({"sys:post:delete"})
    @SneakyThrows
    @DeleteMapping("delete")
    public Object delete(@RequestBody PostDto postDto) {

        return postService.delete(postDto);

    }

    /**
     * 获取角色详细信息
     * @param id
     * @return
     */
    @GetMapping("getDetail")
    public Object getDetail(String id){
        return postService.getById(id);
    }




    /**
     * 查询所有角色
     * @param
     * @return
     */
    @GetMapping("queryAll")
    public R queryAll(){
        return postBizService.queryAll();
    }



}
