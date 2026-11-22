package com.fjycxt.common.location;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "location")
public class LocationProperties {

    /**
     * 密钥
     */
    private String key;

    /**
     * API地址
     */
    private String url;
}
