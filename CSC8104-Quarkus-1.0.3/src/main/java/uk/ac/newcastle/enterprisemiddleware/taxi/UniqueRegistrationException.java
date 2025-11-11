package uk.ac.newcastle.enterprisemiddleware.taxi;

import javax.validation.ValidationException;

/**
 * <p>Exception caused when a non-unique registration number is specified for a Taxi.</p>
 */
public class UniqueRegistrationException extends ValidationException {

    public UniqueRegistrationException(String message) {
        super(message);
    }

    public UniqueRegistrationException(String message, Throwable cause) {
        super(message, cause);
    }
}
