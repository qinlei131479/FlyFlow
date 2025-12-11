package cc.flyflow.biz.controller;

import cc.flyflow.inner.api.api.FileApi;
import cc.flyflow.inner.api.config.log.NotWriteLogAnno;
import cc.flyflow.inner.api.dto.file.UploadBase64ParamDto;
import cc.flyflow.outer.api.dto.R;
import cn.hutool.core.codec.Base64;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;

/**
 * 文件控制器
 * @author xiaoge
 */
@Tag(name = "文件控制器", description = "文件控制器")
@RestController
@AllArgsConstructor
@RequestMapping(value = {"file"})
public class FileController {



    @Resource
    private FileApi fileApi;


    /**
     * 上传文件
     *
     * @param file
     * @return
     */
    @Parameter(name = "file", description = "", in = ParameterIn.QUERY, required = true)
    @Operation(summary = "上传文件", description = "上传文件")
    @SneakyThrows

    @PostMapping("upload")
    @NotWriteLogAnno(excludeAll = false, notWritAllParam = true)
    public R<String> upload(MultipartFile file) {


        String originalFilename = file.getOriginalFilename();

        String url = fileApi.upload(file.getBytes(), originalFilename);
        return R.success(url);

    }


    /**
     * 上传文件
     *
     * @param file
     * @return
     */
    @Operation(summary = "上传文件", description = "上传文件")
    @SneakyThrows

    @PostMapping("uploadBase64")
    @NotWriteLogAnno(excludeAll = false, notWritAllParam = true)
    public R<String> uploadBase64(@Validated @RequestBody UploadBase64ParamDto file) {

        File f = new File(CharSequenceUtil.format("/tmp/{}_{}", IdUtil.fastSimpleUUID(), file.getFileName()));

        try {
            Base64.decodeToFile(file.getBase64(), f);
            String url = fileApi.upload(FileUtil.readBytes(f), file.getFileName());
            return R.success(url);
        } finally {
            FileUtil.del(f);
        }

    }

    /**
     * 显示文件
     *
     * @param key
     */

    @Parameter(name = "key", description = "", in = ParameterIn.PATH, required = true)
    @Operation(summary = "显示文件", description = "显示文件")
    @SneakyThrows
    @GetMapping("/show/{key}")
    @NotWriteLogAnno(excludeAll = false, notWritAllParam = false, printResultLog = false, paramsExclude = "response")
    public void show(@PathVariable("key") String key, HttpServletResponse response) {

        byte[] file = fileApi.getFile(key);

        if (file!=null) {
            IoUtil.write(response.getOutputStream(), true, file);
        }
    }

    /**
     * 显示文件
     *
     * @param key
     */

    @Operation(summary = "显示文件", description = "显示文件")
    @SneakyThrows
    @GetMapping("/show/{s}/{key}")
    @NotWriteLogAnno(excludeAll = false, notWritAllParam = false, printResultLog = false, paramsExclude = "response")
    public void show(@PathVariable("key") String key, @PathVariable("s") String s, HttpServletResponse response) {
        byte[] file = fileApi.getFile(key,s);

        if (file!=null) {
            IoUtil.write(response.getOutputStream(), true, file);
        }
    }
}
