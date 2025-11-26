package cc.flyflow.biz.utils;

import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.inner.api.api.FileApi;
import cc.flyflow.outer.api.dto.flow.HttpSettingData;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.http.HttpUtil;
import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.util.PoitlIOUtils;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.SneakyThrows;
import org.jodconverter.local.LocalConverter;
import org.jodconverter.local.office.LocalOfficeManager;

import java.io.File;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * word工具类
 *
 * @className: WordUtil
 * @author: xiaoge
 * @date: 2025/9/9 10:31
 * @Version: 1.0
 * @description:
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class WordUtil {

    /**
     * word转pdf 返回pdf 的url
     *
     * @param wordUrl word地址
     * @return
     */
    @SneakyThrows
    public static String convertToPdf(String wordUrl) {

        String property = SpringUtil.getProperty("office.base-path");

        FileApi fileApi = SpringUtil.getBean(FileApi.class);
        String tempDir = System.getProperty("java.io.tmpdir");

        File inputFile = new File(tempDir, CharSequenceUtil.format("{}.{}", IdUtil.fastSimpleUUID(), FileUtil.getSuffix(wordUrl)));
        File outputFile = new File(tempDir, CharSequenceUtil.format("{}.pdf", IdUtil.fastSimpleUUID()));
        HttpUtil.downloadFile(wordUrl, inputFile);

        LocalOfficeManager officeManager = LocalOfficeManager.builder().officeHome(property).install().build();
        try {
            officeManager.start();
            LocalConverter.builder().officeManager(officeManager).build()
                    .convert(inputFile).to(outputFile)
                    .execute();
            //上传文件
            return fileApi.upload(FileUtil.readBytes(outputFile), outputFile.getName());
        } finally {
            FileUtil.del(inputFile);
            FileUtil.del(outputFile);
            officeManager.stop();
        }

    }

    /**
     * 替换word字段 并生成pdf返回url
     *
     * @param variables
     * @param paramList
     * @param wordUrl
     * @return
     */
    @SneakyThrows
    public static String replaceWordVariables(Map<String, Object> variables, List<HttpSettingData> paramList, String wordUrl, List<FormItemVO> formItemVOList) {
        String tempDir = System.getProperty("java.io.tmpdir");
        File inputFile = new File(tempDir, CharSequenceUtil.format("{}.{}", IdUtil.fastSimpleUUID(), FileUtil.getSuffix(wordUrl)));
        File outputFile = new File(tempDir, CharSequenceUtil.format("{}.{}", IdUtil.fastSimpleUUID(), FileUtil.getSuffix(wordUrl)));


        Map<String, Object> wordVariables = new HashMap<>();

        for (HttpSettingData httpSettingData : paramList) {
            String field = httpSettingData.getField();
            String value = httpSettingData.getValue();
            if (httpSettingData.getValueMode().booleanValue()) {
                wordVariables.put(field, value);

            } else {
                FormItemVO formItemVO = formItemVOList.stream().filter(w -> CharSequenceUtil.equals(w.getId(), value)).findFirst().orElse(null);
                if (formItemVO != null) {
                    Object o = variables.get(value);
                    if (o != null) {
                        String processInstanceExcelShow = FormStrategyFactory.getStrategy(formItemVO.getType()).getProcessInstanceExcelShow(JsonUtil.toJSONString(o));
                        wordVariables.put(field, processInstanceExcelShow);
                    }
                }

            }
        }
        HttpUtil.downloadFile(wordUrl, inputFile);
        try ( FileOutputStream out = new FileOutputStream(outputFile)){

            XWPFTemplate template = XWPFTemplate.compile(inputFile).render(wordVariables);

            template.writeAndClose(out);
            out.flush();
            PoitlIOUtils.closeQuietlyMulti(template, out);

            FileApi fileApi = SpringUtil.getBean(FileApi.class);
            String data = fileApi.upload(FileUtil.readBytes(outputFile), outputFile.getName());
            return convertToPdf(data);
        } finally {


            FileUtil.del(inputFile);
            FileUtil.del(outputFile);
        }


    }

}
