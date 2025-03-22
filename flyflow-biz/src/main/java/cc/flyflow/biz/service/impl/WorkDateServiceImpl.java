package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.WorkDate;
import cc.flyflow.biz.mapper.WorkDateMapper;
import cc.flyflow.biz.service.IWorkDateService;
import cc.flyflow.common.constants.WorkDateTypeEnum;
import cc.flyflow.common.dto.R;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.mybatisflex.core.tenant.TenantManager;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Slf4j
public class WorkDateServiceImpl extends ServiceImpl<WorkDateMapper, WorkDate> implements IWorkDateService {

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


            Date current = new Date();
            if (startDate != null) {
                current = startDate;
            }
            List<WorkDate> workDateList = this.queryChain()
                    .orderBy(WorkDate::getDate, true)
                    .ge(WorkDate::getDate, DateUtil.offsetDay(current, -1))
                    .list();
            Map<String, Integer> dateTypeMap =
                    workDateList.stream().collect(Collectors.toMap(w -> DateUtil.formatDate(w.getDate()),
                            WorkDate::getType));
            int num = 0;
            int index = 1;
            while (true) {
                if (num >= day) {
                    break;
                }

                //增加天数
                DateTime dateTime = DateUtil.offsetDay(current, index);
                //获取到星期几
                int i = DateUtil.dayOfWeek(dateTime);
                if (i == 1 || i == 7) {
                    //周日 周六
                    //判断是否是工作日加班
                    Integer type = dateTypeMap.get(DateUtil.formatDate(dateTime));
                    if (type != null && WorkDateTypeEnum.WORK.getValue() == type.intValue()) {
                        num++;
                    }
                } else {
                    //判断周一到周五是否是休息日
                    Integer type = dateTypeMap.get(DateUtil.formatDate(dateTime));
                    if (type == null || WorkDateTypeEnum.WORK.getValue() == type.intValue()) {
                        num++;
                    }
                }

                index++;

            }

            return R.success(DateUtil.offsetDay(current, index - 1));
        });
    }
}
