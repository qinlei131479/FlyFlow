package cc.flyflow.upms.controller;

import cc.flyflow.outer.api.constants.ValidGroup;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.PostDto;
import cc.flyflow.upms.dto.request.post.CreatePostParam;
import cc.flyflow.upms.dto.request.post.DelPostParam;
import cc.flyflow.upms.dto.request.post.EditPostParam;
import cc.flyflow.upms.entity.Post;
import cc.flyflow.upms.service.ILocalPostService;
import cc.flyflow.upms.service.IPostBizService;
import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 岗位
 *
 * @author xiaoge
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
     *
     * @param postDto
     * @return
     */
    @SaCheckPermission({"sys:post:add"})
    @PostMapping("create")
    public R<Object> create(@Validated(value = ValidGroup.Crud.Create.class) @RequestBody CreatePostParam postDto) {
        return postService.create(postDto);
    }

    /**
     * 修改角色
     *
     * @param postDto
     * @return
     */
    @SaCheckPermission({"sys:post:edit"})
    @PutMapping("edit")
    public R<Object> edit(@RequestBody EditPostParam postDto) {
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
    public R<Object> delete(@RequestBody DelPostParam postDto) {

        return postService.delete(postDto);

    }

    /**
     * 获取角色详细信息
     *
     * @param id
     * @return
     */
    @GetMapping("getDetail")
    public R<Post> getDetail(String id) {
        Post post = postService.getById(id);
        return R.success(post);
    }


    /**
     * 查询所有岗位
     *
     * @param
     * @return
     */
    @GetMapping("queryAll")
    public R<List<PostDto>> queryAll() {
        return postBizService.queryAll();
    }


}
