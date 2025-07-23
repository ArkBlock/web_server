package net.bit41.apiserver.dto.global;

import net.bit41.apiserver.exception.*;
import net.bit41.apiserver.util.StringUtil;

import java.util.HashMap;
import java.util.Map;

public record ErrorResponse(
        String type,
        String message,
        Map<String, Object> data
) {
    public static ErrorResponse fromApiException(ApiException exception) {
        var type = StringUtil.camelCaseToScreamingSnakeCase(exception.getClass()
                .getSimpleName()
                .replaceFirst("Api", "")
                .replaceFirst("Exception", "")
        );
        var data = new HashMap<String, Object>();

        switch (exception) {
            case ApiDatasetAlreadyUploadedException ex:
                data.put("id", ex.getId());
                break;
            case ApiDatasetNotFoundException ex:
                data.put("id", ex.getId());
                break;
            case ApiDatasetNotUploadedException ex:
                data.put("id", ex.getId());
                break;
            case ApiJsonParsingException ex:
                data.put("location", ex.getLocation());
                break;
            case ApiModelNotFoundException ex:
                data.put("id", ex.getId());
                break;
            case ApiProjectNotFoundException ex:
                data.put("id", ex.getId());
                break;
            case ApiUserEmailNotFoundException ex:
                data.put("email", ex.getEmail());
                break;
            case ApiUserEmailUsedException ex:
                data.put("email", ex.getEmail());
                break;
            case ApiUserNotFoundException ex:
                data.put("id", ex.getId());
                break;
            case ApiUserUsernameUsedException ex:
                data.put("username", ex.getUsername());
                break;
            case ApiMethodNotAllowedException ex:
                data.put("method", ex.getMethod());
                break;
            default:
                break;
        }

        return new ErrorResponse(type, exception.getMessage(), data);
    }
}
