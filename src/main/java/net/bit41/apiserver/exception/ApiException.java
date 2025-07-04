package net.bit41.apiserver.exception;

import org.springframework.http.HttpStatus;

public class ApiException extends RuntimeException {

    public ApiException(String message) {
        super(message);
    }

    public HttpStatus getStatus() {
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }
}
