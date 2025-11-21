package cc.flyflow.plugins.flowable.utils;

import cc.flyflow.plugins.flowable.cmd.ExpressCmd;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Dict;
import cn.hutool.extra.spring.SpringUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.flowable.engine.ManagementService;

/**
 * @author: xiaoge
 * @description
 * @date 2023-08-21 17:03
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class DataUtil {

    public static boolean expression(String symbol, Dict value) {
        ManagementService managementService = SpringUtil.getBean(ManagementService.class);


        Object result = managementService.executeCommand(new ExpressCmd(symbol, value));

        return Convert.toBool(result);
    }


}
