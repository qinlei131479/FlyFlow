package cc.flyflow.biz.strategy.report.impl;

import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.biz.strategy.report.ReportStrategy;
import cc.flyflow.biz.utils.DbUtil;
import cc.flyflow.common.dto.flow.FormItemVO;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.anyline.entity.DataRow;
import org.anyline.service.AnylineService;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class MySqlDbReportStrategy implements ReportStrategy, InitializingBean {



    @Resource
    public AnylineService anylineService;

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet("mysql");
    }

    /**
     * 创建数据库表
     *
     * @param formItemVOList
     * @param processName
     * @param uniqueId
     * @return
     */
    @Override
    public void createDbTable(List<FormItemVO> formItemVOList, String processName, String uniqueId) {
        DbUtil.createDbTable(formItemVOList, uniqueId,processName);
    }

    /**
     * 修改表结构
     *
     * @param formItemVOList
     * @param processName
     * @param uniqueId
     * @return
     */
    @Override
    public void updateDbTable(List<FormItemVO> formItemVOList, String processName, String uniqueId) {
        DbUtil.addColumn(formItemVOList,uniqueId,processName);

    }

    /**
     * 保存报表数据到数据库
     *
     * @param formItemVOList
     * @param processInstanceRecord
     * @param uniqueId
     * @param paramMap
     * @return
     */
    @Override
    public void saveDataToDb(List<FormItemVO> formItemVOList, ProcessInstanceRecord processInstanceRecord, String uniqueId, Map<String, Object> paramMap) {
        DataRow dataRow = FormStrategyFactory.buildInsertSql(formItemVOList, processInstanceRecord.getFlowId(),
                processInstanceRecord.getProcessInstanceId(),
                paramMap, processInstanceRecord.getTenantId(),
                processInstanceRecord.getStatus(), processInstanceRecord.getUserId());

        anylineService.insert(StrUtil.format("tb_{}",uniqueId), dataRow);
    }

    /**
     * 修改报表数据
     *
     * @param formItemVOList
     * @param flowId
     * @param processInstanceId
     * @param uniqueId
     * @param paramMap
     * @param status
     * @param result
     * @param finishTime
     * @return
     */
    @Override
    public void updateDataToDb(List<FormItemVO> formItemVOList, String flowId, String processInstanceId, String uniqueId, Map<String, Object> paramMap, Integer status, Integer result, Date finishTime) {
        String tenantId = TenantUtil.get();

        //查询报表行数据
        DataRow dataRow = anylineService.query(StrUtil.format("tb_{}",uniqueId),
                StrUtil.format("process_instance_id:{}", processInstanceId),
                StrUtil.format("tenant_id:{}", tenantId)
        );
        FormStrategyFactory.buildUpdateSql(formItemVOList,
                paramMap, status,
                result, dataRow, finishTime
        );
        anylineService.update(dataRow);
    }
}
