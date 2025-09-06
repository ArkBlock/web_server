package net.bit41.apiserver.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.UUID;

@Getter
public class ApiDatasetNotUploadedException extends ApiException {

    private final UUID id;

    public ApiDatasetNotUploadedException(UUID id) {
        super(String.format("The dataset with the ID \"%s\" is not uploaded.", id));

        this.id = id;
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.BAD_REQUEST;
    }
}
