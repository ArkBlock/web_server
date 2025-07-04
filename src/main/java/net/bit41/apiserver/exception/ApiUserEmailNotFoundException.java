package net.bit41.apiserver.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ApiUserEmailNotFoundException extends ApiException {

    private final String email;

    public ApiUserEmailNotFoundException(String email) {
        super(String.format("The user with the email \"%s\" is not found.", email));

        this.email = email;
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.NOT_FOUND;
    }
}
