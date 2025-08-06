package com.banking.user.controller;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public ResponseEntity<Map<String, Object>> handleError(HttpServletRequest request) {
        Map<String, Object> errorResponse = new HashMap<>();

        // Get the status code from the request
        Integer statusCode = (Integer) request.getAttribute("jakarta.servlet.error.status_code");
        String errorMessage = (String) request.getAttribute("jakarta.servlet.error.message");
        String requestUri = (String) request.getAttribute("jakarta.servlet.error.request_uri");

        if (statusCode == null) {
            statusCode = 500;
        }

        // Create appropriate error response based on status code
        switch (statusCode) {
            case 404:
                errorResponse.put("code", "NOT_FOUND");
                errorResponse.put("error", "Not Found");
                errorResponse.put("message", "The requested resource was not found");
                break;
            case 405:
                errorResponse.put("code", "METHOD_NOT_ALLOWED");
                errorResponse.put("error", "Method Not Allowed");
                errorResponse.put("message", "The request method is not supported for this resource");
                break;
            case 403:
                errorResponse.put("code", "ACCESS_DENIED");
                errorResponse.put("error", "Forbidden");
                errorResponse.put("message", "Access denied");
                break;
            default:
                errorResponse.put("code", "INTERNAL_SERVER_ERROR");
                errorResponse.put("error", "Internal Server Error");
                errorResponse.put("message", errorMessage != null ? errorMessage : "An unexpected error occurred");
                break;
        }

        errorResponse.put("status", statusCode);
        errorResponse.put("timestamp", LocalDateTime.now());
        errorResponse.put("path", requestUri);

        return ResponseEntity.status(HttpStatus.valueOf(statusCode)).body(errorResponse);
    }
}
