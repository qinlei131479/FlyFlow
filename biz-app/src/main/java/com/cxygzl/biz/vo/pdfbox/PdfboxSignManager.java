package com.cxygzl.biz.vo.pdfbox;

import cn.hutool.core.util.IdUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.io.IOUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.interactive.digitalsignature.PDSignature;
import org.apache.pdfbox.pdmodel.interactive.digitalsignature.SignatureInterface;
import org.apache.pdfbox.pdmodel.interactive.digitalsignature.SignatureOptions;
import org.apache.pdfbox.pdmodel.interactive.digitalsignature.visible.PDVisibleSigProperties;
import org.apache.pdfbox.pdmodel.interactive.digitalsignature.visible.PDVisibleSignDesigner;
import org.bouncycastle.asn1.cms.AttributeTable;
import org.bouncycastle.cert.jcajce.JcaCertStore;
import org.bouncycastle.cert.jcajce.JcaX509CRLHolder;
import org.bouncycastle.cms.CMSProcessableByteArray;
import org.bouncycastle.cms.CMSSignedData;
import org.bouncycastle.cms.CMSSignedDataGenerator;
import org.bouncycastle.cms.jcajce.JcaSimpleSignerInfoGeneratorBuilder;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.security.*;
import java.security.cert.Certificate;
import java.security.cert.*;
import java.util.*;

@Slf4j
public class PdfboxSignManager implements SignatureInterface {

    /**
     * 私钥
     */
    private PrivateKey privateKey;
    /**
     * 证书链
     */
    private Certificate[] certChain;
    /**
     * 摘要算法名称
     */
    private String signatureAlgorithm;


