package pl.gridmaintenance.common.error;

import org.springframework.http.HttpStatus;

import java.util.List;

public class ConflictException extends ApiException {

    public ConflictException(String message) {
        super(HttpStatus.CONFLICT, message);
    }

    public static ConflictException duplicate(String field, String message) {
        return new ConflictException(message, List.of(new FieldViolation(field, message)));
    }

    public static ConflictException staleVersion() {
        return new ConflictException("The record was modified by someone else. Reload it and try again.");
    }

    private ConflictException(String message, List<FieldViolation> violations) {
        super(HttpStatus.CONFLICT, message, violations);
    }
}
