package com.omnistock.order.config;

import feign.RequestInterceptor;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class FeignConfig {

    @Value("${internal.service.key}")
    private String internalServiceKey;

    @Bean
    public RequestInterceptor requestInterceptor() {

        return requestTemplate -> {

            String url = requestTemplate.url();

            // Internal Inventory Service request
            if (url != null &&
                    url.contains("/api/inventory/internal/")) {

                // Add internal service key
                requestTemplate.header(
                        "X-Internal-Key",
                        internalServiceKey
                );

                // Do NOT forward the user's JWT
                requestTemplate.removeHeader("Authorization");

                return;
            }

            // Normal request: forward user's JWT
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes)
                    RequestContextHolder.getRequestAttributes();

            if (attributes != null) {

                HttpServletRequest request =
                        attributes.getRequest();

                String authorization =
                        request.getHeader("Authorization");

                if (authorization != null &&
                        authorization.startsWith("Bearer ")) {

                    requestTemplate.header(
                            "Authorization",
                            authorization
                    );
                }
            }
        };
    }
}