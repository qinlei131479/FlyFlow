package cc.flyflow.upms.config;

import cn.hutool.core.text.CharSequenceUtil;
import com.mybatisflex.annotation.SetListener;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/11/6 9:24
 */
public class UserOnSetListener implements SetListener {
    /**
     * 实体类属性设置。
     *
     * @param entity   实体类
     * @param property 属性名
     * @param value    属性值
     * @return 属性值
     */
    @Override
    public Object onSet(Object entity, String property, Object value) {
        if (CharSequenceUtil.equalsAnyIgnoreCase(property, "password")) {
            //查询到密码了 不返回

            return null;

        }
        return value;
    }
}
