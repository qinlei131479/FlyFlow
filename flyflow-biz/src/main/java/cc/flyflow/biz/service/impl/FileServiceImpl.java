package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.service.IFileService;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.utils.AvatarUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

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
     * pdf转图片
     *
     * @param url
     * @param page
     * @param count
     * @return
     */
    @SneakyThrows
    @Override
    public R<List<String>> pdfToImgList(String url, Integer page, Integer count) {
        String pdfPath = StrUtil.format("/tmp/{}.{}", IdUtil.fastSimpleUUID(), FileUtil.getSuffix(url));
        cn.hutool.http.HttpUtil.download(url, Files.newOutputStream(Paths.get(pdfPath)), true);

        if(page==null){
            page=1;
        }


        List<String> urlList = new ArrayList<>();

        try (PDDocument document = PDDocument.load(new File(pdfPath))) {

            //总页码
            int numPages = document.getNumberOfPages();
            if(count==null){
                count=numPages;
            }
            //总数超过了 就直接返回空的
//            if((page-1)*count>=numPages){
//                return R.success(urlList);
//            }

            PDFRenderer renderer = new PDFRenderer(document);



            // 开始循环处理，分发到各文件类型处理类，线程池异步处理， 任务个数 - 1, 直至为0时唤醒await()
            for (int i = (page-1)*count; i < Math.min(numPages, page*count); i++) {
                {
                    String outputFileName = StrUtil.format("/tmp/{}-{}.jpg", IdUtil.fastSimpleUUID(), i);
                    try {

                        BufferedImage image = renderer.renderImageWithDPI(i, 300);
                        ImageIO.write(image, "jpg", new File(outputFileName));

                        String s = save(FileUtil.readBytes(new File(outputFileName)),
                                FileUtil.getName(outputFileName)).getData();
                        urlList.add(s);

                    } catch (Exception e) {
                        log.error("Error", e);
                    }finally {
                        FileUtil.del(outputFileName);
                    }
                }

            }



        } catch (Exception e) {
            log.error("ERROR", e);
        }
        FileUtil.del(pdfPath);


        return R.success(urlList);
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
        file.delete();
        return R.success(url);
    }
}
