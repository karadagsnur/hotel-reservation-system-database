package com.grup21.otel.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

// Swagger'a "Authorize" dugmesi ekler: login'den alinan token bir kez yapistirilir,
// sonraki tum isteklere "Authorization: Bearer <token>" olarak eklenir.
@Configuration
@OpenAPIDefinition(
        info = @Info(title = "Otel Rezervasyon API", version = "1.0",
                description = "Grup 21 - Otel Rezervasyon ve Konaklama Yonetim Sistemi"),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
