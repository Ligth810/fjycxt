package com.fjycxt.common.sms.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "aliyun")
public class AliyunAccessKeyProperties {
    private String accessKeyId;
    private String accessKeySecret;
    private String bucketName;
}

