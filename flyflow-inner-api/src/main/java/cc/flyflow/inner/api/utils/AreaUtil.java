package cc.flyflow.inner.api.utils;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
public class AreaUtil {

    public static boolean contain(String code1, String code2) {
        String pcode = "";
        if (CharSequenceUtil.endWith(code1, "0000")) {
            pcode = CharSequenceUtil.subBefore(code1, "0000", true);
        } else if (CharSequenceUtil.endWith(code1, "00")) {
            pcode = CharSequenceUtil.subBefore(code1, "00", true);
        } else {
            pcode = code1;
        }
        return CharSequenceUtil.startWith(code2, pcode);

    }

}
