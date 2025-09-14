package cc.flyflow.web.controller;

import cc.flyflow.biz.service.IFileService;
import cc.flyflow.biz.vo.FileVO;
import cc.flyflow.common.config.NotWriteLogAnno;
import cc.flyflow.common.dto.R;
import cn.hutool.core.codec.Base64;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.SneakyThrows;
import org.dromara.x.file.storage.core.FileStorageService;
import org.dromara.x.file.storage.core.platform.LocalPlusFileStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.io.File;

/**
 * 文件控制器
 */
@Tag(name = "文件控制器", description = "文件控制器")
@RestController

@RequestMapping(value = {"file"})
public class FileController {
    @Autowired
    private FileStorageService fileStorageService;//注入实列


    @Resource
    private IFileService fileService;



    /**
     * 上传文件
     * @param file
     * @return
     */
    @Parameter(name = "file", description = "", in = ParameterIn.QUERY, required = true)
    @Operation(summary = "上传文件", description = "上传文件")
    @SneakyThrows

    @PostMapping("upload")
    @NotWriteLogAnno(exclude = false,all = true)
    public R<String> upload(MultipartFile file){


        String originalFilename = file.getOriginalFilename();

        return fileService.save(file.getBytes(),originalFilename);

    }



    /**
     * 上传文件
     * @param file
     * @return
     */
    @Operation(summary = "上传文件", description = "上传文件")
    @SneakyThrows

    @PostMapping("uploadBase64")
    @NotWriteLogAnno(exclude = false,all = true)
    public R<String> uploadBase64(@RequestBody FileVO file){

        File f=new File(StrUtil.format("/tmp/{}_{}", IdUtil.fastSimpleUUID(),file.getFileName()));

        try {
            Base64.decodeToFile(file.getBase64(),f);

            return fileService.save(FileUtil.readBytes(f),file.getFileName());
        } finally {
            FileUtil.del(f);
        }

    }

    /**
     * 显示文件
     * @param key
     */

    @Parameter(name = "key", description = "", in = ParameterIn.PATH, required = true)
    @Operation(summary = "显示文件", description = "显示文件")
    @SneakyThrows
    @GetMapping("/show/{key}")
    @NotWriteLogAnno(exclude = false,all = false,printResultLog = false,paramsExclude = "response")
    public void show(@PathVariable String key, HttpServletResponse response){
        LocalPlusFileStorage fileStorage = fileStorageService.getFileStorage();
        String format = StrUtil.format("{}{}", fileStorage.getStoragePath(), key);
        boolean exist = FileUtil.exist(format);
        if(exist){
            IoUtil.write(response.getOutputStream(),true,FileUtil.readBytes(format));
        }
    }

    /**
     * 显示文件
     * @param key
     */

    @Parameters({
            @Parameter(name = "key", description = "", in = ParameterIn.PATH, required = true),
            @Parameter(name = "s", description = "", in = ParameterIn.PATH, required = true)
    })
    @Operation(summary = "显示文件", description = "显示文件")
    @SneakyThrows
    @GetMapping("/show/{s}/{key}")
    @NotWriteLogAnno(exclude = false,all = false,printResultLog = false,paramsExclude = "response")
    public void show(@PathVariable String key,@PathVariable String s, HttpServletResponse response){
        LocalPlusFileStorage fileStorage = fileStorageService.getFileStorage();

        String format = StrUtil.format("{}{}/{}", fileStorage.getStoragePath(),s, key);
        if(!FileUtil.exist(format)){
            return;
        }
        IoUtil.write(response.getOutputStream(),true,FileUtil.readBytes(format));
    }
}
