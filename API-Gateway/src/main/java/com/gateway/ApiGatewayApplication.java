package com.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    @Bean
    public RouterFunction<ServerResponse> staticRoutes() {
        return route(GET("/"),
                request -> ServerResponse.ok()
                        .bodyValue("""
                    <!DOCTYPE html>
                    <html>
                    <head><title>API Gateway</title></head>
                    <body>
                        <h1>API Gateway Running</h1>
                        <p>Go to <a href="/swagger-portal">Swagger Portal</a></p>
                    </body>
                    </html>
                    """)
        );
    }


    public static void main(String[] args) {
		SpringApplication.run(ApiGatewayApplication.class, args);
	}

}
