package cc.flyflow.outer.api.sync.api.third;

import cc.flyflow.outer.api.dto.third.UserDto;

import java.util.Map;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/6/16 20:56
 */
public interface LoginApi {

    /**
     * 普通code登录
     *
     * @param code
     * @return
     */
    String getUserIdByCode(String code);

    /**
     * 这个方法 主要是企微那里 登录之后获取手机号
     *
     * @param code
     * @return
     */
    UserDto getUserDtoByCode(String code);

    /**
     * 扫码code登录
     *
     * @param code
     * @return
     */
    String getUserIdByScanCode(String code);

    /**
     * 获取登录参数
     *
     * @param param
     * @return
     */
    Object getLoginParam(Map<String, Object> param);

}
