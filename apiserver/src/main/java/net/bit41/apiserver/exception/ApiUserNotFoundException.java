package net.bit41.apiserver.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.UUID;

@Getter
public class ApiUserNotFoundException extends ApiException {

    private final UUID id;

    public ApiUserNotFoundException(UUID id) {
        super(String.format("The user with the ID \"%s\" is not found.", id));

        this.id = id;
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.NOT_FOUND;
    }
}
