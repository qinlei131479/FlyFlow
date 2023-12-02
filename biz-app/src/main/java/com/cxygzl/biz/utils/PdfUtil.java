package com.cxygzl.biz.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.http.HttpUtil;
import com.cxygzl.biz.vo.SignatureInfo;
import com.cxygzl.common.dto.TaskParamDto;
import com.itextpdf.text.pdf.PdfSignatureAppearance;
import com.itextpdf.text.pdf.security.DigestAlgorithms;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.core.env.Environment;

import java.io.FileInputStream;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.util.List;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-11-28 14:41
 */
@Slf4j
public class PdfUtil {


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
    public static String buildPdfWithItext(String oriPdfUrl, List<TaskParamDto.SignContractImg> signContractImgList,
                                           float pageWidth, float pageHeight) {

        String dir = StrUtil.format("/tmp/{}", IdUtil.fastSimpleUUID());

        if (!FileUtil.exist(dir)) {
            FileUtil.mkdir(dir);
        }

        String oriPdfPath = StrUtil.format("{}/{}.{}", dir, IdUtil.fastSimpleUUID(), FileUtil.getSuffix(oriPdfUrl));
        HttpUtil.downloadFile(oriPdfUrl, oriPdfPath);

        for (TaskParamDto.SignContractImg signContractImg : signContractImgList) {
            oriPdfPath = buildPdfWithItext(oriPdfPath, signContractImg, pageWidth, pageHeight);
        }
        return oriPdfPath;

    }
    @SneakyThrows
    public static String buildPdfWithItext(String oriPdfPath, TaskParamDto.SignContractImg signContractImg,
                                           float pageWidth, float pageHeight) {

        Environment environment = SpringUtil.getBean(Environment.class);
        String pkPath = environment.getProperty("pdf.encrypt.path");
        String password = environment.getProperty("pdf.encrypt.password");


        String dir = StrUtil.format("/tmp/{}", IdUtil.fastSimpleUUID());


        ItextUtil app = new ItextUtil();
        // 将证书文件放入指定路径，并读取keystore ，获得私钥和证书链

        KeyStore ks = KeyStore.getInstance("PKCS12");
        ks.load(new FileInputStream(pkPath), password.toCharArray());
        String alias = ks.aliases().nextElement();
        PrivateKey pk = (PrivateKey) ks.getKey(alias, password.toCharArray());
        // 得到证书链
        Certificate[] chain = ks.getCertificateChain(alias);
        //需要进行签章的pdf


        String imgPath = StrUtil.format("{}/{}.{}", dir, IdUtil.fastSimpleUUID(), FileUtil.getSuffix(signContractImg.getUrl()));
        HttpUtil.downloadFile(signContractImg.getUrl(), imgPath);


        // 封装签章信息
        SignatureInfo signInfo = new SignatureInfo();
        signInfo.setReason("理由");
        signInfo.setLocation("位置");
        signInfo.setPk(pk);
        signInfo.setChain(chain);
        signInfo.setCertificationLevel(PdfSignatureAppearance.NOT_CERTIFIED);
        signInfo.setDigestAlgorithm(DigestAlgorithms.SHA1);
//            signInfo.setFieldName("demo");


        // 签章图片
        signInfo.setImagePath(imgPath);
        signInfo.setRenderingMode(PdfSignatureAppearance.RenderingMode.GRAPHIC);

        /**
         * 可优化位置
         */

        Float x = signContractImg.getFx();
        Float y = signContractImg.getFy();


        //// 值越大，代表向x轴坐标平移 缩小 （反之，值越小，印章会放大）
        signInfo.setFx(x);
        //// 值越大，代表向y轴坐标向上平移（大小不变）
        signInfo.setFy(y);
        // 值越大   代表向x轴坐标向右平移  （大小不变）
        signInfo.setPageWidth(pageWidth);
        // 值越大，代表向y轴坐标向上平移（大小不变）
        signInfo.setPageHeight(pageHeight);
        signInfo.setWidth(signContractImg.getWidth());
        signInfo.setHeight(signContractImg.getHeight());

        String pdfOutPath = StrUtil.format("{}/{}.{}", dir, IdUtil.fastSimpleUUID(), FileUtil.getSuffix(oriPdfPath));


        //签章后的pdf路径
        app.sign(oriPdfPath, pdfOutPath, signInfo);

        return pdfOutPath;

    }

}
