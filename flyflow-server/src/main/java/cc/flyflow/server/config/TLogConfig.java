package cc.flyflow.server.config;

import cc.flyflow.server.tlog.TLogFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/11/27 9:26
 */
@Configuration
public class TLogConfig {
    @Bean
    public FilterRegistrationBean<TLogFilter> loggingFilter() {
        FilterRegistrationBean<TLogFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new TLogFilter());
        registrationBean.addUrlPatterns("/*");
        return registrationBean;
    }

}
