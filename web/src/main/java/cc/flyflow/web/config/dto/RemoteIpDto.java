package cc.flyflow.web.config.dto;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/12 16:18
 */
@Data
@Component
@ConfigurationProperties(prefix = "remote-controller")
public class RemoteIpDto {

    private List<String> ipList;
}
