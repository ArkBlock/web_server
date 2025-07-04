package net.bit41.apiserver.exception;

public class ApiUserPasswordIncorrectException extends ApiException {

    public ApiUserPasswordIncorrectException() {
        super("The user password is incorrect.");
    }
}
