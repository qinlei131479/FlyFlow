package cc.flyflow.biz.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author zhj
 */
@Slf4j
@Component
public class MyBatisPlusConfig {
    /**
     * 配置mybatis plus 拦截器
     * @return
     */
//    @Bean
//    public MybatisPlusInterceptor mybatisPlusInterceptor(){
//        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
//
//
//
//        //多租户
//        TenantLineInnerInterceptor tenantInterceptor = new TenantLineInnerInterceptor();
//        tenantInterceptor.setTenantLineHandler(new TenantLineHandler(){
//            /**
//             * 获取租户 ID 值表达式，只支持单个 ID 值
//             * <p>
//             *
//             * @return 租户 ID 值表达式
//             */
//            @Override
//            public Expression getTenantId() {
//                String s = TenantUtil.get();
//                return new StringValue(s);
//            }
//
//            /**
//             * 获取租户字段名
//             * <p>
//             * 默认字段名叫: tenant_id
//             *
//             * @return 租户字段名
//             */
//            @Override
//            public String getTenantIdColumn() {
//                return "tenant_id_col";
//            }
//
//            /**
//             * 根据表名判断是否忽略拼接多租户条件
//             * <p>
//             * 默认都要进行解析并拼接多租户条件
//             *
//             * @param tableName 表名
//             * @return 是否忽略, true:表示忽略，false:需要解析并拼接多租户条件
//             */
//            @Override
//            public boolean ignoreTable(String tableName) {
//
//                String tablePrefix = SpringUtil.getProperty("mybatis-plus.global-config.db-config.table-prefix");
//
//                return StrUtil.equalsAny(tableName,
//                        StrUtil.format("{}{}",tablePrefix,"tenant"),
//                        StrUtil.format("{}{}",tablePrefix,"menu_template")
//                );
//            }
//        });
//        interceptor.addInnerInterceptor(tenantInterceptor);
//
//        DynamicTableNameInnerInterceptor dynamicTableNameInnerInterceptor = new DynamicTableNameInnerInterceptor();
//        dynamicTableNameInnerInterceptor.setTableNameHandler((sql, tableName) -> {
//
//            if(StrUtil.containsAnyIgnoreCase(sql,"WITH RECURSIVE")){
//                return tableName;
//            }
//
//            String tablePrefix = SpringUtil.getProperty("mybatis-plus.global-config.db-config.table-prefix");
//            if(StrUtil.startWith(tableName,tablePrefix)){
//                return tableName;
//            }
//
//            return StrUtil.format("{}{}",tablePrefix,tableName);
//        });
//        interceptor.addInnerInterceptor(dynamicTableNameInnerInterceptor);
//        //添加分页插件
//        PaginationInnerInterceptor innerInterceptor = new PaginationInnerInterceptor(DbType.MYSQL);
//        innerInterceptor.setMaxLimit(Long.valueOf(PAGE_MAX_COUNT));
//        interceptor.addInnerInterceptor(innerInterceptor);
//
//
//        return interceptor;
//    }
//
//



}
