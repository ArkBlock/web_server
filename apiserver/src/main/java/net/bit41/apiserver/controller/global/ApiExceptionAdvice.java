package net.bit41.apiserver.controller.global;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.dto.global.ErrorResponse;
import net.bit41.apiserver.exception.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.nio.file.AccessDeniedException;
import java.util.HashMap;

@Slf4j
@RestControllerAdvice
public class ApiExceptionAdvice {

    @ExceptionHandler({ApiException.class})
    public ResponseEntity<ErrorResponse> exceptionHandler(HttpServletRequest request, final ApiException ex) {
        var err = ErrorResponse.fromApiException(ex);

        return ResponseEntity.status(ex.getStatus()).body(err);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class})
    public ResponseEntity<ErrorResponse> exceptionHandler(HttpServletRequest request, final HttpMessageNotReadableException ex) {
        var apiEx = new ApiBadRequestException(ex.getMessage());
        var err = ErrorResponse.fromApiException(apiEx);

        return ResponseEntity.status(apiEx.getStatus()).body(err);
    }

    @ExceptionHandler({JsonProcessingException.class})
    public ResponseEntity<ErrorResponse> exceptionHandler(HttpServletRequest request, final JsonProcessingException ex) {
        var apiEx = new ApiJsonParsingException(ex.getMessage(), ex.getLocation());
        var err = ErrorResponse.fromApiException(apiEx);

        return ResponseEntity.status(apiEx.getStatus()).body(err);
    }

    @ExceptionHandler({MethodArgumentNotValidException.class})
    public ResponseEntity<ErrorResponse> exceptionHandler(HttpServletRequest request, final MethodArgumentNotValidException ex) {
        var apiEx = new ApiValidationException(ex.getMessage());
        var err = ErrorResponse.fromApiException(apiEx);

        return ResponseEntity.status(apiEx.getStatus()).body(err);
    }

    @ExceptionHandler({HttpMediaTypeNotAcceptableException.class})
    public ResponseEntity<ErrorResponse> exceptionHandler(HttpServletRequest request, final HttpMediaTypeNotAcceptableException ex) {
        var apiEx = new ApiBadRequestException(ex.getMessage());
        var err = ErrorResponse.fromApiException(apiEx);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err);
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

    @ExceptionHandler({S3Exception.class})
    public ResponseEntity<ErrorResponse> exceptionHandler(HttpServletRequest request, final S3Exception ex) {
        var apiEx = new ApiS3Exception();
        var err = ErrorResponse.fromApiException(apiEx);

        return ResponseEntity.status(apiEx.getStatus()).body(err);
    }

    @ExceptionHandler({HttpRequestMethodNotSupportedException.class})
    public ResponseEntity<ErrorResponse> exceptionHandler(HttpServletRequest request, final HttpRequestMethodNotSupportedException ex) {
        var apiEx = new ApiMethodNotAllowedException(ex.getMethod());
        var err = ErrorResponse.fromApiException(apiEx);

        return ResponseEntity.status(apiEx.getStatus()).body(err);
    }

    @ExceptionHandler({Exception.class})
    public ResponseEntity<ErrorResponse> exceptionHandler(HttpServletRequest request, final Exception ex) {
        var err = new ErrorResponse("INTERNAL_SERVER", "The internal server error is occurred!", new HashMap<>());

        log.error("The internal server error is occurred!", ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(err);
    }
}
