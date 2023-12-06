package com.cxygzl.biz.controller;

import com.cxygzl.biz.service.IUserFieldService;
import com.cxygzl.biz.vo.UserFieldParamVO;
import com.cxygzl.common.dto.R;
import com.cxygzl.common.dto.third.UserFieldDto;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 用户字段 前端控制器
 * </p>
 *
 * @author cxygzl
 * @since 2023-05-17
 */
@Api(value = "userField", tags = {"用户字段前端控制器"})
@RestController
@RequestMapping(value = {"userField"})
public class UserFieldController {
    @Resource
    private IUserFieldService userFieldService;


    /**
     * 保存变量
     * @param userFieldParamVOList
     * @return
     */
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "List<UserFieldParamVO>", name = "userFieldParamVOList", value = "", required = true)
    })
    @ApiOperation(value = "保存变量", notes = "保存变量", httpMethod = "POST")
    @PostMapping("save")
    public R save(@RequestBody List<UserFieldParamVO> userFieldParamVOList){
        return userFieldService.save(userFieldParamVOList);
    }


    /**
     * 查询用户属性字段
     * @return
     */
    @ApiOperation(value = "查询用户属性字段", notes = "查询用户属性字段", httpMethod = "GET")
    @GetMapping("queryAll")
    public R<List<UserFieldDto>> queryAll(){
        return userFieldService.queryAll();
    }
}
