package cc.flyflow.biz.utils;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.entity.MenuTemplate;
import cc.flyflow.common.dto.third.UserDto;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class DataUtil {
    /**
     * 判断直线是否相交矩形
     *
     * @param linePointX1
     * @param linePointY1
     * @param linePointX2
     * @param linePointY2
     * @param rectangleLeftTopX
     * @param rectangleLeftTopY
     * @param rectangleRightBottomX
     * @param rectangleRightBottomY
     * @return
     */
    public static boolean isLineIntersectRectangle(double linePointX1,
                                                   double linePointY1,
                                                   double linePointX2,
                                                   double linePointY2,
                                                   double rectangleLeftTopX,
                                                   double rectangleLeftTopY,
                                                   double rectangleRightBottomX,
                                                   double rectangleRightBottomY) {
        double lineHeight = linePointY1 - linePointY2;
        double lineWidth = linePointX2 - linePointX1;
        double t1 = lineHeight * rectangleLeftTopX + lineWidth * rectangleLeftTopY;
        double t2 = lineHeight * rectangleRightBottomX + lineWidth * rectangleRightBottomY;
        double t3 = lineHeight * rectangleLeftTopX + lineWidth * rectangleRightBottomY;
        double t4 = lineHeight * rectangleRightBottomX + lineWidth * rectangleLeftTopY;
        double c = linePointX1 * linePointY2 - linePointX2 * linePointY1;
        if ((t1 + c >= 0 && t2 + c <= 0)
                || (t1 + c <= 0 && t2 + c >= 0)
                || (t3 + c >= 0 && t4 + c <= 0)
                || (t3 + c <= 0 && t4 + c >= 0)) {
            if (rectangleLeftTopX > rectangleRightBottomX) {
                double temp = rectangleLeftTopX;
                rectangleLeftTopX = rectangleRightBottomX;
                rectangleRightBottomX = temp;
            }

            if (rectangleLeftTopY < rectangleRightBottomY) {
                double temp1 = rectangleLeftTopY;
                rectangleLeftTopY = rectangleRightBottomY;
                rectangleRightBottomY = temp1;
            }

            if ((linePointX1 < rectangleLeftTopX && linePointX2 < rectangleLeftTopX)
                    || (linePointX1 > rectangleRightBottomX && linePointX2 > rectangleRightBottomX)
                    || (linePointY1 > rectangleLeftTopY && linePointY2 > rectangleLeftTopY)
                    || (linePointY1 < rectangleRightBottomY && linePointY2 < rectangleRightBottomY)) {
                return false;
            } else {
                return true;
            }
        } else {
            return false;
        }
    }


    /**
     * 根据当前菜单id，向下查找所有的菜单
     *
     * @param menuId
     * @param allMenuList
     * @return 返回包括自己在内的所有子级菜单
     */
    public static List<MenuTemplate> selectChildrenByMenu(long menuId, List<MenuTemplate> allMenuList) {
        List<MenuTemplate> list = new ArrayList<>();
        list.add(allMenuList.stream().filter(w -> w.getId().longValue() == menuId).findFirst().get());

        List<MenuTemplate> collect = allMenuList.stream().filter(w -> w.getParentId().longValue() == menuId).collect(Collectors.toList());
        if (CollUtil.isEmpty(collect)) {
            return list;
        }
        for (MenuTemplate dept : collect) {
            List<MenuTemplate> depts = selectChildrenByMenu(dept.getId(), allMenuList);
            list.addAll(depts);
        }
        return list;

    }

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
        if (StrUtil.isBlank(user.getParentId())) {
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
        if (StrUtil.isBlank(parentId)) {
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

        Set<String> set=new LinkedHashSet<>();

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
