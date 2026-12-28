package com.supplyiq.order.exception;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.supplyiq.order.dto.ErrorResponse;

import feign.FeignException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // logger chahiye taki agr runtime pe prod mein essi koi exception aaye
    // jiska pta na ho to hmein logs se pta chl ske
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(OrderNotFoundException ex) {
        ErrorResponse body = new ErrorResponse(
                404,
                ex.getMessage(),
                Map.of(),
                Instant.now());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    // ab hum hmari validation ke liye bnate hn
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        ErrorResponse body = new ErrorResponse(
                400,
                "Validation failed",
                errors,
                Instant.now());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler({ HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class })
    public ResponseEntity<ErrorResponse> handleBadRequest(Exception ex) {
        ErrorResponse body = new ErrorResponse(400, "Invalid request", Map.of(), Instant.now());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
        log.error("Unexpected error", ex);
        ErrorResponse body = new ErrorResponse(500, "Something went wrong", Map.of(), Instant.now());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    @ExceptionHandler(InvalidOrderStatusException.class)
    public ResponseEntity<ErrorResponse> handleInvalidStatus(InvalidOrderStatusException ex){
        ErrorResponse body= new ErrorResponse(
            409,
            ex.getMessage(),
            Map.of(),
            Instant.now()
        );
       return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
   
   
    }


    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ErrorResponse> handleConcurrentUpdate(ObjectOptimisticLockingFailureException ex){
        ErrorResponse body=new ErrorResponse(
            409,
            "Order was updated by another request. Please retry.",
            Map.of(),
            Instant.now()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }


        // inventory-service (Feign) ki koi bhi error yahan aati hai.
    // ex.status() = inventory ne kaunsa HTTP status diya. inventory band / timeout → -1
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ErrorResponse> handleInventoryError(FeignException ex) {

        // 409 → stock kam. client ko bhi 409
        if (ex.status() == 409) {
            ErrorResponse body = new ErrorResponse(409, "Not enough stock for one or more products",
                    Map.of(), Instant.now());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
        }

        // 404 → SKU exist nahi karta → client ne galat product bheja → 400
        if (ex.status() == 404) {
            ErrorResponse body = new ErrorResponse(400, "Unknown product in order",
                    Map.of(), Instant.now());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
        }

        // baaki sab (500, 503, band, timeout) → inventory abhi theek nahi → 503
        // asli detail log mein (debugging ke liye), client ko generic message
        log.warn("Inventory call failed status={} message={}", ex.status(), ex.getMessage());
        ErrorResponse body = new ErrorResponse(503, "Inventory is temporarily unavailable. Please try again later.",
                Map.of(), Instant.now());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }


    // fallback se aayegi
    @ExceptionHandler(InventoryUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleInventoryUnavailable(InventoryUnavailableException ex){

        log.warn("Inventory unavailable: {}",ex.getCause() != null ? ex.getCause().toString() : ex.getMessage());

        ErrorResponse body=new ErrorResponse(
            503,
            "Inventory is temporarily unavailable. Please try again later.",
            Map.of(),
            Instant.now()
        );

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);

    }

}
