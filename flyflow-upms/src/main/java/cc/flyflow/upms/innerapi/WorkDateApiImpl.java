package cc.flyflow.upms.innerapi;

import cc.flyflow.inner.api.api.upms.WorkDateApi;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.service.IWorkDateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * @className: WorkDateApiImpl
 * @author: xiaoge
 * @date: 2025/9/28 22:37
 * @Version: 1.0
 * @description:
 */
@Component
@RequiredArgsConstructor
public class WorkDateApiImpl implements WorkDateApi {

    private final IWorkDateService workDateService;

    /**
     * 根据当前日期计算多少个工作日之后的日期
     *
     * @param day
     * @param startDate
     * @return
     */
    @Override
    public R<Date> getDueDateFromNow(int day, Date startDate) {
        return workDateService.getDueDateFromNow(day, startDate);
    }
}
