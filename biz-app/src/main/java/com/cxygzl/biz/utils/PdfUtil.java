package com.cxygzl.biz.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.cxygzl.biz.vo.CutImgVO;
import com.cxygzl.common.dto.TaskParamDto;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import java.io.File;
import java.io.FileInputStream;
import java.util.List;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-11-28 14:41
 */
@Slf4j
public class PdfUtil {

    @SneakyThrows
    public static String buildPagingSeal(String path,   String imgPath) {


        String dir = StrUtil.format("/tmp/{}", IdUtil.fastSimpleUUID());

        if (!FileUtil.exist(dir)) {
            FileUtil.mkdir(dir);
        }


        //        1、获得PDF文件流对象
        FileInputStream pdfInputStream = new FileInputStream(path);
//        2、得到PDF文档对象
        PDDocument pdDocument = PDDocument.load(pdfInputStream);
        int numberOfPages = pdDocument.getNumberOfPages();
        if (numberOfPages <= 1) {
            return path;
        }
        CutImgVO cutImgVO = ImgUtil.cutImg(imgPath, numberOfPages);

        int index=0;

        for (String s : cutImgVO.getPathList()) {


            //        3、由Document得到Page对象
            PDPage page = pdDocument.getPage(index);

            PDRectangle mediaBox = page.getMediaBox();

            float height = mediaBox.getHeight();
            float width = mediaBox.getWidth();
//        5、创建pageStream对象
            PDPageContentStream pageStream = new PDPageContentStream(pdDocument, page, PDPageContentStream.AppendMode.APPEND, false, false);



//        4、通过图片路径和PDF文档对象得到图片image对象
            PDImageXObject image = PDImageXObject.createFromFile(s, pdDocument);


//   6、pageStream对象绘制图片位置及大小，已PDF文件右下角为原点（x,y）是图片左下角左边，width、height是图片的长和宽
            Integer imgWidth = cutImgVO.getWidth();
            Integer imgHeight = cutImgVO.getHeight();

            if(imgWidth*15>width){
                String format = StrUtil.format("{}/{}.{}", dir, IdUtil.fastSimpleUUID(), FileUtil.getSuffix(s));
                float scale = (width / 15) / imgWidth;
                cn.hutool.core.img.ImgUtil.scale(new File(s),new File(format), scale);
                image = PDImageXObject.createFromFile(format, pdDocument);
                imgWidth= (int) (width/15);
                imgHeight= (int) (imgHeight*(scale));
            }

            float x1 = width- imgWidth;
            float y1 = height/2;
            log.info("盖章位置：{} {}", x1, y1);
            pageStream.drawImage(image, x1, y1, imgWidth, imgHeight);
            pageStream.close();


            index++;
        }

        String pdfOutPath = StrUtil.format("{}/{}.{}", dir, IdUtil.fastSimpleUUID(), FileUtil.getSuffix(path));


//    7、保存PDF到指定路劲
        pdDocument.save(pdfOutPath);
//      8、关闭流
        pdDocument.close();
        pdfInputStream.close();

        log.info("骑缝章pdf文件夹：{}", dir);
        //FileUtil.del(dir);

        return pdfOutPath;

    }

    /**
     * 构建pdf
     *
     * @param oriPdfUrl
     * @param signContractImgList
     * @param pageWidth
     * @param pageHeight
     * @return
     */
    @SneakyThrows
    public static String buildPdf(String oriPdfUrl, List<TaskParamDto.SignContractImg> signContractImgList, float pageWidth, float pageHeight) {

        String dir = StrUtil.format("/tmp/{}", IdUtil.fastSimpleUUID());

        if (!FileUtil.exist(dir)) {
            FileUtil.mkdir(dir);
        }

        String oriPdfPath = StrUtil.format("{}/{}.{}", dir, IdUtil.fastSimpleUUID(), FileUtil.getSuffix(oriPdfUrl));
        HttpUtil.downloadFile(oriPdfUrl, oriPdfPath);

        //        1、获得PDF文件流对象
        FileInputStream pdfInputStream = new FileInputStream(oriPdfPath);
//        2、得到PDF文档对象
        PDDocument pdDocument = PDDocument.load(pdfInputStream);

        for (TaskParamDto.SignContractImg signContractImg : signContractImgList) {

            //        3、由Document得到Page对象
            PDPage page = pdDocument.getPage(signContractImg.getPage() - 1);

            PDRectangle mediaBox = page.getMediaBox();

            float height = mediaBox.getHeight();
            float width = mediaBox.getWidth();
//        5、创建pageStream对象
            PDPageContentStream pageStream = new PDPageContentStream(pdDocument, page, PDPageContentStream.AppendMode.APPEND, false, false);


            String imgPath = StrUtil.format("{}/{}.{}", dir, IdUtil.fastSimpleUUID(), FileUtil.getSuffix(signContractImg.getUrl()));
            HttpUtil.downloadFile(signContractImg.getUrl(), imgPath);

//        4、通过图片路径和PDF文档对象得到图片image对象
            PDImageXObject image = PDImageXObject.createFromFile(imgPath, pdDocument);
            /**
             * 可优化位置
             */

            Float x = signContractImg.getFx();
            Float y = signContractImg.getFy();

//   6、pageStream对象绘制图片位置及大小，已PDF文件右下角为原点（x,y）是图片左下角左边，width、height是图片的长和宽
            float x1 = x / pageWidth * width;
            float y1 = height - signContractImg.getHeight() - y / pageHeight * height;
            log.info("盖章位置：{} {}", x1, y1);
            pageStream.drawImage(image, x1, y1, signContractImg.getWidth(), signContractImg.getHeight());
            pageStream.close();

        }

        String pdfOutPath = StrUtil.format("{}/{}.{}", dir, IdUtil.fastSimpleUUID(), FileUtil.getSuffix(oriPdfUrl));


//    7、保存PDF到指定路劲
        pdDocument.save(pdfOutPath);
//      8、关闭流
        pdDocument.close();
        pdfInputStream.close();

        log.info("pdf文件夹：{}", dir);
        //FileUtil.del(dir);

        return pdfOutPath;
    }

}
