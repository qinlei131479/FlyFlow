package cc.flyflow.inner.api.api.upms;

import cc.flyflow.outer.api.dto.R;

import java.util.Date;

/**
 * @className: WorkDateApi
 * @author: xiaoge
 * @date: 2025/9/28 22:36
 * @Version: 1.0
 * @description:
 */
public interface WorkDateApi {
    /**
     * 根据当前日期计算多少个工作日之后的日期
     *
     * @param day
     * @return
     */
    R<Date> getDueDateFromNow(int day, Date startDate);


}
