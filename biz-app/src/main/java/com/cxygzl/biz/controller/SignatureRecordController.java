package com.cxygzl.biz.controller;

import com.cxygzl.biz.entity.SignatureRecord;
import com.cxygzl.biz.service.ISignatureRecordService;
import com.cxygzl.common.dto.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 签名记录接口
 */

@Api(value = "signatureRecord", tags = {"签名记录接口"})
@RestController
@RequestMapping(value =  "signatureRecord")
public class SignatureRecordController {

    @Resource
    private ISignatureRecordService service;

    /**
     * 保存签名记录
     * @param signatureRecord
     * @return
     */
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "SignatureRecord", name = "signatureRecord", value = "", required = true)
    })
    @ApiOperation(value = "保存签名记录", notes = "保存签名记录", httpMethod = "POST")
    @PostMapping("/create")
    public R create(@RequestBody SignatureRecord signatureRecord){
        return service.create(signatureRecord);
    }

    /**
     * 获取用户上传的签名url
     * @return url
     */
    @ApiOperation(value = "获取用户上传的签名url", notes = "获取用户上传的签名url", httpMethod = "GET")
    @GetMapping("/getUserLastUrl")
    public R<String> getUserLastUrl(){
        return service.getUserLastUrl();
    }

}
