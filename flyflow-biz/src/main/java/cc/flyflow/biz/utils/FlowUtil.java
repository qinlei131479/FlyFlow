package cc.flyflow.biz.utils;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.Attributes;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

/**
 * @className: FlowUtil
 * @author: xiaoge
 * @date: 2025/7/11 15:52
 * @Version: 1.0
 * @description:
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class FlowUtil {

    /**
     * 将数据标题的html转为文本便于使用
     *
     * @param htmlContent
     * @return
     */
    public static String formatDataTitleHtmlContentToText(String htmlContent) {
        Document document = Jsoup.parse(htmlContent);
        Elements documentElementsByAttribute = document.getElementsByAttributeValue("data-w-e-type", "titleTag");

        for (Element element : documentElementsByAttribute) {
            Attributes attributes = element.attributes();
            String key = "";
            for (Attribute attribute : attributes) {
                if (attribute.getKey().equals("data-key")) {
                    key = attribute.getValue();
                    break;
                }
            }
            element.text(CharSequenceUtil.format("${{}}", key));
        }
        return document.text();
    }

}
