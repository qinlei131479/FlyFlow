package cc.flyflow.upms.dto.response.menu;

import cc.flyflow.upms.enums.MenuTypeEnum;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

/**
 * 菜单信息VO类
 */
@Data
public class MenuTreeDto {

    /**
     * 菜单ID
     */
    private String id;

    /**
     * 父级菜单ID
     */
    private String parentId;

    /**
     * 菜单名称(英文标识)
     */
    private String name;

    /**
     * 菜单标题(显示名称)
     */
    private String title;

    /**
     * 唯一标识符
     */
    private String uniqueId;

    /**
     * 菜单类型 {@link cc.flyflow.upms.enums.MenuTypeEnum}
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
     * 是否可见(1:可见 0:隐藏)
     */
    private Integer visible;

    /**
     * 菜单图标
     */
    private String icon;

    /**
     * 重定向地址
     */
    private String redirect;

    /**
     * 权限标识
     */
    private String perm;

    /**
     * 子菜单列表
     */
    @JsonInclude(value = JsonInclude.Include.NON_NULL)
    private List<MenuTreeDto> children;

}

