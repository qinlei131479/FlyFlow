package com.cxygzl.biz.utils;

import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.cxygzl.biz.form.FormStrategyFactory;
import com.cxygzl.common.dto.flow.FormItemVO;
import lombok.extern.slf4j.Slf4j;
import org.anyline.metadata.Column;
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
    public static void createDbTable(List<FormItemVO> formItemVOS, String uniqueId, String processName) {

        AnylineService anylineService = SpringUtil.getBean(AnylineService.class);

        try {
            Table table = FormStrategyFactory.buildDDLSql(formItemVOS, uniqueId, processName);
            anylineService.ddl().create(table);
        } catch (Exception e) {
            log.error("Error", e);
        }
    }

    /**
     * 添加列
     *
     * @param formItemVOS
     * @param uniqueId
     * @param processName
     */
    public static void addColumn(List<FormItemVO> formItemVOS, String uniqueId, String processName) {

        AnylineService anylineService = SpringUtil.getBean(AnylineService.class);

        try {

            Table table = anylineService.metadata().table(StrUtil.format("tb_{}", uniqueId), true);
            if (table == null) {
                //表不存在
                createDbTable(formItemVOS, uniqueId, processName);
                table = anylineService.metadata().table(StrUtil.format("tb_{}", uniqueId), true);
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
            }
        } catch (Exception e) {
            log.error("Error", e);
        }
    }
}
