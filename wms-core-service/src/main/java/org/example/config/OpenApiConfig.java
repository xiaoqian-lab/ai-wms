package org.example.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI wmsOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("WMS 仓储管理系统 API")
                .description("仓储管理核心服务接口文档")
                .version("1.0.0"));
    }
}
