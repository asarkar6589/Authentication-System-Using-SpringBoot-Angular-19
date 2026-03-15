package com.arnab.authentication.Authentication_Application_Backend.Exception;

import com.arnab.authentication.Authentication_Application_Backend.DTO.AuthErrorResponse;
import com.arnab.authentication.Authentication_Application_Backend.DTO.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// This annotation is very imp, it helps us to handle any exceptions globally. This can handle only exceptions coming from servlet level.
@RestControllerAdvice
public class GlobalExceptionHandler {
    // For every exception, we have to make one separate method. Now if we simply write this method then it will not execute. We have to use some annotation called @ExceptionHandler. Now inside this we can pass multiple exception classes. In that case this method will run for all the specified classes inside exception handler.

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException resourceNotFoundException) {
        String message = resourceNotFoundException.getMessage();
        ErrorResponse errorResponse = new ErrorResponse(message, HttpStatus.NOT_FOUND, false);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException illegalArgumentException) {
        String message = illegalArgumentException.getMessage();
        ErrorResponse errorResponse = new ErrorResponse(message, HttpStatus.BAD_REQUEST, false);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    // If these exceptions are coming from servlet then this function will be executed. If it comes through filter, then it will not work
    @ExceptionHandler({
            UsernameNotFoundException.class,
            BadCredentialsException.class,
            CredentialsExpiredException.class,
            DisabledException.class,
            InternalAuthenticationServiceException.class
    })
    public ResponseEntity<AuthErrorResponse> handleAuthRelatedExceptions(Exception e, HttpServletRequest request) {
        AuthErrorResponse authErrorResponse = AuthErrorResponse.of(HttpStatus.BAD_REQUEST.value(), "Bad Request", "Invalid Email or Password", request.getRequestURI());

        return ResponseEntity.badRequest().body(authErrorResponse);
    }
}
