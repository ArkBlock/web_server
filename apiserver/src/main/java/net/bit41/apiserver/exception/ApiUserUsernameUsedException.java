package net.bit41.apiserver.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ApiUserUsernameUsedException extends ApiException {

    private final String username;

    public ApiUserUsernameUsedException(String username) {
        super(String.format("The user username \"%s\" is already used.", username));

        this.username = username;
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.BAD_REQUEST;
    }
}
