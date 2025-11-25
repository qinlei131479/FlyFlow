package cc.flyflow.upms.dto.request.menu;

import cc.flyflow.upms.enums.MenuTypeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @className: CreateMenuDto
 * @author: xiaoge
 * @date: 2025/9/28 15:07
 * @Version: 1.0
 * @description:
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class CreateMenuDto {


    /**
     * 父级菜单ID
     */
    private String parentId;

    /**
     * 菜单名称
     */
    private String name;

    /**
     * 菜单标题
     */
    private String title;


    /**
     * 菜单类型
     */
    private MenuTypeEnum type;

    /**
     * 路由路径
     */
    private String path;

    /**
     * 组件路径
     */
    private String component;

    /**
     * 排序序号
     */
    private Integer sort;

    /**
     * 是否可见(0-不可见 1-可见)
     */
    private Integer visible;

    /**
     * 菜单图标
     */
    private String icon;

    /**
     * 重定向路径
     */
    private String redirect;

    /**
     * 权限标识
     */
    private String perm;
}
