package net.bit41.apiserver.exception;

import com.fasterxml.jackson.core.JsonLocation;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ApiJsonParsingException extends ApiException {

    private final JsonLocation location;

    public ApiJsonParsingException(String message, JsonLocation location) {
        super(message);
        this.location = location;
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.BAD_REQUEST;
    }
}
