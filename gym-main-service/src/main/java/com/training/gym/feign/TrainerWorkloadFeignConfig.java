package com.training.gym.feign;

import feign.RequestInterceptor;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.util.StringUtils;

public class TrainerWorkloadFeignConfig {

    @Bean
    public RequestInterceptor workloadRequestInterceptor() {

        return template -> {

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication instanceof JwtAuthenticationToken jwt) {

                template.header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt.getToken().getTokenValue());
            }

            String transactionId = MDC.get("transactionId");

            if (StringUtils.hasText(transactionId)) {
                template.header("X-Transaction-ID", transactionId);
            }
        };
    }
}
