package cc.flyflow.upms.dto.menu;

import cc.flyflow.upms.enums.MenuTypeEnum;
import lombok.Data;

import java.util.List;

/**
 * 路由
 */
@Data
public class RouteBO {
    /**
     *
     */
    private String id;

    /**
     * 父菜单ID
     */
    private String parentId;

    /**
     * 菜单唯一标识
     */
    private String name;
    /**
     * 菜单名称
     */
    private String title;

    /**
     * 菜单类型(1-菜单；2-目录；3-外链；4-按钮权限)
     */
    private MenuTypeEnum type;

    /**
     * 路由路径(浏览器地址栏路径)
     */
    private String path;

    /**
     * 组件路径(vue页面完整路径，省略.vue后缀)
     */
    private String component;

    /**
     * 权限标识
     */
    private String perm;

    /**
     * 显示状态(1:显示;0:隐藏)
     */
    private Integer visible;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 菜单图标
     */
    private String icon;

    /**
     * 跳转路径
     */
    private String redirect;

    /**
     * 拥有路由的权限
     */
    private List<String> roles;

    private String roleId;
}
