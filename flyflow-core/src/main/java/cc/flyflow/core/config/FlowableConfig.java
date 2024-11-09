package cc.flyflow.core.config;

import cc.flyflow.core.mapper.CustomMapper;
import cn.hutool.core.collection.CollUtil;
import org.flowable.spring.SpringProcessEngineConfiguration;
import org.flowable.spring.boot.EngineConfigurationConfigurer;
import org.springframework.context.annotation.Configuration;

import java.util.HashSet;
import java.util.Set;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/5/19 20:05
 */
@Configuration
public class FlowableConfig implements EngineConfigurationConfigurer<SpringProcessEngineConfiguration> {
    @Override
    public void configure(SpringProcessEngineConfiguration springProcessEngineConfiguration) {
        //自定义sql
        Set<Class<?>> customMybatisMappers = new HashSet<>();
        customMybatisMappers.add(CustomMapper.class);
        springProcessEngineConfiguration.setCustomMybatisMappers(customMybatisMappers);
        springProcessEngineConfiguration.setCustomMybatisXMLMappers(CollUtil.newHashSet("mapper/core/CustomMapper" +
                ".xml"));
    }
}
