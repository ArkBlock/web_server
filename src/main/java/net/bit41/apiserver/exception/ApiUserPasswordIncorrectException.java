package net.bit41.apiserver.exception;

import org.springframework.http.HttpStatus;

public class ApiUserPasswordIncorrectException extends ApiException {

    public ApiUserPasswordIncorrectException() {
        super("The user password is incorrect.");
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.BAD_REQUEST;
    }
}
