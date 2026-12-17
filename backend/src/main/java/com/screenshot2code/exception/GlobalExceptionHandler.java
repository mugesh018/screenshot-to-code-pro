package com.screenshot2code.exception;

import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import java.time.Instant;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ApiException.class)
    ResponseEntity<ErrorBody> api(ApiException ex) { return ResponseEntity.status(ex.getStatus()).body(new ErrorBody(ex.getMessage(), Instant.now())); }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorBody> validation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream().map(e -> e.getField()+": "+e.getDefaultMessage()).collect(Collectors.joining("; "));
        return ResponseEntity.badRequest().body(new ErrorBody(message, Instant.now()));
    }
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ResponseEntity<ErrorBody> upload() { return ResponseEntity.badRequest().body(new ErrorBody("Screenshot must be 5 MB or smaller.", Instant.now())); }
    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorBody> fallback(Exception ex) { return ResponseEntity.status(500).body(new ErrorBody("Unexpected server error.", Instant.now())); }
    public record ErrorBody(String message, Instant timestamp) {}
}
