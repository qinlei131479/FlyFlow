package cc.flyflow.upms.controller;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.dto.request.UserFieldParamVO;
import cc.flyflow.upms.entity.UserField;
import cc.flyflow.upms.service.ILocalUserFieldService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 用户字段 前端控制器
 * </p>
 *
 * @author xiaoge
 * @since 2023-05-17
 */

@Tag(name = "<p> 用户字段 前端控制器 </p>", description = "<p> 用户字段 前端控制器 </p>")
@RestController
@RequestMapping(value = {"userField"})
public class UserFieldController {
    @Resource
    private ILocalUserFieldService userFieldService;


    /**
     * 保存变量
     *
     * @param userFieldParamVOList
     * @return
     */


    @Operation(summary = "保存变量", description = "保存变量")
    @PostMapping("save")
    public R<Object> save(@RequestBody List<UserFieldParamVO> userFieldParamVOList) {
        return userFieldService.save(userFieldParamVOList);
    }


    /**
     * 查询用户属性字段
     *
     * @return
     */

    @Operation(summary = "查询用户属性字段", description = "查询用户属性字段")
    @GetMapping("queryAll")
    public R<List<UserField>> queryAll() {
        return userFieldService.queryAll();
    }
}
