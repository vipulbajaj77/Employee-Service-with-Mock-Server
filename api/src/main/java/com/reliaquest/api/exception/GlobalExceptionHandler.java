package com.reliaquest.api.exception;

import com.reliaquest.api.model.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleInvalidId(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(
                new ErrorResponse("Invalid employee ID format", "INVALID_ID"));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntime(RuntimeException ex) {
        if (ex.getMessage().contains("Employee Not Found")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Employee not found", "EMPLOYEE_NOT_FOUND"));
        }
        else if(ex.getMessage().contains("Employee List is Empty")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Employee not found", "EMPLOYEE_LIST_EMPTY"));
        }
        else if(ex.getMessage().contains("Invalid Input Request")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Invalid Input Request", "INVALID_INPUT"));
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("An unexpected error occurred", "INTERNAL_ERROR"));
    }
}
