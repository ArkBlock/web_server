package net.bit41.apiserver.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ApiMethodNotAllowedException extends ApiException {

    private final String email;

    public ApiMethodNotAllowedException(String email) {
        super(String.format("The user email \"%s\" is already used.", email));

        this.email = email;
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.BAD_REQUEST;
    }
}