    public PdfboxSignManager(SignatureInfo signatureInfo) {
        try {
            // 密码
            char[] password = signatureInfo.getPassword().toCharArray();
            // 得到证书链
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            keyStore.load(signatureInfo.getCertificateInputStream(), password);
            String certAlias = keyStore.aliases().nextElement();
            certChain = keyStore.getCertificateChain(certAlias);
            // 私钥
            privateKey = (PrivateKey) keyStore.getKey(certAlias, password);

            signatureAlgorithm = signatureInfo.getSignatureAlgorithm();
        } catch (KeyStoreException e) {
            throw new RuntimeException("pdf签章密码错误！", e);
        } catch (UnrecoverableKeyException | NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        } catch (CertificateException | IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 给pdf签章
     *
     * @param signatureInfo
     * @return
     * @throws IOException
     */
    public ByteArrayOutputStream signPDF(SignatureInfo signatureInfo) throws IOException {
        Security.addProvider(new BouncyCastleProvider());
        InputStream pdfInputStream = signatureInfo.getSignPdfInputStream();
        SignatureAppearance signatureAppearance = signatureInfo.getSignatureAppearance();
        if (pdfInputStream == null) {
            throw new RuntimeException("找不到pdf文件");
        }
        // 加载pdf
        PDDocument doc = PDDocument.load(pdfInputStream);


        PDPage page = doc.getPage(signatureInfo.getPageNo() - 1);

        PDRectangle mediaBox = page.getMediaBox();

        float height = mediaBox.getHeight();
        float width = mediaBox.getWidth();


        // 创建 签章dictionary
        PDSignature signature = new PDSignature();
        signature.setSubFilter(PDSignature.SUBFILTER_ADBE_PKCS7_DETACHED);
        // 签章附加信息
        signature.setName(signatureAppearance.getContact());
        signature.setLocation(signatureAppearance.getLocation());
        signature.setReason(signatureAppearance.getReason());
        // 设置签名时间
        signature.setSignDate(Calendar.getInstance());

        // 注册签名字典和签名接口
        SignatureOptions sigOpts;
        if (signatureAppearance.isVisibleSignature()) {
            sigOpts = createVisibleSignature(doc, signatureInfo, width, height);
        } else {
            sigOpts = new SignatureOptions();
        }
        sigOpts.setPreferredSignatureSize(100000);

        doc.addSignature(signature, this, sigOpts);
        // 输出
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        doc.saveIncremental(byteArrayOutputStream);
        sigOpts.close();
        doc.close();
        pdfInputStream.close();
        return byteArrayOutputStream;
    }

    private SignatureOptions createVisibleSignature(PDDocument doc, SignatureInfo signatureInfo, float width,
                                                    float height) throws IOException {
        SignatureOptions sigOpts = new SignatureOptions();
        PDVisibleSignDesigner visibleSig = new PDVisibleSignDesigner(doc, signatureInfo.getImageInputStream(),
                signatureInfo.getPageNo());


        float v = width / signatureInfo.getPageWidth();

        /**
         * 可优化位置
         */

        Float x = signatureInfo.getRectllX();
        Float y = signatureInfo.getRectllY();

//   6、pageStream对象绘制图片位置及大小，已PDF文件右下角为原点（x,y）是图片左下角左边，width、height是图片的长和宽
        float x1 = x * v;
        float y1 = y * v ;


        float imageWidth = signatureInfo.getImageWidth() * v;
        float imageHight = signatureInfo.getImageHeight() * v;


        log.info("签署加签合同原位置: x:{} y:{} width:{},height:{} imgWidth:{} imgHeight:{}", x, y, signatureInfo.getPageWidth(),
                signatureInfo.getPageHeight(), signatureInfo.getImageWidth(), signatureInfo.getImageHeight());
        log.info("签署加签合同新位置: x:{} y:{} width:{},height:{} imgWidth:{} imgHeight:{}", x1, y1, width, height,
                imageWidth, imageHight);

        visibleSig.xAxis(x1)
                .yAxis(y1)
                .width(imageWidth)
                .height(imageHight)
                .signatureFieldName(IdUtil.fastSimpleUUID());

        // 设置印章附加信息
        PDVisibleSigProperties signatureProperties = new PDVisibleSigProperties();
        signatureProperties
                .preferredSize(0).page(signatureInfo.getPageNo()-1).visualSignEnabled(true)
                .setPdVisibleSignature(visibleSig).buildSignature();

        sigOpts.setVisualSignature(signatureProperties);
        sigOpts.setPage(signatureInfo.getPageNo() - 1);
        return sigOpts;
    }

    @Override
    public byte[] sign(InputStream content) {
        CMSSignedDataGenerator gen = new CMSSignedDataGenerator();

        List<Certificate> certList = Arrays.asList(certChain);
        try {
            // SHA1 SHA256 SH384 SHA512
            X509Certificate signingCert = (X509Certificate) certList.get(0);
            gen.addSignerInfoGenerator(new JcaSimpleSignerInfoGeneratorBuilder().setProvider("BC")
                    .setSignedAttributeGenerator(new AttributeTable(new Hashtable<>()))
                    .build(signatureAlgorithm, privateKey, signingCert));

            gen.addCertificates(new JcaCertStore(certList));

            X509CRL[] crls = fetchCRLs(signingCert);
            for (X509CRL crl : crls) {
                gen.addCRL(new JcaX509CRLHolder(crl));
            }

            CMSProcessableByteArray processable = new CMSProcessableByteArray(IOUtils.toByteArray(content));

            CMSSignedData signedData = gen.generate(processable, false);

            return signedData.getEncoded();
        } catch (Exception e) {
            throw new RuntimeException("Problem while preparing signature");
        }

    }

    private X509CRL[] fetchCRLs(X509Certificate signingCert)
            throws CertificateException, MalformedURLException, CRLException, IOException {
        List<String> crlList = CRLDistributionPointsExtractor.getCrlDistributionPoints(signingCert);
        List<X509CRL> crls = new ArrayList<X509CRL>();
        for (String crlUrl : crlList) {
            if (!crlUrl.startsWith("http")) {
                continue;
            }
            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            URL url = new URL(crlUrl);
            X509CRL crl = (X509CRL) cf.generateCRL(url.openStream());
            crls.add(crl);
        }
        return crls.toArray(new X509CRL[]{});
    }

}
