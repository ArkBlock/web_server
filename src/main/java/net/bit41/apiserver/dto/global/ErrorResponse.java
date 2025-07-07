package net.bit41.apiserver.dto.global;

import net.bit41.apiserver.exception.ApiBadRequestException;
import net.bit41.apiserver.exception.ApiException;
import net.bit41.apiserver.exception.ApiUserEmailNotFoundException;
import net.bit41.apiserver.exception.ApiUserNotFoundException;
import net.bit41.apiserver.util.StringUtil;

import java.util.HashMap;
import java.util.Map;

public record ErrorResponse(
        String type,
        String message,
        Map<String, Object> data
) {
    public static ErrorResponse fromApiException(ApiException exception) {
        var type = StringUtil.camelCaseToScreamingSnakeCase(exception.getClass().getSimpleName().replaceFirst("Exception", ""));
        var data = new HashMap<String, Object>();

        switch (exception) {
            case ApiBadRequestException ex:
                data.put("location", ex.getLocation());
                break;
            case ApiUserNotFoundException ex:
                data.put("id", ex.getId());
                break;
            case ApiUserEmailNotFoundException ex:
                data.put("email", ex.getEmail());
                break;
            default:
                break;
        }

        return new ErrorResponse(type, exception.getMessage(), data);
    }
}
