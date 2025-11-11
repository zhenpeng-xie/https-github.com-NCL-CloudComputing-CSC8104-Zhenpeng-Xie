package uk.ac.newcastle.enterprisemiddleware.booking;

import uk.ac.newcastle.enterprisemiddleware.customer.Customer;
import uk.ac.newcastle.enterprisemiddleware.customer.CustomerService;
import uk.ac.newcastle.enterprisemiddleware.taxi.Taxi;
import uk.ac.newcastle.enterprisemiddleware.taxi.TaxiService;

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
public class BookingService {

    @Inject
    @Named("logger")
    Logger log;

    @Inject
    BookingValidator validator;

    @Inject
    BookingRepository crud;

    @Inject
    CustomerService customerService;

    @Inject
    TaxiService taxiService;

    /**
     * <p>Returns a List of all persisted {@link Booking} objects, sorted by booking date.</p>
     *
     * @return List of Booking objects
     */
    public List<Booking> findAllOrderedByDate() {
        return crud.findAllOrderedByDate();
    }

    /**
     * <p>Returns a single Booking object, specified by a Long id.</p>
     *
     * @param id The id field of the Booking to be returned
     * @return The Booking with the specified id
     */
    public Booking findById(Long id) {
        return crud.findById(id);
    }

    /**
     * <p>Returns a list of Booking objects, specified by a Customer id.</p>
     *
     * @param customerId The customer id field of the Bookings to be returned
     * @return The Bookings with the specified customer id
     */
    public List<Booking> findByCustomer(Long customerId) {
        return crud.findByCustomer(customerId);
    }

    /**
     * <p>Returns a list of Booking objects, specified by a Taxi id.</p>
     *
     * @param taxiId The taxi id field of the Bookings to be returned
     * @return The Bookings with the specified taxi id
     */
    public List<Booking> findByTaxi(Long taxiId) {
        return crud.findByTaxi(taxiId);
    }

    /**
     * <p>Writes the provided Booking object to the application database.</p>
     *
     * @param booking The Booking object to be written to the database using a {@link BookingRepository} object
     * @return The Booking object that has been successfully written to the application database
     * @throws ConstraintViolationException, Exception
     */
    public Booking create(Booking booking) throws Exception {
        log.info("BookingService.create() - Creating booking");

        // Verify customer exists
        Customer customer = customerService.findById(booking.getCustomer().getId());
        if (customer == null) {
            throw new IllegalArgumentException("Customer not found with id: " + booking.getCustomer().getId());
        }
        booking.setCustomer(customer);

        // Verify taxi exists
        Taxi taxi = taxiService.findById(booking.getTaxi().getId());
        if (taxi == null) {
            throw new IllegalArgumentException("Taxi not found with id: " + booking.getTaxi().getId());
        }
        booking.setTaxi(taxi);

        // Check to make sure the data fits with the parameters in the Booking model and passes validation.
        validator.validateBooking(booking);

        // Write the booking to the database.
        return crud.create(booking);
    }

    /**
     * <p>Updates an existing Booking object in the application database with the provided Booking object.</p>
     *
     * @param booking The Booking object to be passed as an update to the application database
     * @return The Booking object that has been successfully updated in the application database
     * @throws ConstraintViolationException, Exception
     */
    public Booking update(Booking booking) throws Exception {
        log.info("BookingService.update() - Updating booking " + booking.getId());

        // Verify customer exists
        Customer customer = customerService.findById(booking.getCustomer().getId());
        if (customer == null) {
            throw new IllegalArgumentException("Customer not found with id: " + booking.getCustomer().getId());
        }
        booking.setCustomer(customer);

        // Verify taxi exists
        Taxi taxi = taxiService.findById(booking.getTaxi().getId());
        if (taxi == null) {
            throw new IllegalArgumentException("Taxi not found with id: " + booking.getTaxi().getId());
        }
        booking.setTaxi(taxi);

        // Check to make sure the data fits with the parameters in the Booking model and passes validation.
        validator.validateBooking(booking);

        // Either update the booking or add it if it can't be found.
        return crud.update(booking);
    }

    /**
     * <p>Deletes the provided Booking object from the application database if found there.</p>
     *
     * @param booking The Booking object to be removed from the application database
     * @return The Booking object that has been successfully removed from the application database; or null
     * @throws Exception
     */
    public Booking delete(Booking booking) throws Exception {
        log.info("BookingService.delete() - Deleting " + booking.toString());

        Booking deletedBooking = null;

        if (booking.getId() != null) {
            deletedBooking = crud.delete(booking);
        } else {
            log.info("BookingService.delete() - No ID was found so can't Delete.");
        }

        return deletedBooking;
    }
}
