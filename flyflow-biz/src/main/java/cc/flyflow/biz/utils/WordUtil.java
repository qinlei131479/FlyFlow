package cc.flyflow.biz.utils;

import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.biz.service.IFileService;
import cc.flyflow.common.dto.flow.FormItemVO;
import cc.flyflow.common.dto.flow.HttpSettingData;
import cc.flyflow.common.utils.JsonUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.http.HttpUtil;
import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.util.PoitlIOUtils;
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
 * @author: zhj
 * @date: 2025/9/9 10:31
 * @Version: 1.0
 * @description:
 */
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

        IFileService fileApi = SpringUtil.getBean(IFileService.class);
        String tempDir = System.getProperty("java.io.tmpdir");

        File inputFile = new File(tempDir, StrUtil.format("{}.{}", IdUtil.fastSimpleUUID(), FileUtil.getSuffix(wordUrl)));
        File outputFile = new File(tempDir, StrUtil.format("{}.pdf", IdUtil.fastSimpleUUID()));
        HttpUtil.downloadFile(wordUrl, inputFile);

        LocalOfficeManager officeManager = LocalOfficeManager.builder().officeHome(property).install().build();
        try {
            officeManager.start();
            LocalConverter.builder().officeManager(officeManager).build()
                    .convert(inputFile).to(outputFile)
                    .execute();
            //上传文件
            return fileApi.save(FileUtil.readBytes(outputFile), outputFile.getName()).getData();
        } finally {
            FileUtil.del(inputFile);
            FileUtil.del(outputFile);
            officeManager.stop();
        }

    }

    /**
     * 替换word字段 并生成pdf返回url
     * @param variables
     * @param paramList
     * @param wordUrl
     * @return
     */
    @SneakyThrows
    public static String replaceWordVariables(Map<String, Object> variables, List<HttpSettingData> paramList, String wordUrl, List<FormItemVO> formItemVOList) {
        String tempDir = System.getProperty("java.io.tmpdir");
        File inputFile = new File(tempDir, StrUtil.format("{}.{}", IdUtil.fastSimpleUUID(), FileUtil.getSuffix(wordUrl)));
        File outputFile = new File(tempDir, StrUtil.format("{}.{}", IdUtil.fastSimpleUUID(), FileUtil.getSuffix(wordUrl)));



        Map<String, Object> wordVariables = new HashMap<>();

        for (HttpSettingData httpSettingData : paramList) {
            String field = httpSettingData.getField();
            String value = httpSettingData.getValue();
            if (httpSettingData.getValueMode()) {
                wordVariables.put(field, value);

            }else{
                FormItemVO formItemVO = formItemVOList.stream().filter(w -> StrUtil.equals(w.getId(), value)).findFirst().orElse(null);
                if (formItemVO != null) {
                    Object o = variables.get(value);
                    if (o != null) {
                        String processInstanceExcelShow = FormStrategyFactory.getStrategy(formItemVO.getType()).getProcessInstanceExcelShow(JsonUtil.toJSONString(o));
                        wordVariables.put(field,processInstanceExcelShow);
                    }
                }

            }
        }
        HttpUtil.downloadFile(wordUrl, inputFile);
        try {

            XWPFTemplate template = XWPFTemplate.compile(inputFile).render(wordVariables);
            FileOutputStream out = new FileOutputStream(outputFile);
            template.writeAndClose(out);
            out.flush();
            PoitlIOUtils.closeQuietlyMulti(template, out);

            IFileService fileApi = SpringUtil.getBean(IFileService.class);
            String data = fileApi.save(FileUtil.readBytes(outputFile), outputFile.getName()).getData();
            return convertToPdf(data);
        } finally {


            FileUtil.del(inputFile);
            FileUtil.del(outputFile);
        }


    }

}
