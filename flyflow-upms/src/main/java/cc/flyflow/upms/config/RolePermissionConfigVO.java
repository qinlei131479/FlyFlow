package cc.flyflow.upms.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @date 2024/7/3 22:12
 */
@ConfigurationProperties(prefix = "role")
@Configuration("upmsRolePermissionConfigVO")
@Data
public class RolePermissionConfigVO {

    //是否开启全部权限
    private Boolean allPermission;
    //禁用的权限列表
    private List<String> disablePermission;
}
