package com.cxygzl.biz.utils;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.http.HttpUtil;
import com.cxygzl.biz.api.ApiStrategyFactory;
import com.cxygzl.biz.service.IFileService;
import com.cxygzl.biz.vo.pdfbox.PdfboxSignManager;
import com.cxygzl.biz.vo.pdfbox.SignatureAlgorithm;
import com.cxygzl.biz.vo.pdfbox.SignatureAppearance;
import com.cxygzl.biz.vo.pdfbox.SignatureInfo;
import com.cxygzl.common.dto.TaskParamDto;
import com.cxygzl.common.dto.third.UserDto;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.rendering.PDFRenderer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-11-28 14:41
 */
@Slf4j
public class PdfUtil {
    /**
     * pdf远程路径 转图片远程路径
     * @param url
     * @return
     */
    @SneakyThrows
    public static List<String> toImgUrlList(String url) {

        IFileService fileService = SpringUtil.getBean(IFileService.class);

        String pdfPath = StrUtil.format("/tmp/{}.{}", IdUtil.fastSimpleUUID(), FileUtil.getSuffix(url));
        cn.hutool.http.HttpUtil.download(url,new FileOutputStream(pdfPath),true);
        List<String> imgList = PdfUtil.toImgPathList(pdfPath);
        List<String> imgUrlList =new ArrayList<>();


        for (String s : imgList) {
            String imgUrl = fileService.save(FileUtil.readBytes(s), FileUtil.getName(s)).getData();
            imgUrlList.add(imgUrl);
        }
        return imgUrlList;
    }

    /**
     * pdf转图片
     * @param pdfFilePath
     * @return 本地路径
     */
    public static List<String> toImgPathList(String pdfFilePath){

        List<String> imgPath=new ArrayList<>();

        String key = IdUtil.fastSimpleUUID();

        try (PDDocument document = PDDocument.load(new File(pdfFilePath))) {
            PDFRenderer renderer = new PDFRenderer(document);
            int numPages = document.getNumberOfPages();

            for (int pageNum = 0; pageNum < numPages; pageNum++) {
                BufferedImage image = renderer.renderImageWithDPI(pageNum, 300);
                String outputFileName = StrUtil.format("/tmp/{}-{}.png", key,pageNum + 1);
                ImageIO.write(image, "PNG", new File(outputFileName));
                imgPath.add(outputFileName);
            }
        } catch (Exception e) {
            log.error("ERROR",e);
        }

        return imgPath;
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

    @SneakyThrows
    public static String buildPdfWithSignature(String oriPdfUrl,
                                               List<TaskParamDto.SignContractImg> signContractImgList,
                                               float pageWidth, float pageHeight,String password,byte[] certContent) {
        String dir = StrUtil.format("/tmp/{}", IdUtil.fastSimpleUUID());

        if (!FileUtil.exist(dir)) {
            FileUtil.mkdir(dir);
        }

        String oriPdfPath = StrUtil.format("{}/{}.{}", dir, IdUtil.fastSimpleUUID(), FileUtil.getSuffix(oriPdfUrl));
        HttpUtil.downloadFile(oriPdfUrl, oriPdfPath);


        for (TaskParamDto.SignContractImg signContractImg : signContractImgList) {

            String imgPath = StrUtil.format("{}/{}.{}", dir, IdUtil.fastSimpleUUID(), FileUtil.getSuffix(signContractImg.getUrl()));
            HttpUtil.downloadFile(signContractImg.getUrl(), imgPath);

            // 初始化
            SignatureInfo signInfo = initSignatureInfo(oriPdfPath,imgPath,pageWidth,pageHeight,signContractImg,
                    password,certContent);

            PdfboxSignManager pdfboxSign = new PdfboxSignManager(signInfo);

            ByteArrayOutputStream outputStream = pdfboxSign.signPDF(signInfo);

            File outputFile = new File(StrUtil.format("{}/{}.{}",dir,IdUtil.fastSimpleUUID(),FileUtil.getSuffix(oriPdfUrl)));
            FileOutputStream fos = new FileOutputStream(outputFile);
            outputStream.writeTo(fos);
            fos.close();
            oriPdfPath= outputFile.getAbsolutePath();
        }



        return oriPdfPath;
    }


    /**
     * 初始化签章信息
     * @return
     */
    @SneakyThrows
    private static SignatureInfo initSignatureInfo(String pdfPath,String imgPath, float pageWidth, float pageHeight,
                                                   TaskParamDto.SignContractImg signContractImg,
                                                   String password,byte[] certContent)  {



        SignatureInfo signInfo = new SignatureInfo();
        signInfo.setCertificateInputStream(new ByteArrayInputStream(certContent));
        signInfo.setPassword(password);
        signInfo.setImageInputStream(new FileInputStream(imgPath));
        signInfo.setSignPdfInputStream(new FileInputStream(pdfPath));
        // 签章附加信息
        signInfo.setSignatureAppearance(createSigAppearance());
        signInfo.setPageNo(signContractImg.getPage());
        signInfo.setRectllX(signContractImg.getFx());
        signInfo.setRectllY(signContractImg.getFy());
        signInfo.setImageWidth(signContractImg.getWidth());
        signInfo.setImageHight(signContractImg.getHeight());
        signInfo.setPageHeight(pageHeight);
        signInfo.setPageWidth(pageWidth);
        signInfo.setSignatureAlgorithm(SignatureAlgorithm.SHA1);
        return signInfo;
    }

    /**
     * 签章附加信息
     * @return
     */
    private static SignatureAppearance createSigAppearance() {
        SignatureAppearance sigApp = new SignatureAppearance();

        String userId = StpUtil.getLoginIdAsString();
        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(userId);

        sigApp.setContact(StrUtil.format("{}({})",userDto.getName(),userId));
        sigApp.setLocation("中国");
        sigApp.setReason("签署合同");
        sigApp.setVisibleSignature(true);
        return sigApp;
    }



}
