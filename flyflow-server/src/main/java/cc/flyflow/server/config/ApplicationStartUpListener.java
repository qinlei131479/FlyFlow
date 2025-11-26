package cc.flyflow.server.config;

import cc.flyflow.inner.api.config.InnerConfig;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.utils.ReflectionsCache;
import cn.hutool.core.text.CharSequenceUtil;
import com.mybatisflex.core.query.QueryColumnBehavior;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.reflections.Reflections;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;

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
                    CharSequenceUtil.equalsAnyIgnoreCase(databaseProductName, "KingbaseES","DM DBMS", "Oracle", "PostgreSQL")) {
                //判断是否支持数据库层的sql递归
                InnerConfig.getInstance().setSupportRecursionRtDb(true);
                log.info("当前数据库支持SQL递归");
            }
        }


    }


}
