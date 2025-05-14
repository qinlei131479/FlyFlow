package cc.flyflow.biz.middle;

import cc.flyflow.biz.middle.dto.ReportMqDto;
import cc.flyflow.biz.service.IProcessInstanceRecordService;
import cc.flyflow.biz.strategy.report.ReportStrategyFactory;
import jakarta.annotation.PostConstruct;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/7/6 8:57
 */
@Component
@Slf4j
public class ReportAsyncHandler {

    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;


    @Resource
    private Executor flyflowThreadPoolConfig;

    //TODO 发送mq队列  排队  为了第三方接口有qps 建议对接第三方接口时使用mq限流
    private static final LinkedBlockingQueue<ReportMqDto> QUEUE = new LinkedBlockingQueue<>();


    @PostConstruct
    public void init() {
        flyflowThreadPoolConfig.execute(() -> {
            while (true) {
                try {
                    ReportMqDto reportMqDto = QUEUE.take();
                    if (reportMqDto.getOperType() == ReportMqDto.CREATE) {
                        ReportStrategyFactory.createDbTable(reportMqDto.getFormItemVOList(), reportMqDto.getName(), reportMqDto.getUniqueId());

                    }
                    if (reportMqDto.getOperType() == ReportMqDto.UPDATE) {
                        ReportStrategyFactory.updateDbTable(reportMqDto.getFormItemVOList(), reportMqDto.getName(), reportMqDto.getUniqueId());

                    }
                    if (reportMqDto.getOperType() == ReportMqDto.SAVE_DATA) {
                        ReportStrategyFactory.saveDataToDb(reportMqDto.getFormItemVOList(), reportMqDto.getProcessInstanceRecord(), reportMqDto.getUniqueId(),
                                reportMqDto.getParamMap()
                        );
                    }
                    if (reportMqDto.getOperType() == ReportMqDto.UPDATE) {
                        ReportStrategyFactory.updateDataToDb(reportMqDto.getFormItemVOList(), reportMqDto.getFlowId(), reportMqDto.getProcessInstanceId(),
                                reportMqDto.getUniqueId(), reportMqDto.getParamMap(), reportMqDto.getStatus(),
                                reportMqDto.getResult(), reportMqDto.getFinishTime(), reportMqDto.getUserId());
                    }

                } catch (Exception e) {
                    log.warn("报表数据异常", e);
                }
            }
        });

    }

    @SneakyThrows
    public void addReportMqDto(ReportMqDto reportMqDto) {
        QUEUE.put(reportMqDto);
    }


}
