package cc.flyflow.plugins.file.service.impl;

import cc.flyflow.plugins.file.service.IFileService;
import cc.flyflow.inner.api.api.FileApi;
import cc.flyflow.inner.api.utils.AvatarUtil;
import cc.flyflow.outer.api.dto.R;
import cn.hutool.core.io.FileUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.FileInfo;
import org.dromara.x.file.storage.core.FileStorageService;
import org.springframework.stereotype.Component;

import java.io.File;

/**
 * @author: xiaoge
 * @description
 * @date 2023-11-02 09:54
 */
@Slf4j
@Component
@AllArgsConstructor
public class FileServiceImpl implements IFileService, FileApi {

    private final FileStorageService fileStorageService;//注入实列


    /**
     * 保存文件
     *
     * @param fileName
     * @return
     */
    @Override
    public R<String> save(byte[] data, String fileName) {
        FileInfo fileInfo = fileStorageService.of(data)
                .setName(true, fileName)
                .upload();  //将文件上传到对应地方
        return R.success(fileInfo.getUrl());
    }

    /**
     * 生成名字头像 返回url地址
     *
     * @param name 名字
     * @return
     */
    @Override
    public String generateUserNameAvatar(String name) {
        File file = AvatarUtil.generateImg(name);
        String url = save(FileUtil.readBytes(file), file.getName()).getData();
        boolean delete = FileUtil.del(file);
        if (!delete) {
            log.error("生成头像之后，源文件删除失败：" + file.getAbsolutePath());
        }
        return url;
    }

    /**
     * 上传文件
     *
     * @param bytes
     * @param fileName
     * @return
     */
    @Override
    public String upload(byte[] bytes, String fileName) {
        return save(bytes, fileName).getData();
    }
}
