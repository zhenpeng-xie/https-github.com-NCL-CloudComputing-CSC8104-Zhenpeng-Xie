package uk.ac.newcastle.enterprisemiddleware.taxi;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.persistence.NoResultException;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import javax.validation.Validator;
import java.util.HashSet;
import java.util.Set;

/**
 * <p>This class provides validation methods for Taxi objects.</p>
 */
@ApplicationScoped
public class TaxiValidator {

    @Inject
    Validator validator;

    @Inject
    TaxiRepository crud;

    /**
     * <p>Validates the given Taxi object and throws validation exceptions based on the type of error.</p>
     *
     * @param taxi The Taxi object to be validated
     * @throws ConstraintViolationException If Bean Validation errors exist
     * @throws UniqueRegistrationException If the taxi's registration number already exists
     */
    void validateTaxi(Taxi taxi) throws ConstraintViolationException, UniqueRegistrationException {
        // Create a bean validator and check for issues.
        Set<ConstraintViolation<Taxi>> violations = validator.validate(taxi);

        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(new HashSet<ConstraintViolation<?>>(violations));
        }

        // Check the uniqueness of the registration number
        if (registrationAlreadyExists(taxi.getRegistrationNumber(), taxi.getId())) {
            throw new UniqueRegistrationException("Unique Registration Violation");
        }
    }

    /**
     * <p>Checks if a taxi with the same registration number is already registered.</p>
     *
     * @param registrationNumber The registration number to check
     * @param id The taxi id to exclude from the search
     * @return boolean which is true if the registration already exists, and false otherwise
     */
    boolean registrationAlreadyExists(String registrationNumber, Long id) {
        Taxi taxi = null;
        Taxi taxiWithID = null;
        try {
            taxi = crud.findByRegistration(registrationNumber);
        } catch (NoResultException e) {
            // ignore
        }

        if (taxi != null && id != null) {
            try {
                taxiWithID = crud.findById(id);
                if (taxiWithID != null && taxiWithID.getRegistrationNumber().equals(registrationNumber)) {
                    taxi = null;
                }
            } catch (NoResultException e) {
                // ignore
            }
        }
        return taxi != null;
    }
}
