package cc.flyflow.biz.vo.apilog;

import cc.flyflow.biz.entity.ApiLog;
import lombok.Data;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/11/27 21:00
 */
@Data
public class ApiLogResultVo extends ApiLog {

    /**
     * 用户姓名
     */
    private String userName;

}
