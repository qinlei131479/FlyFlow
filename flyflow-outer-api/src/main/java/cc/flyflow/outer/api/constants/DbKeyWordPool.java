package cc.flyflow.outer.api.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * 数据库关键字
 * @author xiaoge
 * @version 1.0
 * @date 2024/11/6 11:15
 */
@NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
public class DbKeyWordPool {
    public static final String UPDATE_TIME = "update_time";
    public static final String STATUS = "status";
    public static final String VARCHAR = "varchar";
    public static final String DATE_TIME = "datetime";

}
