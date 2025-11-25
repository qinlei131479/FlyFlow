package cc.flyflow.upms.innerapi;

import cc.flyflow.inner.api.api.upms.UserFieldApi;
import cc.flyflow.outer.api.dto.third.UserFieldDto;
import cc.flyflow.upms.entity.UserField;
import cc.flyflow.upms.entity.UserFieldData;
import cc.flyflow.upms.service.ILocalUserFieldDataService;
import cc.flyflow.upms.service.ILocalUserFieldService;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.mybatisflex.core.query.QueryWrapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @className: UserFieldApiImpl
 * @author: xiaoge
 * @date: 2025/9/28 16:39
 * @Version: 1.0
 * @description:
 */
@Component
public class UserFieldApiImpl implements UserFieldApi {
    /**
     * 查询用户属性
     *
     * @return
     */
    @Override
    public List<UserFieldDto> queryUserFieldList() {
        ILocalUserFieldService userFieldService = SpringUtil.getBean(ILocalUserFieldService.class);
        List<UserField> list = userFieldService.list();
        return BeanUtil.copyToList(list, UserFieldDto.class);
    }

    /**
     * 查询用户属性值
     *
     * @param userId
     * @return
     */
    @Override
    public Map<String, String> queryUserFieldData(String userId) {
        ILocalUserFieldDataService userFieldDataService = SpringUtil.getBean(ILocalUserFieldDataService.class);
        List<UserFieldData> userFieldDataList = userFieldDataService.list(QueryWrapper.create().eq(UserFieldData::getUserId, userId));
        return userFieldDataList.stream().collect(Collectors.toMap(UserFieldData::getKey, UserFieldData::getData));
    }
}
