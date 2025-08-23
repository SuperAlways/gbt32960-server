package org.alwayssuper.web.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @author alwaysSuper
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "gbt-server.gbt32960")
public class GBTProperties {
    /** 是否启用 */
    private boolean enabled;
    private int tcpPort;
    /** 心跳超时(秒) */
    private int idleTimeout;
    /** 消息类包名 */
    private String messagePackage;
}
