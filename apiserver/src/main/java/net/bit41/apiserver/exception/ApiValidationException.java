package net.bit41.apiserver.exception;

import org.springframework.http.HttpStatus;

public class ApiValidationException extends ApiException {

    public ApiValidationException(String message) {
        super(message);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.BAD_REQUEST;
    }
}
