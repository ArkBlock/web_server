package net.bit41.apiserver.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.UUID;

@Getter
public class ApiProjectNotFoundException extends ApiException {

    private final UUID id;

    public ApiProjectNotFoundException(UUID id) {
        super(String.format("The project with the ID \"%s\" is not found.", id));

        this.id = id;
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.NOT_FOUND;
    }
}
