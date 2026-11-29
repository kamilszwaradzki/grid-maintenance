package pl.gridmaintenance.common.error;

import org.springframework.http.HttpStatus;

import java.util.List;

/** The message of an ApiException is shown to the client; any other exception becomes a generic 500. */
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final List<FieldViolation> violations;

    protected ApiException(HttpStatus status, String message, List<FieldViolation> violations) {
        super(message);
        this.status = status;
        this.violations = List.copyOf(violations);
    }

    protected ApiException(HttpStatus status, String message) {
        this(status, message, List.of());
    }

    public HttpStatus status() {
        return status;
    }

    public List<FieldViolation> violations() {
        return violations;
    }
}
