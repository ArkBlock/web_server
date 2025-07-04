package net.bit41.apiserver.controller.global;

import jakarta.servlet.http.HttpServletRequest;
import net.bit41.apiserver.dto.global.ErrorResponse;
import net.bit41.apiserver.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.nio.file.AccessDeniedException;
import java.util.HashMap;

@RestControllerAdvice
public class ApiExceptionAdvice {

    @ExceptionHandler({ApiException.class})
    public ResponseEntity<ErrorResponse> exceptionHandler(HttpServletRequest request, final ApiException ex) {
        var err = ErrorResponse.fromApiException(ex);

        return ResponseEntity.status(ex.getStatus()).body(err);
    }

    @ExceptionHandler({AuthenticationException.class})
    public ResponseEntity<ErrorResponse> exceptionHandler(HttpServletRequest request, final AuthenticationException ex) {
        var err = new ErrorResponse("UNAUTHORIZED", "The client must be authorized to access it.", new HashMap<>());

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(err);
    }

    @ExceptionHandler({AccessDeniedException.class})
    public ResponseEntity<ErrorResponse> exceptionHandler(HttpServletRequest request, final AccessDeniedException ex) {
        var err = new ErrorResponse("FORBIDDEN", "The client must have an permission to access it.", new HashMap<>());

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(err);
    }

    @ExceptionHandler({Exception.class})
    public ResponseEntity<ErrorResponse> exceptionHandler(HttpServletRequest request, final Exception ex) {
        var err = new ErrorResponse("INTERNAL_SERVER", "The internal server error is occurred!", new HashMap<>());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(err);
    }
}
