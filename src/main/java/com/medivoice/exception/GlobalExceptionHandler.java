package com.medivoice.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,Object>> handleValidationException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request){
        Map<String,String> validationErrors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                validationErrors.put(error.getField(),
                        error.getDefaultMessage()));

        Map<String , Object> response = new HashMap<>();

        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("error","Validation Failed");
        response.put("message",validationErrors);
        response.put("path" , request.getRequestURI());
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String,Object>> handleResponseStatusException(
            ResponseStatusException ex,HttpServletRequest request){
     Map<String, Object> response = new HashMap<>();
     response.put("timestamp" , LocalDateTime.now());
     response.put("status" , ex.getStatusCode().value());
     response.put("error" , ex.getStatusCode().toString());
     response.put("message" , ex.getReason());
     response.put("path" , request.getRequestURI());

     return ResponseEntity.status(ex.getStatusCode()).body(response);
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String,Object>> handleGeneralException(
            Exception ex, HttpServletRequest request){
//        ex.printStackTrace();
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp" , LocalDateTime.now());
        response.put("status" , HttpStatus.INTERNAL_SERVER_ERROR.value());
        response.put("error","Internal Server Error");
        response.put("message" ,"Something went wrong. Please try again later.");
        response.put("path" , request.getRequestURI());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
