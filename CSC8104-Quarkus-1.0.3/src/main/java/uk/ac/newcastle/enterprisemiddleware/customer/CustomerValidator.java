package uk.ac.newcastle.enterprisemiddleware.customer;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.persistence.NoResultException;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import javax.validation.Validator;
import java.util.HashSet;
import java.util.Set;

/**
 * <p>This class provides validation methods for Customer objects.</p>
 *
 * <p>It uses a {@link Validator} to perform bean validation on Customer instances.</p>
 */
@ApplicationScoped
public class CustomerValidator {

    @Inject
    Validator validator;

    @Inject
    CustomerRepository crud;

    /**
     * <p>Validates the given Customer object and throws validation exceptions based on the type of error.</p>
     *
     * @param customer The Customer object to be validated
     * @throws ConstraintViolationException If Bean Validation errors exist
     * @throws UniqueEmailException If the customer's email already exists
     */
    void validateCustomer(Customer customer) throws ConstraintViolationException, UniqueEmailException {
        // Create a bean validator and check for issues.
        Set<ConstraintViolation<Customer>> violations = validator.validate(customer);

        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(new HashSet<ConstraintViolation<?>>(violations));
        }

        // Check the uniqueness of the email address
        if (emailAlreadyExists(customer.getEmail(), customer.getId())) {
            throw new UniqueEmailException("Unique Email Violation");
        }
    }

    /**
     * <p>Checks if a customer with the same email address is already registered.</p>
     *
     * @param email The email to check
     * @param id The customer id to exclude from the search
     * @return boolean which is true if the email already exists, and false otherwise
     */
    boolean emailAlreadyExists(String email, Long id) {
        Customer customer = null;
        Customer customerWithID = null;
        try {
            customer = crud.findByEmail(email);
        } catch (NoResultException e) {
            // ignore
        }

        if (customer != null && id != null) {
            try {
                customerWithID = crud.findById(id);
                if (customerWithID != null && customerWithID.getEmail().equals(email)) {
                    customer = null;
                }
            } catch (NoResultException e) {
                // ignore
            }
        }
        return customer != null;
    }
}
