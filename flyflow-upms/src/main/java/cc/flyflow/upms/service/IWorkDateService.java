package cc.flyflow.upms.service;

import cc.flyflow.inner.api.entity.BaseEntity;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.dto.request.workdate.WorkDateParam;
import cc.flyflow.upms.entity.WorkDate;
import com.mybatisflex.core.service.IService;

import java.util.Date;
import java.util.List;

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
    R<List<WorkDate>> queryAll(int year);

    /**
     * 新增日期
     *
     * @param workDate
     * @return
     */
    R<Object> create(WorkDateParam workDate);

    /**
     * 修改
     *
     * @param workDate
     * @return
     */
    R<Object> edit(WorkDateParam workDate);

    /**
     * 删除
     *
     * @param workDate
     * @return
     */
    R<Object> delete(BaseEntity workDate);
}
