package com.fjycxt.system.config;

import com.fjycxt.system.interceptor.LoginInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

//注册拦截器
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final LoginInterceptor loginInterceptor;

    public WebConfig(LoginInterceptor loginInterceptor) {
        this.loginInterceptor = loginInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .excludePathPatterns("/passwordLogin/**")
                .excludePathPatterns("/smsLogin/**")
                .excludePathPatterns("/sms/phoneResetPassword")
                .excludePathPatterns("/email/**")
                .excludePathPatterns("/user/register")
                .excludePathPatterns("/v3/api-docs/**")
                .excludePathPatterns("/v3/api-docs")
                .excludePathPatterns("/favicon.ico")
                .excludePathPatterns("/swagger-ui/**")
                .excludePathPatterns("/swagger-ui.html")
                .excludePathPatterns("/webjars/**")
                .excludePathPatterns("/swagger-resources/**")
                .excludePathPatterns("/actuator/**")
                .excludePathPatterns("/deepseek/**")
                .excludePathPatterns("/doc.html/**");
    }
}