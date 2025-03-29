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

    /**
     * 查询所有的工作日配置
     *
     * @param year
     * @return
     */
    R queryAll(int year);

    /**
     * 新增日期
     *
     * @param workDate
     * @return
     */
    R create(WorkDate workDate);

    /**
     * 修改
     * @param workDate
     * @return
     */
    R edit(WorkDate workDate);

    /**
     * 删除
     * @param workDate
     * @return
     */
    R delete(WorkDate workDate);
}
