package cc.flyflow.biz.utils;

import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.dto.third.UserDto;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class DataUtil {

    /**
     * 查找用户上级
     *
     * @param userId
     * @param level  层级
     * @return
     */
    public static String getUserParentLeaderIdAtFixLevel(String userId, int level, int circleNum) {

        UserDto user = ApiStrategyFactory.getStrategy().getUser(userId, null);
        if (user == null) {
            return null;
        }
        if (level == circleNum) {
            return user.getParentId();
        }
        if (CharSequenceUtil.isBlank(user.getParentId())) {
            return null;
        }
        return getUserParentLeaderIdAtFixLevel(user.getParentId(), level, circleNum + 1);

    }

    public static Set<String> getUserParentLeaderIdUntilFixLevel(String userId, int level, int circleNum) {

        Set<String> list = new LinkedHashSet<>();

        UserDto user = ApiStrategyFactory.getStrategy().getUser(userId, null);
        if (user == null) {
            return list;
        }
        String parentId = user.getParentId();
        if (CharSequenceUtil.isBlank(parentId)) {
            return list;
        }
        list.add(parentId);
        if (level == circleNum) {


            return list;
        }

        Set<String> childList = getUserParentLeaderIdUntilFixLevel(parentId, level, circleNum + 1);
        list.addAll(childList);
        return list;

    }

    /**
     * 或许指定层级的下级人员
     *
     * @param userId
     * @param level     层级
     * @param circleNum
     * @return
     */
    public static List<String> getUserChildIdAtFixLevel(String userId, int level, int circleNum) {

        List<String> childUserList = ApiStrategyFactory.getStrategy().getChildUserIdList(userId);
        if (CollUtil.isEmpty(childUserList)) {
            return new ArrayList<>();
        }


        if (level == circleNum) {
            return childUserList;
        }

        List<String> list = new ArrayList<>();

        for (String s : childUserList) {
            List<String> userChildIdAtFixLevel = getUserChildIdAtFixLevel(s, level, circleNum + 1);
            list.addAll(userChildIdAtFixLevel);
        }

        return list;

    }

    public static Set<String> getUserChildIdUntilFixLevel(String userId, int level, int circleNum) {

        Set<String> set = new LinkedHashSet<>();

        List<String> childUserList = ApiStrategyFactory.getStrategy().getChildUserIdList(userId);
        if (CollUtil.isEmpty(childUserList)) {
            return set;
        }


        set.addAll(childUserList);
        if (level == circleNum) {
            return set;
        }


        for (String s : childUserList) {
            Set<String> userChildIdAtFixLevel = getUserChildIdUntilFixLevel(s, level, circleNum + 1);
            set.addAll(userChildIdAtFixLevel);
        }

        return set;

    }

}
