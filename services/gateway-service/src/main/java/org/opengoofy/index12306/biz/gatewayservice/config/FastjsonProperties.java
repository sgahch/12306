package org.opengoofy.index12306.biz.gatewayservice.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "framework.fastjson")
public class FastjsonProperties {
    private boolean safaMode;
}