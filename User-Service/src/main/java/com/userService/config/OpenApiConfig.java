package com.userService.config;



import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

   @Value("${spring.application.name}")
    private  String applicationName;

   @Bean
    public OpenAPI customOpenAPI() {
       Server devServer = new Server();
       devServer.setUrl("http://localhost:8081");
       devServer.setDescription("Dev Server");

       Contact contact = new Contact();
       contact.setName("User Service API Support");
       contact.setEmail("");
       contact.setUrl("");

       License mitLicense = new License()
               .name("MIT License")
               .url("https://choosealicense.com/licenses/mit/");

       Info info = new Info()
               .title(applicationName + " API")
               .version("1.0")
               .contact(contact)
               .description("This API exposes endpoints for user management")
               .license(mitLicense);

       return new OpenAPI()
               .info(info)
               .servers(List.of(devServer));
   }
}
