package cc.flyflow.biz.vo.apilog;

import cc.flyflow.biz.entity.ApiLog;
import lombok.Data;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/11/27 21:00
 */
@Data
public class ApiLogResultVo extends ApiLog {

    /**
     * 用户姓名
     */
    private String userName;

}
