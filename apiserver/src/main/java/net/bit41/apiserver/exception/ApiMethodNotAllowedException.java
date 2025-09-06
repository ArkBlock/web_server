package net.bit41.apiserver.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ApiMethodNotAllowedException extends ApiException {

    private final String method;

    public ApiMethodNotAllowedException(String method) {
        super(String.format("The method \"%s\" is not allowed.", method));

        this.method = method;
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.METHOD_NOT_ALLOWED;
    }
}
