package uk.ac.newcastle.enterprisemiddleware.taxi;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import javax.inject.Named;
import javax.validation.ConstraintViolationException;
import java.util.List;
import java.util.logging.Logger;

/**
 * <p>This Service assumes the Control responsibility in the ECB pattern.</p>
 */
@Dependent
public class TaxiService {

    @Inject
    @Named("logger")
    Logger log;

    @Inject
    TaxiValidator validator;

    @Inject
    TaxiRepository crud;

    /**
     * <p>Returns a List of all persisted {@link Taxi} objects, sorted alphabetically by registration number.</p>
     *
     * @return List of Taxi objects
     */
    List<Taxi> findAllOrderedByRegistration() {
        return crud.findAllOrderedByRegistration();
    }

    /**
     * <p>Returns a single Taxi object, specified by a Long id.</p>
     *
     * @param id The id field of the Taxi to be returned
     * @return The Taxi with the specified id
     */
    public Taxi findById(Long id) {
        return crud.findById(id);
    }

    /**
     * <p>Returns a single Taxi object, specified by a String registration number.</p>
     *
     * @param registrationNumber The registration number field of the Taxi to be returned
     * @return The first Taxi with the specified registration number
     */
    Taxi findByRegistration(String registrationNumber) {
        return crud.findByRegistration(registrationNumber);
    }

    /**
     * <p>Writes the provided Taxi object to the application database.</p>
     *
     * @param taxi The Taxi object to be written to the database using a {@link TaxiRepository} object
     * @return The Taxi object that has been successfully written to the application database
     * @throws ConstraintViolationException, UniqueRegistrationException, Exception
     */
    Taxi create(Taxi taxi) throws Exception {
        log.info("TaxiService.create() - Creating taxi with registration " + taxi.getRegistrationNumber());

        // Check to make sure the data fits with the parameters in the Taxi model and passes validation.
        validator.validateTaxi(taxi);

        // Write the taxi to the database.
        return crud.create(taxi);
    }

    /**
     * <p>Updates an existing Taxi object in the application database with the provided Taxi object.</p>
     *
     * @param taxi The Taxi object to be passed as an update to the application database
     * @return The Taxi object that has been successfully updated in the application database
     * @throws ConstraintViolationException, UniqueRegistrationException, Exception
     */
    Taxi update(Taxi taxi) throws Exception {
        log.info("TaxiService.update() - Updating taxi with registration " + taxi.getRegistrationNumber());

        // Check to make sure the data fits with the parameters in the Taxi model and passes validation.
        validator.validateTaxi(taxi);

        // Either update the taxi or add it if it can't be found.
        return crud.update(taxi);
    }

    /**
     * <p>Deletes the provided Taxi object from the application database if found there.</p>
     *
     * @param taxi The Taxi object to be removed from the application database
     * @return The Taxi object that has been successfully removed from the application database; or null
     * @throws Exception
     */
    Taxi delete(Taxi taxi) throws Exception {
        log.info("TaxiService.delete() - Deleting " + taxi.toString());

        Taxi deletedTaxi = null;

        if (taxi.getId() != null) {
            deletedTaxi = crud.delete(taxi);
        } else {
            log.info("TaxiService.delete() - No ID was found so can't Delete.");
        }

        return deletedTaxi;
    }
}
