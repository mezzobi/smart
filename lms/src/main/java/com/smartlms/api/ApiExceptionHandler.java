package com.smartlms.api;

import com.smartlms.service.AiNotConfiguredException;
import com.smartlms.service.AiProviderException;
import com.smartlms.service.ConflictException;
import com.smartlms.service.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;

import java.time.Instant;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiDtos.ErrorResponse> handleNotFound(ResourceNotFoundException exception) {
        return error(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler({ConflictException.class, IllegalArgumentException.class})
    public ResponseEntity<ApiDtos.ErrorResponse> handleBadRequest(RuntimeException exception) {
        HttpStatus status = exception instanceof ConflictException ? HttpStatus.CONFLICT : HttpStatus.BAD_REQUEST;
        return error(status, exception.getMessage());
    }

    @ExceptionHandler(AiNotConfiguredException.class)
    public ResponseEntity<ApiDtos.ErrorResponse> handleAiNotConfigured(AiNotConfiguredException exception) {
        return error(HttpStatus.SERVICE_UNAVAILABLE, exception.getMessage());
    }

    @ExceptionHandler({AiProviderException.class, RestClientException.class})
    public ResponseEntity<ApiDtos.ErrorResponse> handleAiProviderFailure(RuntimeException exception) {
        return error(HttpStatus.BAD_GATEWAY, "AI provider request failed");
    }

    private ResponseEntity<ApiDtos.ErrorResponse> error(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(new ApiDtos.ErrorResponse(message, Instant.now()));
    }
}
