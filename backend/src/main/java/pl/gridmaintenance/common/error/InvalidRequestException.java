package pl.gridmaintenance.common.error;

import org.springframework.http.HttpStatus;

import java.util.List;

/** A rule on one field that Bean Validation cannot express, e.g. it depends on the record's state. */
public class InvalidRequestException extends ApiException {

    public InvalidRequestException(String field, String message) {
        super(HttpStatus.BAD_REQUEST, message, List.of(new FieldViolation(field, message)));
    }
}
