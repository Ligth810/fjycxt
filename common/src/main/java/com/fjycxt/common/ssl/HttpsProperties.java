package com.fjycxt.common.ssl;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "server.ssl")
@Schema(description = "HTTPS配置属性")
public class HttpsProperties {

    @Schema(description = "证书文件路径")
    private String keyStore;

    @Schema(description = "证书密码")
    private String keyStorePassword;

    @Schema(description = "证书存储格式")
    private String keyStoreType;

    @Schema(description = "证书别名")
    private String keyAlias;

    @Schema(description = "是否启用HTTPS")
    private Boolean enabled;
}
