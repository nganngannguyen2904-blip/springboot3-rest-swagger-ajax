package vn.iotstar.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Spring Boot 3 CRUD RESTful API - Category & Product")
                        .version("1.0.0")
                        .description("Tài liệu Swagger 3 (OpenAPI 3) cho API quản lý Category và Product kèm upload file và AJAX.")
                        .contact(new Contact().name("WEBPR330479 - HCMUTE")));
    }
}
