package cc.flyflow.web.config;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import dm.jdbc.driver.DmdbNClob;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-08-23 17:44
 */
@Configuration
public class MessageConverterConfig {

    /**
     * 自定义序列化类型转换
     * 注：此处解决Long型转换后，前端js损失精度的问题，将Long型转换为字符串类型
     */
    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jackson2ObjectMapperBuilderCustomizer() {
        Jackson2ObjectMapperBuilderCustomizer customizer = jacksonObjectMapperBuilder ->
        {
             jacksonObjectMapperBuilder
                    .serializerByType(Long.class, ToStringSerializer.instance)
                    .serializerByType(Long.TYPE, ToStringSerializer.instance);
             //TODO  如果是达梦数据库 请打开注释
             jacksonObjectMapperBuilder.serializerByType(DmdbNClob.class,DmdbNClobToStringSerializer.instance);
        };
        return customizer;
    }

    /**
     *TODO  如果是达梦数据库 请打开注释
     */
    public static class DmdbNClobToStringSerializer extends JsonSerializer<DmdbNClob> {

        public static final DmdbNClobToStringSerializer instance=new DmdbNClobToStringSerializer();
        /**
         * Method that can be called to ask implementation to serialize
         * values of type this serializer handles.
         *
         * @param value       Value to serialize; can <b>not</b> be null.
         * @param gen         Generator used to output resulting Json content
         * @param serializers Provider that can be used to get serializers for
         *                    serializing Objects value contains, if any.
         */
        @Override
        public void serialize(DmdbNClob value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
            if (value != null) {
                gen.writeString((value.data));
            }
        }
    }
}
