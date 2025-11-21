package cc.flyflow.upms.dto.request.workdate;

import lombok.Data;

import java.util.Date;

/**
 * @className: CreateWorkDateParam
 * @author: xiaoge
 * @date: 2025/9/29 11:25
 * @Version: 1.0
 * @description:
 */
@Data
public class WorkDateParam {


    /**
     * 日期
     */
    private Date date;
    /**
     * 类型 1工作日 2休息日
     */
    private Integer type;
}
