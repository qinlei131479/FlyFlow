package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.WorkDate;
import cc.flyflow.common.dto.R;
import com.mybatisflex.core.service.IService;

import java.util.Date;

/**
 * 工作日
 */
public interface IWorkDateService extends IService<WorkDate> {

    /**
     * 根据当前日期计算多少个工作日之后的日期
     *
     * @param day
     * @param startDate
     * @return
     */
    R<Date> getDueDateFromNow(int day, Date startDate);


}
