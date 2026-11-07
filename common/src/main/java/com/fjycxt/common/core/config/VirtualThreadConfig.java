package com.fjycxt.common.core.config;

import com.fjycxt.common.core.utils.SpringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.embedded.tomcat.TomcatProtocolHandlerCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

// 虚拟线程配置类,只要使用JDK21、25版本即可使用虚拟线程配置
@Slf4j
@Configuration
public class VirtualThreadConfig {

    /**
     * 配置虚拟线程的 Tomcat 执行器（核心配置）
     * 使 HTTP 请求在虚拟线程中处理
     * 使用JDK21，并开启虚拟线程支持时，强烈建议使用此配置，非JDK21环境请注释掉此配置
     */
    @Bean
    public TomcatProtocolHandlerCustomizer<?> protocolHandlerVirtualThreadExecutorCustomizer() {
        if(SpringUtils.isVirtual()) {
            return protocolHandler -> {
                // 创建虚拟线程工厂
                ThreadFactory virtualThreadFactory = Thread.ofVirtual()
                        .name("vt-tomcat-", 0)  // 线程名前缀和计数器
                        .factory();
                log.info("虚拟线程配置成功，Tomcat使用虚拟线程执行器");
                // 配置 Tomcat 使用虚拟线程执行器
                protocolHandler.setExecutor(Executors.newThreadPerTaskExecutor(virtualThreadFactory));
            };
        }
        log.info("Tomcat使用默认执行器");
        return null;
    }
}
