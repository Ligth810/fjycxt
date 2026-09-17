package com.fjycxt.common.ssl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.servlet.server.ServletWebServerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @description 配置HTTPS协议
 * 若不使用HTTPS，请注释该类
 * @author 黄家力
 * @date 2026/8/1 17:00
 */
@Slf4j
@Configuration
@EnableConfigurationProperties(HttpsProperties.class)
public class HttpsConfig {

    @Bean
    @ConditionalOnProperty(prefix = "server.ssl", name = "enabled", havingValue = "true", matchIfMissing = true)
    public ServletWebServerFactory servletContainer() {
        TomcatServletWebServerFactory tomcat = new TomcatServletWebServerFactory() {
            @Override
            protected void postProcessContext(org.apache.catalina.Context context) {
                // 配置HTTP请求跳转HTTPS的规则：返回301永久重定向
                org.apache.tomcat.util.descriptor.web.SecurityConstraint constraint = new org.apache.tomcat.util.descriptor.web.SecurityConstraint();
                constraint.setUserConstraint("CONFIDENTIAL"); // 表示需要HTTPS
                org.apache.tomcat.util.descriptor.web.SecurityCollection collection = new org.apache.tomcat.util.descriptor.web.SecurityCollection();
                collection.addPattern("/*"); // 匹配所有请求路径
                constraint.addCollection(collection);
                context.addConstraint(constraint);
            }
        };
        log.info("HTTPS配置成功，已启用SSL");
        // 添加HTTP连接器：监听80端口（HTTP默认端口），并跳转至8084端口（HTTPS端口）
        tomcat.addAdditionalTomcatConnectors(redirectConnector());
        return tomcat;
    }

    private org.apache.catalina.connector.Connector redirectConnector() {
        org.apache.catalina.connector.Connector connector = new org.apache.catalina.connector.Connector(
                org.apache.coyote.http11.Http11NioProtocol.class.getName());
        connector.setScheme("http");
        connector.setPort(80); // HTTP监听端口
        connector.setSecure(false);
        connector.setRedirectPort(8084); // 跳转到HTTPS的端口（与server.port一致）
        return connector;
    }
}