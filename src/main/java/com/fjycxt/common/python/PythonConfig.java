package com.fjycxt.common.python;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "python")
public class PythonConfig {
    private String scriptPath;
    private String interpreter;
    private int timeoutSeconds = 30;
    private boolean enabled = true;
}