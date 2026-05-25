package com.financemanager.util;

import com.financemanager.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utility class for creating standardized API responses
 */
public class ResponseUtils {

    /**
     * Create a successful response with data
     */
    public static <T> ResponseEntity<ApiResponse> success(T data, String message, HttpStatus status) {
        ApiResponse response = ApiResponse.builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME))
                .build();
        return new ResponseEntity<>(response, status);
    }

    /**
     * Create a successful response with data (default 200 OK)
     */
    public static <T> ResponseEntity<ApiResponse> success(T data, String message) {
        return success(data, message, HttpStatus.OK);
    }

    /**
     * Create a successful response without data
     */
    public static ResponseEntity<ApiResponse> success(String message) {
        return success(null, message, HttpStatus.OK);
    }

    /**
     * Create a successful response with created status (201)
     */
    public static <T> ResponseEntity<ApiResponse> created(T data, String message) {
        return success(data, message, HttpStatus.CREATED);
    }

    /**
     * Create an error response
     */
    public static ResponseEntity<ApiResponse> error(String message, HttpStatus status) {
        ApiResponse response = ApiResponse.builder()
                .success(false)
                .message(message)
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME))
                .build();
        return new ResponseEntity<>(response, status);
    }
}
