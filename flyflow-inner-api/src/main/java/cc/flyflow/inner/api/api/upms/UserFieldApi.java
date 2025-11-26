package cc.flyflow.inner.api.api.upms;

import cc.flyflow.outer.api.dto.third.UserFieldDto;

import java.util.List;
import java.util.Map;

/**
 * @className: UserFieldApi
 * @author: xiaoge
 * @date: 2025/9/28 16:39
 * @Version: 1.0
 * @description:
 */
public interface UserFieldApi {

    /**
     * 查询用户属性
     *
     * @return
     */
    List<UserFieldDto> queryUserFieldList();

    /**
     * 查询用户属性值
     *
     * @return
     */
    Map<String, String> queryUserFieldData(String userId);

}
