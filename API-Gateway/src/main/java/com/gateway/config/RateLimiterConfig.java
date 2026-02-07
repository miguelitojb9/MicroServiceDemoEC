package com.gateway.config;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Configuration
public class RateLimiterConfig {

    private final ConcurrentHashMap<String, AtomicInteger> requestCounts = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> lastResetTimes = new ConcurrentHashMap<>();
    private static final int MAX_REQUESTS = 10;
    private static final long TIME_WINDOW_MS = 1000; // 1 segundo

    @Bean
    @Primary
    public KeyResolver ipKeyResolver() {
        return exchange -> Mono.just(
                Objects.requireNonNull(
                        exchange.getRequest().getRemoteAddress()
                ).getAddress().getHostAddress()
        );
    }

    /**
     * Filtro personalizado para rate limiting en memoria
     */
    @Bean
    public CustomRateLimiterGatewayFilterFactory customRateLimiter() {
        return new CustomRateLimiterGatewayFilterFactory();
    }
}

// Filtro personalizado
@Component
class CustomRateLimiterGatewayFilterFactory extends AbstractGatewayFilterFactory<CustomRateLimiterGatewayFilterFactory.Config> {

    private final ConcurrentHashMap<String, AtomicInteger> counters = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> resetTimes = new ConcurrentHashMap<>();

    public CustomRateLimiterGatewayFilterFactory() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            String key = exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
            long currentTime = System.currentTimeMillis();

            resetTimes.putIfAbsent(key, currentTime);
            counters.putIfAbsent(key, new AtomicInteger(0));

            long lastReset = resetTimes.get(key);

            // Reset counter si ha pasado el tiempo de ventana
            if (currentTime - lastReset > config.getTimeWindow()) {
                counters.get(key).set(0);
                resetTimes.put(key, currentTime);
            }

            // Incrementar contador
            int count = counters.get(key).incrementAndGet();

            if (count > config.getMaxRequests()) {
                exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
                return exchange.getResponse().setComplete();
            }

            return chain.filter(exchange);
        };
    }

    public static class Config {
        private int maxRequests = 10;
        private long timeWindow = 1000; // ms

        public int getMaxRequests() {
            return maxRequests;
        }

        public long getTimeWindow() {
            return timeWindow;
        }

        // getters y setters
    }
}