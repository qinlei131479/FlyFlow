package cc.flyflow.web.controller;

import cc.flyflow.biz.service.IPostBizService;
import cc.flyflow.biz.service.IPostService;
import cc.flyflow.common.constants.ValidGroup;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.third.PostDto;
import lombok.SneakyThrows;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 岗位
 */
@RestController
@RequestMapping(value = {"post"})
public class PostController {


    @Resource
    private IPostService postService;

    @Resource
    private IPostBizService postBizService;

    /**
     * 创建角色
     * @param postDto
     * @return
     */
    @PostMapping("create")
    public Object create(@Validated(value= ValidGroup.Crud.Create.class) @RequestBody PostDto postDto){
        return postService.create(postDto);
    }
    /**
     * 修改角色
     * @param postDto
     * @return
     */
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
    public Object getDetail(long id){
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

    /**
     * 保存角色用户
     * @param
     * @return
     */
    @PostMapping("saveUserList")
    public Object saveUserList(@RequestBody List<NodeUser> nodeUserDtoList, String  id){
        return postBizService.saveUserList(nodeUserDtoList,id);
    }


}
