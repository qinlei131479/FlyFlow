package cc.flyflow.server.config.interceptor;

import cc.flyflow.outer.api.constants.ResultCode;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.log.StaticLog;
import com.yomahub.tlog.context.TLogContext;
import jakarta.servlet.http.HttpServletResponse;
import lombok.SneakyThrows;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.PrintWriter;

/**
 * @className: BaseInterceptor
 * @author: xiaoge
 * @date: 2025/11/28 10:18
 * @Version: 1.0
 * @description:
 */
public class BaseInterceptor implements WebMvcConfigurer {

    @SneakyThrows
    protected void loginError(HttpServletResponse response, String msg) {


        commonError(response, msg,ResultCode.TOKEN_EXPIRED);

    }
    @SneakyThrows
    protected void commonError(HttpServletResponse response, String msg,ResultCode resultCode) {




        StaticLog.info("拦截器失败，错误原因：{}", msg);
        response.setContentType("text/html; charset=UTF-8");
        R<Object> fail = R.fail(CharSequenceUtil.isNotBlank(msg) ? msg : resultCode.getLabel());
        fail.setCode(resultCode.getValue());
        fail.setTraceId(TLogContext.getTraceId());
        PrintWriter writer = response.getWriter();
        writer.append(JsonUtil.toJSONString(fail));

    }


}
