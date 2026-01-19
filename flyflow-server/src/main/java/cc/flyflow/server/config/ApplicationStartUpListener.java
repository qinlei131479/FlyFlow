package cc.flyflow.server.config;

import cc.flyflow.inner.api.annos.WebRequestDecrypt;
import cc.flyflow.inner.api.annos.WebResponseEncrypt;
import cc.flyflow.inner.api.config.InnerConfig;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.inner.api.utils.ReflectionsCache;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.system.JavaRuntimeInfo;
import cn.hutool.system.SystemUtil;
import com.mybatisflex.core.query.QueryColumnBehavior;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.reflections.Reflections;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;
import org.springframework.util.ClassUtils;
import org.springframework.web.bind.annotation.*;

import javax.sql.DataSource;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 应用启动完成
 */
@Component
@Slf4j
public class ApplicationStartUpListener implements ApplicationListener<ApplicationReadyEvent> {


    @Resource
    private DataSource dataSource;

    @SneakyThrows
    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {

        String packageName = Node.class.getPackage().getName();

        Reflections reflections = new Reflections(packageName);
        ReflectionsCache.setReflections(reflections);
        log.info("应用启动完成");

        //mybatis flex  设置 in条件 如果只有一条数据 改为=查询
        QueryColumnBehavior.setSmartConvertInToEquals(true);
        //忽略null
        QueryColumnBehavior.setIgnoreFunction(a-> false);

        //初始化数据
        ApiStrategyFactory.getStrategy().initData();

        //检查是否是mysql8+
        checkIsMysql8Plus();

        //找到所有带有接口加解密的注解方法
//        findEncryptMethod();

        //jdk版本
        JavaRuntimeInfo javaRuntimeInfo = SystemUtil.getJavaRuntimeInfo();
        log.info("jdk版本：{} clas version:{}",javaRuntimeInfo.getVersion(),javaRuntimeInfo.getClassVersion());
    }

    public void findEncryptMethod(){
        ApplicationContext applicationContext = SpringUtil.getApplicationContext();
        Map<String, Object> controllerMap = applicationContext.getBeansWithAnnotation(RestController.class);


        List<String> requestUrl = new ArrayList<>();
        List<String> responseUrl = new ArrayList<>();

        //先检查请求方法
        for (Map.Entry<String, Object> entry : controllerMap.entrySet()) {
            Object value = entry.getValue();

            Class<?> userClass = ClassUtils.getUserClass(value.getClass());

            RequestMapping requestMapping = userClass.getAnnotation(RequestMapping.class);
            if (requestMapping == null) {
                continue;
            }
            String baseUrl = requestMapping.value()[0].replaceAll("/","");


            Method[] publicMethods = ReflectUtil.getPublicMethods(userClass);
            for (Method publicMethod : publicMethods) {

                GetMapping getMapping = publicMethod.getAnnotation(GetMapping.class);
                DeleteMapping deleteMapping = publicMethod.getAnnotation(DeleteMapping.class);
                PostMapping postMapping = publicMethod.getAnnotation(PostMapping.class);
                PutMapping putMapping = publicMethod.getAnnotation(PutMapping.class);

                String url = null;
                if (getMapping != null) {
                    url = getMapping.value()[0];
                }else if (deleteMapping != null) {
                    url = deleteMapping.value()[0];
                } else if (postMapping != null) {
                    url = postMapping.value()[0];
                } else if (putMapping != null) {
                    url =putMapping.value()[0];
                }

                WebRequestDecrypt requestDecrypt = publicMethod.getAnnotation(WebRequestDecrypt.class);
                WebResponseEncrypt responseEncrypt = publicMethod.getAnnotation(WebResponseEncrypt.class);

                if (requestDecrypt != null) {

                    requestUrl.add(StrUtil.format("{}/{}",baseUrl,StrUtil.startWith(url,"/")?StrUtil.sub(url,1,url.length()):url));

                }
                if (responseEncrypt != null) {

                    responseUrl.add(StrUtil.format("{}/{}",baseUrl,StrUtil.startWith(url,"/")?StrUtil.sub(url,1,url.length()):url));

                }
            }
        }

        log.info("请求参数加密的地址有：{}", JsonUtil.toJSONString(requestUrl));
        log.info("请求返回值加密的地址有：{}", JsonUtil.toJSONString(responseUrl));
    }

    /**
     * 检查当前数据库是否是mysql8+
     *
     * @return
     */
    @SneakyThrows
    private void checkIsMysql8Plus() {

        try (
                Connection connection = dataSource.getConnection();
        ) {

            DatabaseMetaData metaData = connection.getMetaData();

            int databaseMajorVersion = metaData.getDatabaseMajorVersion();


            String databaseProductName = metaData.getDatabaseProductName();

            log.info("数据库名称：{}", databaseProductName);
            InnerConfig.getInstance().setSupportRecursionRtDb(false);

            if ((databaseMajorVersion >= 8 && CharSequenceUtil.containsAnyIgnoreCase(databaseProductName, "mysql")) ||
                    CharSequenceUtil.equalsAnyIgnoreCase(databaseProductName, "DM DBMS", "Microsoft SQL Server","Oracle", "PostgreSQL")) {
                //判断是否支持数据库层的sql递归
                InnerConfig.getInstance().setSupportRecursionRtDb(true);
                log.info("当前数据库支持SQL递归");
            }
        }


    }


}
