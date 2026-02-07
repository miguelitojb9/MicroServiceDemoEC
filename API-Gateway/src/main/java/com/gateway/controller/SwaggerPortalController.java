package com.gateway.controller;
// SwaggerPortalController.java en el API Gateway

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;

@Controller
public class SwaggerPortalController {

    private final WebClient webClient;

    public SwaggerPortalController(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    @GetMapping("/swagger-portal")
    public String swaggerPortal(Model model) {
        List<ServiceInfo> services = Arrays.asList(
                new ServiceInfo(
                        "Product Service",
                        "Gestión de productos",
                        "/product-service/swagger-ui.html",
                        "/product-service/v3/api-docs",
                        8082,
                        Arrays.asList("/api/products/**", "/api/categories/**")
                ),
                new ServiceInfo(
                        "User Service",
                        "Gestión de usuarios",
                        "/user-service/swagger-ui.html",
                        "/user-service/v3/api-docs",
                        8081,
                        Arrays.asList("/api/users/**", "/api/auth/**")
                )
        );

        model.addAttribute("services", services);
        return "swagger-portal"; // Nombre del template Thymeleaf
    }

    // Clase interna para representar la info del servicio
    public static class ServiceInfo {
        private String name;
        private String description;
        private String swaggerUrl;
        private String apiDocsUrl;
        private int port;
        private List<String> endpoints;
        private String status = "CHECKING";

        // Constructor, getters y setters
        public ServiceInfo(String name, String description, String swaggerUrl,
                           String apiDocsUrl, int port, List<String> endpoints) {
            this.name = name;
            this.description = description;
            this.swaggerUrl = swaggerUrl;
            this.apiDocsUrl = apiDocsUrl;
            this.port = port;
            this.endpoints = endpoints;
        }

        // Getters y setters...
    }
}