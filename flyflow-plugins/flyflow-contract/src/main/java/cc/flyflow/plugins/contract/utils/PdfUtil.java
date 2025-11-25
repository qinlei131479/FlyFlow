package cc.flyflow.plugins.contract.utils;

import cc.flyflow.plugins.contract.dto.response.PdfInfo;
import cc.flyflow.inner.api.api.FileApi;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.http.HttpUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.SneakyThrows;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.resrun.sdk.enums.APIResultEnum;
import org.resrun.sdk.enums.BusinessErrorEnum;
import org.resrun.sdk.exception.BusinessException;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * @className: PdfUtil
 * @author: xiaoge
 * @date: 2025/9/13 11:43
 * @Version: 1.0
 * @description:
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PdfUtil {

    /**
     * 将pdf转png
     *
     * @param pdfUrl
     * @return
     */
    @SneakyThrows
    public static List<String> convertToPng(String pdfUrl) {

        FileApi fileService = SpringUtil.getBean(FileApi.class);

        String tempDir = System.getProperty("java.io.tmpdir");

        File pdfFile = new File(tempDir, CharSequenceUtil.format("{}.{}", IdUtil.fastSimpleUUID(), FileUtil.getSuffix(pdfUrl)));
        File outputDir = new File(tempDir, CharSequenceUtil.format("{}", IdUtil.fastSimpleUUID()));
        if (!FileUtil.exist(outputDir)) {
            FileUtil.mkdir(outputDir);
        }


        HttpUtil.downloadFile(pdfUrl, pdfFile);

        List<String> pngList = new ArrayList<>();

        try (PDDocument document = Loader.loadPDF(pdfFile)) {
            PDFRenderer pdfRenderer = new PDFRenderer(document);
            int numberOfPages = document.getNumberOfPages();

            String baseFileName = pdfFile.getName().replace(".pdf", "");

            // DPI 决定输出图片的清晰度，可根据需要调整
            int dpi = 100;

            for (int page = 0; page < numberOfPages; ++page) {


                // 渲染每一页为 BufferedImage
                BufferedImage bim = pdfRenderer.renderImageWithDPI(page, dpi);

                // 生成输出文件
                File outputFile = new File(outputDir, baseFileName + "_page_" + (page + 1) + ".png");
                ImageIO.write(bim, "PNG", outputFile);
                //上传到服务器 生成url
                String data = fileService.upload(FileUtil.readBytes(outputFile), outputFile.getName());
                pngList.add(data);
            }
        } finally {
            FileUtil.del(pdfFile);
            FileUtil.del(outputDir);
        }

        return pngList;
    }

    /**
     * 获取pdf文件基础信息
     *
     * @param pdfFileByte 文件字节流
     * @param p           页码 从1开始
     * @return
     */
    @SneakyThrows
    public static PdfInfo getPdfInfo(byte[] pdfFileByte, int p) {
        //将pdf文件读入PdfReader工具类
        PDDocument document = Loader.loadPDF(pdfFileByte);
        if (document == null) {
            throw new BusinessException(APIResultEnum.BUSINESS_ERROR, BusinessErrorEnum.SIGN_POSITION_CALCULATE_ERROR);
        }
        PDPage page = document.getPage(p - 1);
        if (page == null) {
            throw new BusinessException(APIResultEnum.BUSINESS_ERROR, BusinessErrorEnum.SIGN_POSITION_CALCULATE_ERROR);
        }
        PDRectangle mediaBox = page.getMediaBox();
        if (mediaBox == null) {
            throw new BusinessException(APIResultEnum.BUSINESS_ERROR, BusinessErrorEnum.SIGN_POSITION_CALCULATE_ERROR);
        }
        //获取真实pdf文件指定页的真实文档宽高
        float realPdfHeight = mediaBox.getHeight();
        float realPdfWidth = mediaBox.getWidth();

        PdfInfo pdfInfo = new PdfInfo();
        pdfInfo.setPageWidth(realPdfWidth);
        pdfInfo.setPageHeight(realPdfHeight);

        return pdfInfo;

    }

}
