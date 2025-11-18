package cc.flyflow.upms.dto.menu;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

/**
 * 菜单路由视图对象
 *
 * @author xiaoge
 * @since 2020/11/28
 */
@Data
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class RouteVO {

    /**
     * 路由路径
     */
    private String path;

    /**
     * 组件路径
     */
    private String component;

    /**
     * 重定向路径
     */
    private String redirect;

    /**
     * 路由名称
     */
    private String name;

    /**
     * 路由元信息
     */
    private Meta meta;
    /**
     * 子路由列表
     */
    private List<RouteVO> children;

    /**
     * 路由元信息内部类
     */
    @Data
    public static class Meta {

        /**
         * 路由标题
         */
        private String title;

        /**
         * 路由图标
         */
        private String icon;

        /**
         * 排序等级
         */
        private Integer rank;

        /**
         * 是否显示链接
         */
        private Boolean showLink;

        /**
         * 可访问的角色列表
         */
        private List<String> roles;

        /**
         * 是否开启缓存
         */
        private Boolean keepAlive;
    }
}