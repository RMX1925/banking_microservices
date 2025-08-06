package com.banking.transaction.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

@Component
@Slf4j
public class FeignJwtInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate requestTemplate) {
        log.debug("FeignJwtInterceptor: Applying JWT token to request: {}", requestTemplate.url());

        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder
                .getRequestAttributes();
        if (requestAttributes != null) {
            HttpServletRequest request = requestAttributes.getRequest();
            String authorizationHeader = request.getHeader("Authorization");
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                requestTemplate.header("Authorization", authorizationHeader);
                log.debug("FeignJwtInterceptor: Added Authorization header to request");
            } else {
                log.warn("FeignJwtInterceptor: No valid Authorization header found");
            }
        } else {
            log.warn("FeignJwtInterceptor: No request attributes found");
        }
    }
}
