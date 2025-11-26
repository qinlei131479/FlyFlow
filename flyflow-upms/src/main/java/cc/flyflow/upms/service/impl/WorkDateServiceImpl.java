package cc.flyflow.upms.service.impl;

import cc.flyflow.inner.api.entity.BaseEntity;
import cc.flyflow.outer.api.constants.WorkDateTypeEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.dto.request.workdate.WorkDateParam;
import cc.flyflow.upms.entity.WorkDate;
import cc.flyflow.upms.mapper.WorkDateMapper;
import cc.flyflow.upms.service.IWorkDateService;
import cc.flyflow.upms.service.SyncTenantApi;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.mybatisflex.core.tenant.TenantManager;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author xiaoge
 */
@Component
@Slf4j
public class WorkDateServiceImpl extends ServiceImpl<WorkDateMapper, WorkDate> implements IWorkDateService, SyncTenantApi {



    /**
     * 根据当前日期计算多少个工作日之后的日期
     *
     * @param day
     * @param startDate
     * @return
     */
    @Override
    public R<Date> getDueDateFromNow(int day, Date startDate) {
        return TenantManager.withoutTenantCondition(() -> {


            Date current = ObjectUtil.defaultIfNull(startDate, new Date());

            List<WorkDate> workDateList = this.queryChain()
                    .orderBy(WorkDate::getDate, true)
                    .ge(WorkDate::getDate, DateUtil.offsetDay(current, -1))
                    .list();
            Map<String, Integer> dateTypeMap =
                    workDateList.stream().collect(Collectors.toMap(w -> DateUtil.formatDate(w.getDate()),
                            WorkDate::getType));
            int num = 0;
            int index = 1;
            while (num < day) {


                //增加天数
                DateTime dateTime = DateUtil.offsetDay(current, index);
                //获取到星期几
                int i = DateUtil.dayOfWeek(dateTime);
                if (i == 1 || i == 7) {
                    //周日 周六
                    //判断是否是工作日加班
                    num = getNumOfWeekend(dateTypeMap, dateTime, num);
                } else {
                    //判断周一到周五是否是休息日
                    num = getNumOfWeekDay(dateTypeMap, dateTime, num);
                }

                index++;

            }

            return R.success(DateUtil.offsetDay(current, index - 1));
        });
    }

    /**
     * 判断周一到周五是否是休息日
     *
     * @param dateTypeMap
     * @param dateTime
     * @param num
     * @return
     */
    private static int getNumOfWeekDay(Map<String, Integer> dateTypeMap, DateTime dateTime, int num) {
        Integer type = dateTypeMap.get(DateUtil.formatDate(dateTime));
        if (type == null || WorkDateTypeEnum.WORK.getValue() == type.intValue()) {
            num++;
        }
        return num;
    }

    /**
     * 判断周末是否是工作日
     *
     * @param dateTypeMap
     * @param dateTime
     * @param num
     * @return
     */
    private static int getNumOfWeekend(Map<String, Integer> dateTypeMap, DateTime dateTime, int num) {
        Integer type = dateTypeMap.get(DateUtil.formatDate(dateTime));
        if (type != null && WorkDateTypeEnum.WORK.getValue() == type.intValue()) {
            num++;
        }
        return num;
    }

    /**
     * 查询所有的工作日配置
     *
     * @param year
     * @return
     */
    @Override
    public R<List<WorkDate>> queryAll(int year) {
        DateTime d1 = DateUtil.parseDate(CharSequenceUtil.format("{}-01-01", year));
        DateTime d2 = DateUtil.parseDate(CharSequenceUtil.format("{}-01-01", year + 1));
        List<WorkDate> workDateList = this.queryChain()
                .orderBy(WorkDate::getDate, true)
                .ge(WorkDate::getDate, d1
                )
                .lt(WorkDate::getDate, d2
                )
                .list();
        return R.success(workDateList);
    }

    /**
     * 新增日期
     *
     * @param workDate
     * @return
     */
    @Override
    public R<Object> create(WorkDateParam workDate) {

        Date date = workDate.getDate();
        if (date == null) {
            return R.fail("日期不能为空");
        }
        List<WorkDate> workDateList = this.queryChain()
                .orderBy(WorkDate::getDate, true)
                .eq(WorkDate::getDate, date
                )
                .list();
        if (!workDateList.isEmpty()) {
            return R.fail("该日期已存在");
        }
        WorkDate entity = new WorkDate();
        entity.setDate(workDate.getDate());
        entity.setType(workDate.getType());


        this.save(entity);
        return R.success();
    }

    /**
     * 修改
     *
     * @param workDate
     * @return
     */
    @Override
    public R<Object> edit(WorkDateParam workDate) {
        Date date = workDate.getDate();
        if (date == null) {
            return R.fail("日期不能为空");
        }
        this.updateChain()

                .eq(WorkDate::getDate, date
                )
                .set(WorkDate::getType, workDate.getType()
                )
                .update();

        return R.success();
    }

    /**
     * 删除
     *
     * @param workDate
     * @return
     */
    @Override
    public R<Object> delete(BaseEntity workDate) {

        this.updateChain()
                .eq(WorkDate::getId, workDate.getId()).remove();

        return R.success();
    }

    @Override
    public void syncTenantData(String tenantId) {
        TenantManager.withoutTenantCondition(()->{
            List<WorkDate> workDateList = this.queryChain()
                    .eq(WorkDate::getTenantId, "default")
                    .list();
            for (WorkDate workDate : workDateList) {
                workDate.setId(null);
                workDate.setCreateTime(null);
                workDate.setUpdateTime(null);
                workDate.setTenantId(tenantId);
                this.save(workDate);
            }
        });
    }
}
