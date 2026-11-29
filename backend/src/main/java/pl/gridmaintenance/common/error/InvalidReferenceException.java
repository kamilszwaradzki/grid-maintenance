package pl.gridmaintenance.common.error;

import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.UUID;

public class InvalidReferenceException extends ApiException {

    public InvalidReferenceException(String field, String resource, UUID id) {
        super(HttpStatus.UNPROCESSABLE_ENTITY,
                "%s %s does not exist".formatted(resource, id),
                List.of(new FieldViolation(field, "%s does not exist".formatted(resource))));
    }
}
