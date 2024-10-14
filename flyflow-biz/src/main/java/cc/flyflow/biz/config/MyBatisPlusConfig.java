package cc.flyflow.biz.config;

import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import com.baomidou.mybatisplus.extension.plugins.inner.DynamicTableNameInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.StringValue;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Objects;
import java.util.function.Supplier;

import static cc.flyflow.common.constants.FlyFlowConstant.PAGE_MAX_COUNT;

/**
 * @author zhj
 */
@Slf4j
@Component
public class MyBatisPlusConfig implements MetaObjectHandler {
    /**
     * 配置mybatis plus 拦截器
     * @return
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor(){
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();



        //多租户
        TenantLineInnerInterceptor tenantInterceptor = new TenantLineInnerInterceptor();
        tenantInterceptor.setTenantLineHandler(new TenantLineHandler(){
            /**
             * 获取租户 ID 值表达式，只支持单个 ID 值
             * <p>
             *
             * @return 租户 ID 值表达式
             */
            @Override
            public Expression getTenantId() {
                String s = TenantUtil.get();
                return new StringValue(s);
            }

            /**
             * 根据表名判断是否忽略拼接多租户条件
             * <p>
             * 默认都要进行解析并拼接多租户条件
             *
             * @param tableName 表名
             * @return 是否忽略, true:表示忽略，false:需要解析并拼接多租户条件
             */
            @Override
            public boolean ignoreTable(String tableName) {

                String tablePrefix = SpringUtil.getProperty("mybatis-plus.global-config.db-config.table-prefix");

                return StrUtil.equalsAny(tableName,
                        StrUtil.format("{}{}",tablePrefix,"tenant"),
                        StrUtil.format("{}{}",tablePrefix,"menu_template")
                );
            }
        });
        interceptor.addInnerInterceptor(tenantInterceptor);

        DynamicTableNameInnerInterceptor dynamicTableNameInnerInterceptor = new DynamicTableNameInnerInterceptor();
        dynamicTableNameInnerInterceptor.setTableNameHandler((sql, tableName) -> {

            if(StrUtil.containsAnyIgnoreCase(sql,"WITH RECURSIVE")){
                return tableName;
            }

            String tablePrefix = SpringUtil.getProperty("mybatis-plus.global-config.db-config.table-prefix");
            if(StrUtil.startWith(tableName,tablePrefix)){
                return tableName;
            }

            return StrUtil.format("{}{}",tablePrefix,tableName);
        });
        interceptor.addInnerInterceptor(dynamicTableNameInnerInterceptor);
        //添加分页插件
        PaginationInnerInterceptor innerInterceptor = new PaginationInnerInterceptor(DbType.MYSQL);
        innerInterceptor.setMaxLimit(Long.valueOf(PAGE_MAX_COUNT));
        interceptor.addInnerInterceptor(innerInterceptor);


        return interceptor;
    }

    @Override
    public void insertFill(MetaObject metaObject) {
        Date date = new Date();
        this.strictInsertFill(metaObject, "createTime", Date.class, date);
        this.strictInsertFill(metaObject, "updateTime", Date.class, date);
        this.strictInsertFill(metaObject, "delFlag", Integer.class, 0);

    }

    @Override
    public void updateFill(MetaObject metaObject) {
        Date date = new Date();

        this.strictUpdateFill(metaObject, "updateTime", Date.class,date);
    }

    /**
     * 严格模式填充策略,默认有值不覆盖,如果提供的值为null也不填充
     *
     * @param metaObject metaObject meta object parameter
     * @param fieldName  java bean property name
     * @param fieldVal   java bean property value of Supplier
     * @return this
     * @since 3.3.0
     */
    @Override
    public MetaObjectHandler strictFillStrategy(MetaObject metaObject, String fieldName, Supplier<?> fieldVal) {
//        if (metaObject.getValue(fieldName) == null) { //此处注释了 是为了insert和update强制生效
            Object obj = fieldVal.get();
            if (Objects.nonNull(obj)) {
                metaObject.setValue(fieldName, obj);
            }
//        }
        return this;
    }




}
