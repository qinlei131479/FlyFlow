package cc.flyflow.biz.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.common.dto.flow.FormItemVO;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.anyline.metadata.Column;
import org.anyline.metadata.Index;
import org.anyline.metadata.Table;
import org.anyline.service.AnylineService;

import java.util.List;

/**
 * 数据库操作
 */
@Slf4j
public class DbUtil {

    /**
     * 创建数据库表--记录数据
     *
     * @param formItemVOS
     * @param uniqueId
     * @param processName
     */
    @SneakyThrows
    public static void createDbTable(List<FormItemVO> formItemVOS, String uniqueId, String processName) {

        AnylineService anylineService = SpringUtil.getBean(AnylineService.class);

        Table table = FormStrategyFactory.buildDDLSql(formItemVOS, uniqueId, StrUtil.format("流程报表：{}",processName));
        anylineService.ddl().create(table);

        //添加索引
        List<Index> dbIndexList = FormStrategyFactory.getDbIndexList(formItemVOS, uniqueId);
        for (Index index : dbIndexList) {
            index.setTable(table);


            anylineService.ddl().add(index);
        }


    }

    /**
     * 删除表
     * @param uniqueId  表名字唯一id
     */
    @SneakyThrows
    public static void dropTable(String uniqueId){
        AnylineService anylineService = SpringUtil.getBean(AnylineService.class);

        Table table = anylineService.metadata().table(StrUtil.format("tb_{}", uniqueId));
        if (table != null) {
            anylineService.drop(table);
        }

    }

    /**
     * 添加列
     *
     * @param formItemVOS
     * @param uniqueId
     * @param processName
     */
    @SneakyThrows
    public static void addColumn(List<FormItemVO> formItemVOS, String uniqueId, String processName) {

        AnylineService anylineService = SpringUtil.getBean(AnylineService.class);


        Table table = anylineService.metadata().table(StrUtil.format("tb_{}", uniqueId));
        if (table == null) {
            //表不存在
            createDbTable(formItemVOS, uniqueId, processName);
            table = anylineService.metadata().table(StrUtil.format("tb_{}", uniqueId));
        }
        for (FormItemVO formItemVO : formItemVOS) {
            Column column = table.getColumn(formItemVO.getId());
            if (column != null) {
                continue;
            }
            //新增字段
            List<Column> dbDDLColumn = FormStrategyFactory.getStrategy(formItemVO.getType()).getDbDDLColumn(formItemVO);
            for (Column c : dbDDLColumn) {
                table.addColumn(c);
                anylineService.ddl().alter(table);


            }
            List<Index> dbInex = FormStrategyFactory.getStrategy(formItemVO.getType()).getDbInex(formItemVO);
            if(CollUtil.isNotEmpty(dbInex)){
                for (Index index : dbInex) {
                    index.setTable(table);


                    anylineService.ddl().add(index);
                }
            }
        }

    }
}
