package com.skt.bss.nova.ord.pord.capvld.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("NOVA ORD - ProductOrder Capture & Validation API")
                        .description("차세대 BSS 주문 도메인 — ProductOrder 접수 및 유효성 검증 서비스")
                        .version("v0.1.0"));
    }
}
