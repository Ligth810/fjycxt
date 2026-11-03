package com.fjycxt.common.tencentDW;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "tencendw")
public class TencentDWProperties {

    /**
     * 密钥
     */
    private String key;

    /**
     * API地址
     */
    private String url;
}
