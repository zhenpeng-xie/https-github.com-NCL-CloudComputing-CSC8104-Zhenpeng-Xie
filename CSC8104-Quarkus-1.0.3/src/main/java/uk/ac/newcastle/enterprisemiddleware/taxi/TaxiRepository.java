package uk.ac.newcastle.enterprisemiddleware.taxi;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import java.util.List;
import java.util.logging.Logger;

/**
 * <p>This is a Repository class and connects the Service/Control layer with the Domain/Entity Object.</p>
 */
@RequestScoped
public class TaxiRepository {

    @Inject
    @Named("logger")
    Logger log;

    @Inject
    EntityManager em;

    /**
     * <p>Returns a List of all persisted {@link Taxi} objects, sorted alphabetically by registration number.</p>
     *
     * @return List of Taxi objects
     */
    List<Taxi> findAllOrderedByRegistration() {
        TypedQuery<Taxi> query = em.createNamedQuery(Taxi.FIND_ALL, Taxi.class);
        return query.getResultList();
    }

    /**
     * <p>Returns a single Taxi object, specified by a Long id.</p>
     *
     * @param id The id field of the Taxi to be returned
     * @return The Taxi with the specified id
     */
    Taxi findById(Long id) {
        return em.find(Taxi.class, id);
    }

    /**
     * <p>Returns a single Taxi object, specified by a String registration number.</p>
     *
     * @param registrationNumber The registration number field of the Taxi to be returned
     * @return The first Taxi with the specified registration number
     */
    Taxi findByRegistration(String registrationNumber) {
        TypedQuery<Taxi> query = em.createNamedQuery(Taxi.FIND_BY_REGISTRATION, Taxi.class)
                .setParameter("registrationNumber", registrationNumber);
        return query.getSingleResult();
    }

    /**
     * <p>Persists the provided Taxi object to the application database using the EntityManager.</p>
     *
     * @param taxi The Taxi object to be persisted
     * @return The Taxi object that has been persisted
     * @throws Exception
     */
    Taxi create(Taxi taxi) throws Exception {
        log.info("TaxiRepository.create() - Creating taxi with registration " + taxi.getRegistrationNumber());
        em.persist(taxi);
        return taxi;
    }

    /**
     * <p>Updates an existing Taxi object in the application database with the provided Taxi object.</p>
     *
     * @param taxi The Taxi object to be merged with an existing Taxi
     * @return The Taxi that has been merged
     * @throws Exception
     */
    Taxi update(Taxi taxi) throws Exception {
        log.info("TaxiRepository.update() - Updating taxi with registration " + taxi.getRegistrationNumber());
        em.merge(taxi);
        return taxi;
    }

    /**
     * <p>Deletes the provided Taxi object from the application database if found there.</p>
     *
     * @param taxi The Taxi object to be removed from the application database
     * @return The Taxi object that has been successfully removed from the application database; or null
     * @throws Exception
     */
    Taxi delete(Taxi taxi) throws Exception {
        log.info("TaxiRepository.delete() - Deleting taxi with registration " + taxi.getRegistrationNumber());

        if (taxi.getId() != null) {
            em.remove(em.merge(taxi));
        } else {
            log.info("TaxiRepository.delete() - No ID was found so can't Delete.");
        }

        return taxi;
    }
}
