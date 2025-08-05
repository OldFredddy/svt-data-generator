/* src/main/java/com/chsbk/boilers_web/config/OpenApiConfig.java */
package com.chsbk.boilers_web.configs;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Boilers API",
                version = "v1",
                description = "API для тестовой генерации и получения состояния котельных и последних событий.",
                contact = @Contact(name = "Boilers Team", email = "support@example.com")
        ),
        servers = {
                @Server(url = "/", description = "Default server")
        }
)
public class OpenApiConfig { }
