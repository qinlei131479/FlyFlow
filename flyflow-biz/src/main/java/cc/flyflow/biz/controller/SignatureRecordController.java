package cc.flyflow.biz.controller;

import cc.flyflow.biz.entity.SignatureRecord;
import cc.flyflow.biz.service.ISignatureRecordService;
import cc.flyflow.outer.api.dto.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 签名记录接口
 */


@Tag(name = "签名记录接口", description = "签名记录接口")
@RestController
@RequestMapping(value = "signatureRecord")
public class SignatureRecordController {

    @Resource
    private ISignatureRecordService service;

    /**
     * 保存签名记录
     *
     * @param signatureRecord
     * @return
     */


    @Operation(summary = "保存签名记录", description = "保存签名记录")
    @PostMapping("/create")
    public R<Object> create(@RequestBody SignatureRecord signatureRecord) {
        return service.create(signatureRecord);
    }

    /**
     * 获取用户上传的签名url
     *
     * @return url
     */

    @Operation(summary = "获取用户上传的签名url", description = "获取用户上传的签名url")
    @GetMapping("/getUserLatestUrl")
    public R<String> getUserLatestUrl() {
        return service.getUserLatestUrl();
    }

    /**
     * 查询用户最新的记录列表 默认10个
     *
     * @return
     */
    @GetMapping("getUserLatestUrlList")
    public R<List<String>> getUserLatestUrlList() {
        return service.getUserLatestUrlList();
    }
}
