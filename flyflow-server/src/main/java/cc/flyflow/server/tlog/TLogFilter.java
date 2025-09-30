package cc.flyflow.server.tlog;

import cn.hutool.extra.spring.SpringUtil;
import com.yomahub.tlog.constant.TLogConstants;
import com.yomahub.tlog.context.TLogContext;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 支持servlet
 *
 * @author Bryan.Zhang
 * @since 1.3.5
 */
public class TLogFilter implements Filter {


    //里面可以加入自定义的一些参数
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        if (request instanceof HttpServletRequest r && response instanceof HttpServletResponse q) {
            TLogWebCommon tLogWebCommon = SpringUtil.getBean(TLogWebCommon.class);
            try {
                tLogWebCommon.preHandle(r);
                //把traceId放入response的header，为了方便有些人有这样的需求，从前端拿整条链路的traceId
                q.addHeader(TLogConstants.TLOG_TRACE_KEY, TLogContext.getTraceId());
                chain.doFilter(request, response);

            } finally {
                tLogWebCommon.afterCompletion();
            }
        } else {
            chain.doFilter(request, response);

        }
    }


}
