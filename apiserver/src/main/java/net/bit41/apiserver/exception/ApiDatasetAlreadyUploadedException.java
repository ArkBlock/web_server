package net.bit41.apiserver.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.UUID;

@Getter
public class ApiDatasetAlreadyUploadedException extends ApiException {

    private final UUID id;

    public ApiDatasetAlreadyUploadedException(UUID id) {
        super(String.format("The dataset with the ID \"%s\" is already uploaded.", id));

        this.id = id;
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.BAD_REQUEST;
    }
}
