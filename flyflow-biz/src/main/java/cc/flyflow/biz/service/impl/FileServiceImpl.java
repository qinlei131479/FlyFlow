package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.service.IFileService;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.utils.AvatarUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.File;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-11-02 09:54
 */
@Slf4j
@Component
public class FileServiceImpl implements IFileService {
    @Value("${file.dir}")
    private String fileDir;
    @Value("${file.showUrl}")
    private String fileShowUrl;


    @PostConstruct
    public void init() {
        File file = new File(fileDir);
        if (!file.exists()) {
            file.mkdirs();
        }
    }

    /**
     * 保存文件
     *
     * @param fileName
     * @return
     */
    @Override
    public R<String> save(byte[] data, String fileName) {


        String format = StrUtil.format("{}.{}", IdUtil.fastSimpleUUID(), FileUtil.getSuffix(fileName));

        //日期路径
        String s = DateUtil.formatDate(new DateTime());
        {
            String formatted = StrUtil.format("{}/{}", fileDir, s);
            if (!FileUtil.exist(formatted)) {
                FileUtil.mkdir(formatted);
            }
        }


        FileUtil.writeBytes(data, StrUtil.format("{}/{}/{}", fileDir, s, format));

        return R.success(StrUtil.format("{}/{}/{}", fileShowUrl, s, format));
    }

    /**
     * 生成名字头像 返回url地址
     *
     * @param name 名字
     * @return
     */
    @Override
    public R<String> generateUserNameAvatar(String name) {
        File file = AvatarUtil.generateImg(name);
        String url = save(FileUtil.readBytes(file), file.getName()).getData();
        boolean delete = file.delete();
        if (!delete) {
            log.error("生成头像之后，源文件删除失败：" + file.getAbsolutePath());
        }
        return R.success(url);
    }
}
