package pl.gridmaintenance.common.error;

import org.springframework.http.HttpStatus;

import java.util.UUID;

public class NotFoundException extends ApiException {

    public NotFoundException(String resource, UUID id) {
        super(HttpStatus.NOT_FOUND, "%s %s not found".formatted(resource, id));
    }
}
