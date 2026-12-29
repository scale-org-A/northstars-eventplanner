package com.northstars.gateway.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.cloud.gateway.support.NotFoundException;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for API Gateway
 * Handles all uncaught exceptions and provides consistent error responses
 */
@Component
@Order(-2) // Higher precedence than DefaultErrorWebExceptionHandler
public class GlobalExceptionHandler implements ErrorWebExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        HttpStatus status = determineHttpStatus(ex);
        String message = determineErrorMessage(ex);

        logger.error("Gateway error occurred: {} - {}", ex.getClass().getSimpleName(), message, ex);

        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("timestamp", LocalDateTime.now().toString());
        errorResponse.put("path", exchange.getRequest().getPath().value());
        errorResponse.put("status", status.value());
        errorResponse.put("error", status.getReasonPhrase());
        errorResponse.put("message", message);
        errorResponse.put("requestId", exchange.getRequest().getId());

        String responseBody = createJsonResponse(errorResponse);

        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        DataBuffer buffer = exchange.getResponse()
                .bufferFactory()
                .wrap(responseBody.getBytes(StandardCharsets.UTF_8));

        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    private HttpStatus determineHttpStatus(Throwable ex) {
        if (ex instanceof ResponseStatusException) {
            // Convert HttpStatusCode to HttpStatus
            return HttpStatus.resolve(((ResponseStatusException) ex).getStatusCode().value());
        } else if (ex instanceof NotFoundException) {
            return HttpStatus.NOT_FOUND;
        } else if (ex instanceof IllegalArgumentException) {
            return HttpStatus.BAD_REQUEST;
        } else if (ex instanceof io.jsonwebtoken.JwtException) {
            return HttpStatus.UNAUTHORIZED;
        }
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }

    private String determineErrorMessage(Throwable ex) {
        if (ex instanceof ResponseStatusException) {
            return ((ResponseStatusException) ex).getReason();
        } else if (ex instanceof NotFoundException) {
            return "Service not found or unavailable";
        } else if (ex instanceof IllegalArgumentException) {
            return ex.getMessage();
        } else if (ex instanceof io.jsonwebtoken.JwtException) {
            return "Authentication failed: " + ex.getMessage();
        }
        return "An unexpected error occurred. Please try again later.";
    }

    private String createJsonResponse(Map<String, Object> errorResponse) {
        StringBuilder json = new StringBuilder("{");
        errorResponse.forEach((key, value) -> {
            json.append("\"").append(key).append("\":")
                    .append(value instanceof String ? "\"" + value + "\"" : value)
                    .append(",");
        });
        if (json.length() > 1) {
            json.setLength(json.length() - 1); // Remove trailing comma
        }
        json.append("}");
        return json.toString();
    }
}
