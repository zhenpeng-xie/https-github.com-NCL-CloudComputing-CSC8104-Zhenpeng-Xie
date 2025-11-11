package uk.ac.newcastle.enterprisemiddleware.booking;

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
public class BookingRepository {

    @Inject
    @Named("logger")
    Logger log;

    @Inject
    EntityManager em;

    /**
     * <p>Returns a List of all persisted {@link Booking} objects, sorted by booking date.</p>
     *
     * @return List of Booking objects
     */
    List<Booking> findAllOrderedByDate() {
        TypedQuery<Booking> query = em.createNamedQuery(Booking.FIND_ALL, Booking.class);
        return query.getResultList();
    }

    /**
     * <p>Returns a single Booking object, specified by a Long id.</p>
     *
     * @param id The id field of the Booking to be returned
     * @return The Booking with the specified id
     */
    Booking findById(Long id) {
        return em.find(Booking.class, id);
    }

    /**
     * <p>Returns a list of Booking objects, specified by a Customer id.</p>
     *
     * @param customerId The customer id field of the Bookings to be returned
     * @return The Bookings with the specified customer id
     */
    List<Booking> findByCustomer(Long customerId) {
        TypedQuery<Booking> query = em.createNamedQuery(Booking.FIND_BY_CUSTOMER, Booking.class)
                .setParameter("customerId", customerId);
        return query.getResultList();
    }

    /**
     * <p>Returns a list of Booking objects, specified by a Taxi id.</p>
     *
     * @param taxiId The taxi id field of the Bookings to be returned
     * @return The Bookings with the specified taxi id
     */
    List<Booking> findByTaxi(Long taxiId) {
        TypedQuery<Booking> query = em.createNamedQuery(Booking.FIND_BY_TAXI, Booking.class)
                .setParameter("taxiId", taxiId);
        return query.getResultList();
    }

    /**
     * <p>Persists the provided Booking object to the application database using the EntityManager.</p>
     *
     * @param booking The Booking object to be persisted
     * @return The Booking object that has been persisted
     * @throws Exception
     */
    Booking create(Booking booking) throws Exception {
        log.info("BookingRepository.create() - Creating booking for customer " +
                booking.getCustomer().getId() + " and taxi " + booking.getTaxi().getId());
        em.persist(booking);
        return booking;
    }

    /**
     * <p>Updates an existing Booking object in the application database with the provided Booking object.</p>
     *
     * @param booking The Booking object to be merged with an existing Booking
     * @return The Booking that has been merged
     * @throws Exception
     */
    Booking update(Booking booking) throws Exception {
        log.info("BookingRepository.update() - Updating booking " + booking.getId());
        em.merge(booking);
        return booking;
    }

    /**
     * <p>Deletes the provided Booking object from the application database if found there.</p>
     *
     * @param booking The Booking object to be removed from the application database
     * @return The Booking object that has been successfully removed from the application database; or null
     * @throws Exception
     */
    Booking delete(Booking booking) throws Exception {
        log.info("BookingRepository.delete() - Deleting booking " + booking.getId());

        if (booking.getId() != null) {
            em.remove(em.merge(booking));
        } else {
            log.info("BookingRepository.delete() - No ID was found so can't Delete.");
        }

        return booking;
    }
}
