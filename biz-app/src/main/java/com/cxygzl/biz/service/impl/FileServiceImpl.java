package com.cxygzl.biz.service.impl;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.cxygzl.biz.service.IFileService;
import com.cxygzl.common.dto.R;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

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

    @Resource(name = "threadPoolCommon")
    private Executor executor;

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
     * @return
     */
    @SneakyThrows
    @Override
    public R<List<String>> pdfToImgList(String url) {
        String pdfPath = StrUtil.format("/tmp/{}.{}", IdUtil.fastSimpleUUID(), FileUtil.getSuffix(url));
        cn.hutool.http.HttpUtil.download(url, Files.newOutputStream(Paths.get(pdfPath)), true);


        List<String> urlList = new ArrayList<>();

        try (PDDocument document = PDDocument.load(new File(pdfPath))) {

            int numPages = document.getNumberOfPages();

            PDFRenderer renderer = new PDFRenderer(document);


            CompletableFuture<String>[] completableFutureArr = new CompletableFuture[numPages];
            // 开始循环处理，分发到各文件类型处理类，线程池异步处理， 任务个数 - 1, 直至为0时唤醒await()
            for (int i = 0; i < numPages; i++) {

                int finalI1 = i;
                completableFutureArr[i] = CompletableFuture.supplyAsync(() ->
                        //模拟查询商品耗时500毫秒
                {
                    String outputFileName = StrUtil.format("/tmp/{}-{}.png", IdUtil.fastSimpleUUID(), finalI1);

                    try {

                        BufferedImage image = renderer.renderImageWithDPI(finalI1, 300);
                        ImageIO.write(image, "PNG", new File(outputFileName));

                        return save(FileUtil.readBytes(new File(outputFileName)), FileUtil.getName(outputFileName)).getData();

                    } catch (Exception e) {
                        log.error("Error", e);
                    }finally {
                        FileUtil.del(outputFileName);
                    }
                    return "";
                },executor);

            }
            CompletableFuture.allOf(completableFutureArr).join();

            for (CompletableFuture<String> stringCompletableFuture : completableFutureArr) {
                String s = stringCompletableFuture.get();
                urlList.add(s);
            }


        } catch (Exception e) {
            log.error("ERROR", e);
        }
        FileUtil.del(pdfPath);


        return R.success(urlList);
    }
}
