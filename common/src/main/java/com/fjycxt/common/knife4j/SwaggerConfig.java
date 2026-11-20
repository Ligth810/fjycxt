package com.fjycxt.common.knife4j;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI springOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("接口文档")
                .description("房价预测系统接口文档")
                .version("0.0.1")
                .termsOfService("https://doc.xiaominfo.com")
                .contact(new io.swagger.v3.oas.models.info.Contact()
                        .name("黄家力")
                        .email("3398000671@qq.com")
                        .url("http://localhost:8083/")));
    }

    @Bean
    public GroupedOpenApi authApi() {
        return GroupedOpenApi.builder()
                .group("Auth")
                .packagesToScan("com.fjycxt.auth.controller")
                .build();
    }

    @Bean
    public GroupedOpenApi articleApi() {
        return GroupedOpenApi.builder()
                .group("article")
                .packagesToScan("com.fjycxt.article.controller")
                .build();
    }

    @Bean
    public GroupedOpenApi baseDataApi() {
        return GroupedOpenApi.builder()
                .group("baseData")
                .packagesToScan("com.fjycxt.basedata.controller")
                .build();
    }

    @Bean
    public GroupedOpenApi commonApi() {
        return GroupedOpenApi.builder()
                .group("comapi")
                .packagesToScan("com.fjycxt.comapi.controller")
                .build();
    }

    @Bean
    public GroupedOpenApi modelApi() {
        return GroupedOpenApi.builder()
                .group("model")
                .packagesToScan("com.fjycxt.model.controller")
                .build();
    }

    @Bean
    public GroupedOpenApi userApi() {
        return GroupedOpenApi.builder()
                .group("user")
                .packagesToScan("com.fjycxt.user.controller")
                .build();
    }

    @Bean
    public GroupedOpenApi prizeApi() {
        return GroupedOpenApi.builder()
                .group("prize")
                .packagesToScan("com.fjycxt.prize.controller")
                .build();
    }
}