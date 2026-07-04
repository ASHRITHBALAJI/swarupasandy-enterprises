package com.swarupasandy.distributor.config;

import com.swarupasandy.distributor.dto.ApiResponse;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

@RestControllerAdvice(basePackages = "com.swarupasandy.distributor.controllers")
public class GlobalResponseWrapper implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        if (returnType.getParameterType().equals(ApiResponse.class) || 
            returnType.getParameterType().equals(byte[].class) ||
            returnType.getParameterType().equals(String.class) ||
            returnType.getParameterType().equals(Void.class)) {
            return false;
        }
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        
        // Exclude Swagger endpoints
        if (request.getURI().getPath().contains("/v3/api-docs") || request.getURI().getPath().contains("/swagger-ui")) {
            return body;
        }

        if (body instanceof ApiResponse) {
            return body;
        }
        
        return ApiResponse.success("Operation successful", body);
    }
}
